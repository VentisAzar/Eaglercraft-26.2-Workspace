package net.mezzdev.config.server;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import net.mezzdev.config.file.ConfigManager;
import net.mezzdev.config.schema.ConfigSchema;
import net.mezzdev.config.util.ErrorUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

final class ServerConfigClientConnection {
   private static final Logger LOGGER = LogManager.getLogger();
   private final Supplier<ConfigManager> configManagerSupplier;
   private final ServerConfigPayloadReassembler syncReassembler = new ServerConfigPayloadReassembler();
   private final AtomicReference<UUID> remoteServerId = new AtomicReference<>();
   private volatile boolean worldActive;

   ServerConfigClientConnection(Supplier<ConfigManager> configManagerSupplier) {
      this.configManagerSupplier = ErrorUtil.checkNotNull(configManagerSupplier, "configManagerSupplier");
   }

   Optional<UUID> getRemoteServerId() {
      return Optional.ofNullable(this.remoteServerId.get());
   }

   void onWorldStarted() {
      this.worldActive = true;
      this.getConfigManager().onWorldStarted();
   }

   boolean isWorldActive() {
      return this.worldActive;
   }

   void handleServerIdentity(ServerIdentityPayload payload) {
      UUID serverId = payload.serverId();
      if (this.remoteServerId.compareAndSet(null, serverId)) {
         this.getConfigManager().onClientServerIdentityReceived();
      } else {
         UUID currentServerId = this.remoteServerId.get();
         if (!serverId.equals(currentServerId)) {
            LOGGER.warn("Ignored a conflicting server identity for the current connection.");
         }
      }
   }

   void handleSync(ServerConfigSyncPayload payload) {
      try {
         this.getConfigManager().getServerSynchronization(payload.key()).ifPresent(synchronization -> synchronization.applyRemoteSnapshot(payload.values()));
      } catch (RuntimeException e) {
         LOGGER.error("Failed to apply synchronized server config schema: {}", payload.key(), e);
      }
   }

   void handleSyncChunk(ServerConfigSyncChunkPayload chunk) {
      try {
         this.syncReassembler.accept(chunk.payloadInternal()).map(ServerConfigPayloadCodec::decodeSync).ifPresent(this::handleSync);
      } catch (RuntimeException e) {
         LOGGER.warn("Rejected malformed synchronized server config fragment: {}", getExceptionMessage(e));
         LOGGER.debug("Malformed synchronized server config fragment details.", e);
      }
   }

   void onTick() {
      this.getConfigManager().logUntranslatedKeysIfReady();
      this.syncReassembler.expire(System.nanoTime());
   }

   void onDisconnect() {
      this.worldActive = false;
      this.syncReassembler.clear();
      this.remoteServerId.set(null);
      ConfigManager manager = this.getConfigManager();

      try {
         manager.onClientWorldStopped();
      } finally {
         manager.getServerSynchronizations().forEach(ConfigSchema.ServerSynchronization::clearRemoteSnapshot);
      }
   }

   private ConfigManager getConfigManager() {
      return this.configManagerSupplier.get();
   }

   private static String getExceptionMessage(RuntimeException exception) {
      String message = exception.getMessage();
      return message != null && !message.isBlank() ? message : exception.getClass().getSimpleName();
   }
}
