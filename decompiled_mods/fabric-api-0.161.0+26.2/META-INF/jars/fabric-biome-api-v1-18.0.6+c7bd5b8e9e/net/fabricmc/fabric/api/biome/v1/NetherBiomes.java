package net.fabricmc.fabric.api.biome.v1;

import net.fabricmc.fabric.impl.biome.NetherBiomeData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.Climate.ParameterPoint;
import net.minecraft.world.level.biome.Climate.TargetPoint;

public final class NetherBiomes {
   private NetherBiomes() {
   }

   public static void addNetherBiome(ResourceKey<Biome> biome, TargetPoint targetPoint) {
      NetherBiomeData.addNetherBiome(
         biome,
         Climate.parameters(
            (float)targetPoint.temperature(),
            (float)targetPoint.humidity(),
            (float)targetPoint.continentalness(),
            (float)targetPoint.erosion(),
            (float)targetPoint.depth(),
            (float)targetPoint.weirdness(),
            0.0F
         )
      );
   }

   public static void addNetherBiome(ResourceKey<Biome> biome, ParameterPoint parameterPoint) {
      NetherBiomeData.addNetherBiome(biome, parameterPoint);
   }

   public static boolean canGenerateInNether(ResourceKey<Biome> biome) {
      return NetherBiomeData.canGenerateInNether(biome);
   }
}
