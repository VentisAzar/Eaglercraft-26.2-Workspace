package net.countered.terrainslabs.platform.fabric;

import eu.midnightdust.lib.config.MidnightConfig;
import eu.midnightdust.lib.config.MidnightConfig.Entry;

public class PlatformConfigHooksImpl extends MidnightConfig {
   public static final String GENERATION = "generation";
   @Entry(category = "generation")
   public static boolean enableSlabGeneration = true;
   @Entry(category = "generation")
   public static boolean enableVegetationOnSlabs = true;
   @Entry(category = "generation")
   public static boolean enableSnowOnSlabs = true;
   @Entry(category = "generation")
   public static boolean enableCornerSlabs = false;
   @Entry(category = "generation", isSlider = true, min = 1.0, max = 8.0)
   public static int slabRunLength = 2;

   public static boolean isSlabGenerationEnabled() {
      return enableSlabGeneration;
   }

   public static boolean isVegetationOnSlabsEnabled() {
      return enableVegetationOnSlabs;
   }

   public static boolean isSnowOnSlabsEnabled() {
      return enableSnowOnSlabs;
   }

   public static boolean isCornerSlabsEnabled() {
      return enableCornerSlabs;
   }

   public static int getSlabRunLength() {
      return slabRunLength;
   }
}
