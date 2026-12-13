package fuzs.forgeconfigapiport.fabric.impl.client;

import fuzs.forgeconfigapiport.fabric.impl.client.commands.ClientConfigCommand;
import fuzs.forgeconfigapiport.fabric.impl.network.ConfigSync;
import fuzs.forgeconfigapiport.fabric.impl.network.payload.ConfigFilePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents.Complete;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.neoforged.fml.config.ConfigTracker;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfigs;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ForgeConfigAPIPortFabricClient implements ClientModInitializer {
   public void onInitializeClient() {
      registerEventHandlers();
      registerMessages();
   }

   private static void registerEventHandlers() {
      ClientCommandRegistrationCallback.EVENT
         .register((ClientCommandRegistrationCallback)(commandDispatcher, commandBuildContext) -> ClientConfigCommand.register(commandDispatcher));
      ClientConfigurationConnectionEvents.COMPLETE.register((Complete)(handler, client) -> ConfigSync.handleClientLoginSuccess());
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> {
         ModConfigs.getFileMap().values().forEach(config -> {
            if (config.getSpec() instanceof ModConfigSpec spec) {
               spec.resetCaches(ModConfigSpec.RestartType.WORLD);
            }
         });
         if (handler.getConnection() != null && !handler.getConnection().isMemoryConnection()) {
            ConfigTracker.INSTANCE.unloadConfigs(ModConfig.Type.SERVER);
         }
      });
   }

   private static void registerMessages() {
      ClientConfigurationNetworking.registerGlobalReceiver(ConfigFilePayload.TYPE, (payload, context) -> {
         if (!context.packetListener().connection.isMemoryConnection()) {
            ConfigSync.receiveSyncedConfig(payload.contents(), payload.fileName());
         }
      });
      ClientPlayNetworking.registerGlobalReceiver(ConfigFilePayload.TYPE, (payload, context) -> {
         if (!context.client().getConnection().getConnection().isMemoryConnection()) {
            ConfigSync.receiveSyncedConfig(payload.contents(), payload.fileName());
         }
      });
   }
}
