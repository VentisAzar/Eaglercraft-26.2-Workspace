package net.caffeinemc.mods.sodium.fabric;

import java.util.function.Consumer;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.config.ConfigManager;
import net.caffeinemc.mods.sodium.client.services.FRAPIRegistrar;
import net.caffeinemc.mods.sodium.client.util.FlawlessFrames;
import net.caffeinemc.mods.sodium.fabric.config.ConfigLoaderFabric;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

public class SodiumFabricMod implements ClientModInitializer {
   public void onInitializeClient() {
      ModContainer mod = (ModContainer)FabricLoader.getInstance().getModContainer("sodium").orElseThrow(NullPointerException::new);
      SodiumClientMod.onInitialization(mod.getMetadata().getVersion().getFriendlyString());
      ConfigLoaderFabric.collectConfigEntryPoints();
      ConfigManager.registerConfigsEarly();
      FabricLoader.getInstance().getEntrypoints("frex_flawless_frames", Consumer.class).forEach(api -> api.accept(FlawlessFrames.getProvider()));
      FRAPIRegistrar.getInstance().register();
   }
}
