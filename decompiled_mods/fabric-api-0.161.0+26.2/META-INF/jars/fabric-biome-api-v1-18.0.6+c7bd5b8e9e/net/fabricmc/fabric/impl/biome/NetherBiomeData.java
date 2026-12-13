package net.fabricmc.fabric.impl.biome;

import com.google.common.base.Preconditions;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate.ParameterList;
import net.minecraft.world.level.biome.Climate.ParameterPoint;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList.Preset;

public final class NetherBiomeData {
   private static final Set<ResourceKey<Biome>> NETHER_BIOMES = new HashSet<>();
   private static final Map<ResourceKey<Biome>, ParameterPoint> NETHER_BIOME_NOISE_POINTS = new HashMap<>();

   private NetherBiomeData() {
   }

   public static void addNetherBiome(ResourceKey<Biome> biome, ParameterPoint spawnNoisePoint) {
      Preconditions.checkArgument(biome != null, "Biome is null");
      Preconditions.checkArgument(spawnNoisePoint != null, "Spawn noise point is null");
      NETHER_BIOME_NOISE_POINTS.put(biome, spawnNoisePoint);
      clearBiomeSourceCache();
   }

   public static boolean canGenerateInNether(ResourceKey<Biome> biome) {
      return Preset.NETHER.usedBiomes().anyMatch(input -> input.equals(biome));
   }

   private static void clearBiomeSourceCache() {
      NETHER_BIOMES.clear();
   }

   public static <T> ParameterList<T> withModdedBiomeEntries(ParameterList<T> entries, Function<ResourceKey<Biome>, T> biomes) {
      if (NETHER_BIOME_NOISE_POINTS.isEmpty()) {
         return entries;
      }

      ArrayList<Pair<ParameterPoint, T>> entryList = new ArrayList<>(entries.values());

      for (Entry<ResourceKey<Biome>, ParameterPoint> entry : NETHER_BIOME_NOISE_POINTS.entrySet()) {
         entryList.add(Pair.of(entry.getValue(), biomes.apply(entry.getKey())));
      }

      return new ParameterList(Collections.unmodifiableList(entryList));
   }
}
