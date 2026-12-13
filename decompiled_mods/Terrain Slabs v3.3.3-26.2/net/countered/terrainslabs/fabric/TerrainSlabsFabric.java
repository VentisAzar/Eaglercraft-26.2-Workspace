package net.countered.terrainslabs.fabric;

import eu.midnightdust.lib.config.MidnightConfig;
import net.countered.terrainslabs.TerrainSlabs;
import net.countered.terrainslabs.fabric.feature.ModAddedFeatures;
import net.countered.terrainslabs.platform.fabric.PlatformConfigHooksImpl;
import net.countered.terrainslabs.registries.ModFlattenablesRegistry;
import net.countered.terrainslabs.registries.ModTillableRegistry;
import net.fabricmc.api.ModInitializer;

public final class TerrainSlabsFabric implements ModInitializer {
   public void onInitialize() {
      TerrainSlabs.init();
      ModFlattenablesRegistry.registerFlattenables();
      ModTillableRegistry.registerTillables();
      ModAddedFeatures.registerFeatures();
      MidnightConfig.init("terrain_slabs", PlatformConfigHooksImpl.class);
   }
}
