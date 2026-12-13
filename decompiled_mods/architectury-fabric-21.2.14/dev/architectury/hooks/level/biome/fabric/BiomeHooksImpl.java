package dev.architectury.hooks.level.biome.fabric;

import dev.architectury.mixin.fabric.BiomeAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.ClimateSettings;

public class BiomeHooksImpl {
   public static ClimateSettings extractClimateSettings(Biome biome) {
      return ((BiomeAccessor)biome).getClimateSettings();
   }
}
