package fuzs.forgeconfigapiport.fabric.impl.network;

import com.electronwill.nightconfig.core.ConfigFormat;
import fuzs.forgeconfigapiport.fabric.api.v5.ModConfigEvents;
import fuzs.forgeconfigapiport.fabric.impl.network.payload.ConfigFilePayload;
import fuzs.forgeconfigapiport.impl.ForgeConfigAPIPort;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.neoforged.fml.config.ConfigTracker;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfigs;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class ConfigSync {
   private static final Object lock = new Object();
   private static final Map<Connection, Map<String, byte[]>> configsToSync = new WeakHashMap<>();

   private ConfigSync() {
   }

   public static void syncAllConfigs(ServerConfigurationPacketListener listener) {
      Connection connection = ((ServerCommonPacketListenerImpl)listener).connection;
      if (!connection.isMemoryConnection()) {
         synchronized (lock) {
            configsToSync.put(connection, new LinkedHashMap<>());
         }

         Map<String, byte[]> configData = ModConfigs.getConfigSet(ModConfig.Type.SERVER).stream().collect(Collectors.toMap(ModConfig::getFileName, mc -> {
            try {
               return Files.readAllBytes(mc.getFullPath());
            } catch (IOException e) {
               throw new RuntimeException(e);
            }
         }));

         for (Entry<String, byte[]> entry : configData.entrySet()) {
            ((ServerCommonPacketListenerImpl)listener)
               .send(ServerConfigurationNetworking.createClientboundPacket(new ConfigFilePayload(entry.getKey(), entry.getValue())));
         }
      }
   }

   public static void registerEventListeners() {
      for (ModContainer modContainer : FabricLoader.getInstance().getAllMods()) {
         ModConfigEvents.reloading(modContainer.getMetadata().getId()).register((ModConfigEvents.Reloading)config -> {
            if (config.getType() == ModConfig.Type.SERVER) {
               IConfigSpec.ILoadedConfig loadedConfig = config.getLoadedConfig();
               if (loadedConfig != null) {
                  ConfigFormat<?> configFormat = loadedConfig.config().configFormat();
                  if (!configFormat.isInMemory()) {
                     byte[] bytes = configFormat.createWriter().writeToString(loadedConfig.config()).getBytes(StandardCharsets.UTF_8);
                     synchronized (lock) {
                        for (Map<String, byte[]> toSync : configsToSync.values()) {
                           toSync.put(config.getFileName(), bytes);
                        }
                     }
                  }
               }
            }
         });
      }
   }

   public static void syncPendingConfigs(MinecraftServer server) {
      synchronized (lock) {
         for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (ServerPlayNetworking.canSend(player.connection, ConfigFilePayload.TYPE) && !player.connection.connection.isMemoryConnection()) {
               Map<String, byte[]> toSync = configsToSync.get(player.connection.connection);
               if (toSync == null) {
                  if (player.getClass() == ServerPlayer.class) {
                     throw new IllegalStateException("configsToSync should contain an entry for player " + player.getName());
                  }
               } else {
                  toSync.forEach(
                     (fileName, data) -> player.connection.send(ServerPlayNetworking.createClientboundPacket(new ConfigFilePayload(fileName, data)))
                  );
                  toSync.clear();
               }
            }
         }
      }
   }

   public static void receiveSyncedConfig(byte[] contents, String fileName) {
      Optional.ofNullable(ModConfigs.getFileMap().get(fileName)).ifPresent(mc -> ConfigTracker.acceptSyncedConfig(mc, contents));
   }

   public static void handleClientLoginSuccess() {
      if (ClientConfigurationNetworking.canSend(ConfigFilePayload.TYPE)) {
         ForgeConfigAPIPort.LOGGER.debug("Connected to a modded server.");
      } else {
         ForgeConfigAPIPort.LOGGER.debug("Connected to a vanilla server. Catching up missing behaviour.");
         ConfigTracker.INSTANCE.loadDefaultServerConfigs();
      }
   }
}
