package dev.worldgen.lithostitched.duck;

import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.SurfaceRules.Condition;
import net.minecraft.world.level.levelgen.SurfaceRules.Context;

public interface ContextBiomeAccessor {
   Condition lithostitched$biomeMatches(HolderSet<Biome> var1);

   static ContextBiomeAccessor cast(Context context) {
      return (ContextBiomeAccessor)context;
   }

   static boolean canNeverMatch(HolderSet<Biome> biomes, Set<Holder<Biome>> possibleBiomes) {
      for (Holder<Biome> biome : biomes) {
         if (possibleBiomes.contains(biome)) {
            return false;
         }
      }

      return true;
   }

   static boolean willAlwaysMatch(HolderSet<Biome> biomes, Set<Holder<Biome>> possibleBiomes) {
      for (Holder<Biome> possibleBiome : possibleBiomes) {
         if (!biomes.contains(possibleBiome)) {
            return false;
         }
      }

      return true;
   }
}
