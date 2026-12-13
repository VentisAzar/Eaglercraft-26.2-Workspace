package dev.worldgen.abridged.platform.fabric;

import dev.worldgen.abridged.Abridged;
import dev.worldgen.abridged.worldgen.structure.BridgeConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;

public class AbridgedFabric implements ModInitializer {
   public void onInitialize() {
      Abridged.init();
      DynamicRegistries.register(BridgeConfig.KEY, BridgeConfig.CODEC);
   }
}
