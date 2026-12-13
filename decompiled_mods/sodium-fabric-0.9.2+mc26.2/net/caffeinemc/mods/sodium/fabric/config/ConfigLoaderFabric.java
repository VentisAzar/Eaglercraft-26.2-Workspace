package net.caffeinemc.mods.sodium.fabric.config;

import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.client.config.ConfigManager;
import net.caffeinemc.mods.sodium.client.gui.SodiumConfigBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;

public class ConfigLoaderFabric {
   private static ConfigManager.ModMetadata getModMetadata(String modId) {
      ModContainer mod = (ModContainer)FabricLoader.getInstance().getModContainer(modId).orElseThrow(NullPointerException::new);
      ModMetadata metadata = mod.getMetadata();
      return new ConfigManager.ModMetadata(metadata.getName(), metadata.getVersion().getFriendlyString());
   }

   public static void collectConfigEntryPoints() {
      ConfigManager.setModInfoFunction(ConfigLoaderFabric::getModMetadata);

      for (EntrypointContainer<ConfigEntryPoint> container : FabricLoader.getInstance()
         .getEntrypointContainers("sodium:config_api_user", ConfigEntryPoint.class)) {
         ConfigManager.registerConfigEntryPoint(container::getEntrypoint, container.getProvider().getMetadata().getId());
      }

      ConfigManager.registerConfigEntryPoint(SodiumConfigBuilder::new, "sodium");
   }
}
