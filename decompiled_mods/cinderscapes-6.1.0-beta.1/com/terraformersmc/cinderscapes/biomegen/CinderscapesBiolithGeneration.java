package com.terraformersmc.cinderscapes.biomegen;

import com.terraformersmc.biolith.api.biome.BiomePlacement;
import com.terraformersmc.biolith.api.surface.SurfaceGeneration;
import com.terraformersmc.cinderscapes.biome.AshyShoalsBiome;
import com.terraformersmc.cinderscapes.biome.BlackstoneShalesBiome;
import com.terraformersmc.cinderscapes.biome.LuminousGroveBiome;
import com.terraformersmc.cinderscapes.biome.QuartzCavernBiome;
import com.terraformersmc.cinderscapes.config.CinderscapesConfig;
import com.terraformersmc.cinderscapes.init.CinderscapesBiomes;
import com.terraformersmc.cinderscapes.surface.builders.CinderscapesSurfaceBuilders;

public class CinderscapesBiolithGeneration {
   private static final CinderscapesConfig.BiomeOptions BIOME_CONFIG = CinderscapesConfig.INSTANCE.biomes;

   public static void init() {
      CinderscapesSurfaceBuilders.getBuilders().forEach(SurfaceGeneration::addSurfaceBuilder);
      if (BIOME_CONFIG.enableAshyShoals) {
         BiomePlacement.addNether(CinderscapesBiomes.ASHY_SHOALS, AshyShoalsBiome.NOISE_POINT);
      }

      if (BIOME_CONFIG.enableBlackstoneShales) {
         BiomePlacement.addNether(CinderscapesBiomes.BLACKSTONE_SHALES, BlackstoneShalesBiome.NOISE_POINT);
      }

      if (BIOME_CONFIG.enableLuminousGrove) {
         BiomePlacement.addNether(CinderscapesBiomes.LUMINOUS_GROVE, LuminousGroveBiome.NOISE_POINT);
      }

      if (BIOME_CONFIG.enableQuartzCavern) {
         BiomePlacement.addNether(CinderscapesBiomes.QUARTZ_CAVERN, QuartzCavernBiome.NOISE_POINT);
      }
   }
}
