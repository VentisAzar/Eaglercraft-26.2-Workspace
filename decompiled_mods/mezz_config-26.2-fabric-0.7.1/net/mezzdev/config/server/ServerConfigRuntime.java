package net.mezzdev.config.server;

import java.io.IOException;
import java.nio.file.Path;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.mezzdev.config.file.ConfigManager;
import net.mezzdev.config.registration.ConfigProvider;
import net.mezzdev.config.schema.ConfigSchema;
import net.mezzdev.config.util.ErrorUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

public final class ServerConfigRuntime {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final Map<ConfigSchema.ServerSynchronization, Long> SERVER_SCHEMA_VERSIONS = new IdentityHashMap<>();
   private static final ServerConfigClientConnection CLIENT_CONNECTION = new ServerConfigClientConnection(ServerConfigRuntime::getConfigManager);
   @Nullable
   private static volatile Path worldConfigRoot;
   @Nullable
   private static volatile ServerConfigRuntime.Server activeServer;
   @Nullable
   private static volatile UUID activeServerId;

   private ServerConfigRuntime() {
   }

   public static Optional<Path> getWorldConfigRoot() {
      return Optional.ofNullable(worldConfigRoot);
   }

   public static Optional<UUID> getRemoteServerId() {
      return CLIENT_CONNECTION.getRemoteServerId();
   }

   public static boolean isClientWorldActive() {
      return CLIENT_CONNECTION.isWorldActive();
   }

   public static void validateSnapshot(ServerConfigKey key, List<ServerConfigValueData> values) {
      try {
         ServerConfigSyncPayload payload = new ServerConfigSyncPayload(key, values);
         byte[] encoded = ServerConfigPayloadCodec.encodeSync(payload);
         ServerConfigPayloadChunker.split(encoded, 1L);
      } catch (RuntimeException e) {
         throw new IllegalArgumentException("Server config schema '%s' cannot be synchronized: %s".formatted(key, getExceptionMessage(e)), e);
      }
   }

   public static void onServerStarted(ServerConfigRuntime.Server server) {
      activeServer = ErrorUtil.checkNotNull(server, "server");
      Path worldRoot = server.getWorldRoot().normalize();
      worldConfigRoot = worldRoot.resolve("serverconfig").normalize();
      activeServerId = getOrCreateServerId(worldRoot);
      SERVER_SCHEMA_VERSIONS.clear();
      ConfigManager manager = getConfigManager();
      manager.onWorldStarted();

      for (ConfigSchema.ServerSynchronization synchronization : manager.getServerSynchronizations()) {
         synchronization.getSchema().loadIfNeeded();
         SERVER_SCHEMA_VERSIONS.put(synchronization, synchronization.getSchema().getChangeVersion());
      }
   }

   public static void onClientWorldStarted() {
      CLIENT_CONNECTION.onWorldStarted();
   }

   public static void onServerStopped() {
      activeServer = null;
      activeServerId = null;
      worldConfigRoot = null;
      SERVER_SCHEMA_VERSIONS.clear();
      getConfigManager().onServerStopped();
   }

   public static void onServerSchemaRegistered(ConfigSchema.ServerSynchronization synchronization) {
      synchronization.addChangeListener(() -> synchronizeServerSchema(synchronization));
      synchronizeServerSchema(synchronization);
   }

   private static void synchronizeServerSchema(ConfigSchema.ServerSynchronization synchronization) {
      ServerConfigRuntime.Server server = activeServer;
      if (server != null) {
         server.execute(() -> {
            if (activeServer == server) {
               synchronization.getSchema().loadIfNeeded();
               long version = synchronization.getSchema().getChangeVersion();
               Long previousVersion = SERVER_SCHEMA_VERSIONS.put(synchronization, version);
               if (previousVersion == null || previousVersion != version) {
                  broadcastSchema(server, synchronization);
               }
            }
         });
      }
   }

   public static void onPlayerJoin(ServerConfigRuntime.Player player) {
      UUID serverId = activeServerId;
      if (serverId != null) {
         ServerConfigNetworking.sendToPlayer(player, new ServerIdentityPayload(serverId));
      }

      getConfigManager().getServerSynchronizations().forEach(synchronization -> sendSchema(player, synchronization));
   }

   public static void handleServerIdentity(ServerIdentityPayload payload) {
      CLIENT_CONNECTION.handleServerIdentity(payload);
   }

   private static void broadcastSchema(ServerConfigRuntime.Server server, ConfigSchema.ServerSynchronization synchronization) {
      for (ServerConfigRuntime.Player player : server.getPlayers()) {
         sendSchema(player, synchronization);
      }
   }

   private static void sendSchema(ServerConfigRuntime.Player player, ConfigSchema.ServerSynchronization synchronization) {
      try {
         ServerConfigSyncPayload payload = new ServerConfigSyncPayload(synchronization.getKey(), synchronization.serializeValues());
         ServerConfigNetworking.sendToPlayer(player, payload);
      } catch (RuntimeException e) {
         LOGGER.error("Failed to create synchronized server config payload for {}.", synchronization.getKey(), e);
      }
   }

   public static void handleSync(ServerConfigSyncPayload payload) {
      CLIENT_CONNECTION.handleSync(payload);
   }

   public static void handleSyncChunk(ServerConfigSyncChunkPayload chunk) {
      CLIENT_CONNECTION.handleSyncChunk(chunk);
   }

   public static void onClientTick() {
      CLIENT_CONNECTION.onTick();
   }

   public static void onClientDisconnect() {
      CLIENT_CONNECTION.onDisconnect();
   }

   @Nullable
   private static UUID getOrCreateServerId(Path worldRoot) {
      try {
         return ServerIdentityStore.getOrCreate(worldRoot);
      } catch (IOException | RuntimeException e) {
         LOGGER.warn("Could not load or save a stable server identity. Clients will use their local server identity fallback.", e);
         return null;
      }
   }

   private static String getExceptionMessage(RuntimeException exception) {
      String message = exception.getMessage();
      return message != null && !message.isBlank() ? message : exception.getClass().getSimpleName();
   }

   private static ConfigManager getConfigManager() {
      return ConfigProvider.getConfigManager();
   }

   public interface Player {
      String getName();

      boolean sendIdentity(UUID var1);

      boolean sendSync(byte[] var1);
   }

   public interface Server {
      Path getWorldRoot();

      void execute(Runnable var1);

      Iterable<? extends ServerConfigRuntime.Player> getPlayers();
   }
}
