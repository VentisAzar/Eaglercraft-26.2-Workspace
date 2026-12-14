package fuzs.forgeconfigapiport.fabric.impl;

import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.impl.handler.ServerLifecycleHandler;
import fuzs.forgeconfigapiport.fabric.impl.network.ConfigSync;
import fuzs.forgeconfigapiport.fabric.impl.network.configuration.SyncConfig;
import fuzs.forgeconfigapiport.fabric.impl.network.payload.ConfigFilePayload;
import fuzs.forgeconfigapiport.impl.services.CommonAbstractions;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopping;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents.Configure;
import net.minecraftforge.common.ForgeConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfigs;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ForgeConfigAPIPortFabric implements ModInitializer {
   public void onInitialize() {
      registerEventHandlers();
      registerMessages();
      setupDevelopmentEnvironment();
   }

   private static void registerEventHandlers() {
      ServerConfigurationConnectionEvents.CONFIGURE.register((Configure)(handler, server) -> {
         if (ServerConfigurationNetworking.canSend(handler, ConfigFilePayload.TYPE)) {
            handler.addTask(new SyncConfig(handler));
         }
      });
      ServerLifecycleHandler.registerEventHandlers();
      ServerLifecycleEvents.SERVER_STOPPING.register((ServerStopping)server -> ModConfigs.getFileMap().values().forEach(config -> {
         if (config.getSpec() instanceof ModConfigSpec spec) {
            spec.resetCaches(ModConfigSpec.RestartType.WORLD);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register(ConfigSync::syncPendingConfigs);
      ConfigSync.registerEventListeners();
   }

   private static void registerMessages() {
      PayloadTypeRegistry.clientboundConfiguration().register(ConfigFilePayload.TYPE, ConfigFilePayload.STREAM_CODEC);
      PayloadTypeRegistry.clientboundPlay().register(ConfigFilePayload.TYPE, ConfigFilePayload.STREAM_CODEC);
      PayloadTypeRegistry.serverboundConfiguration().register(ConfigFilePayload.TYPE, ConfigFilePayload.STREAM_CODEC);
      ServerConfigurationNetworking.registerGlobalReceiver(ConfigFilePayload.TYPE, (payload, context) -> {});
   }

   private static void setupDevelopmentEnvironment() {
      if (CommonAbstractions.INSTANCE.isDevelopmentEnvironment("forgeconfigapiport")) {
         ConfigRegistry.INSTANCE
            .register(
               "forgeconfigapiport",
               ModConfig.Type.SERVER,
               new ModConfigSpec.Builder().comment("hello world").define("dummy_entry", true).next().build(),
               "forgeconfigapiport-server-neoforge.toml"
            );
         ConfigRegistry.INSTANCE
            .register(
               "forgeconfigapiport",
               ModConfig.Type.SERVER,
               new ForgeConfigSpec.Builder().comment("hello world").define("dummy_entry", true).next().build(),
               "forgeconfigapiport-server-forge.toml"
            );
      }
   }
}
