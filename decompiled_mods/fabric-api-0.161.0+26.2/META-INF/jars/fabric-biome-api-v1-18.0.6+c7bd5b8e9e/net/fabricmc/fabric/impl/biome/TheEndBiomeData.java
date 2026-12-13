package net.fabricmc.fabric.impl.biome;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.Hash.Strategy;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate.Sampler;
import net.minecraft.world.level.levelgen.synth.ImprovedNoise;
import org.jspecify.annotations.Nullable;

public final class TheEndBiomeData {
   public static final ThreadLocal<HolderGetter<Biome>> biomeRegistry = new ThreadLocal<>();
   public static final Set<ResourceKey<Biome>> ADDED_BIOMES = new HashSet<>();
   private static final Map<ResourceKey<Biome>, WeightedPicker<ResourceKey<Biome>>> END_BIOMES_MAP = new IdentityHashMap<>();
   private static final Map<ResourceKey<Biome>, WeightedPicker<ResourceKey<Biome>>> END_MIDLANDS_MAP = new IdentityHashMap<>();
   private static final Map<ResourceKey<Biome>, WeightedPicker<ResourceKey<Biome>>> END_BARRENS_MAP = new IdentityHashMap<>();

   private TheEndBiomeData() {
   }

   public static void addEndBiomeReplacement(ResourceKey<Biome> replaced, ResourceKey<Biome> variant, double weight) {
      Preconditions.checkNotNull(replaced, "replaced entry is null");
      Preconditions.checkNotNull(variant, "variant entry is null");
      Preconditions.checkArgument(weight > 0.0, "Weight is less than or equal to 0.0 (got %s)", weight);
      END_BIOMES_MAP.computeIfAbsent(replaced, key -> new WeightedPicker<>()).add(variant, weight);
      ADDED_BIOMES.add(variant);
   }

   public static void addEndMidlandsReplacement(ResourceKey<Biome> highlands, ResourceKey<Biome> midlands, double weight) {
      Preconditions.checkNotNull(highlands, "highlands entry is null");
      Preconditions.checkNotNull(midlands, "midlands entry is null");
      Preconditions.checkArgument(weight > 0.0, "Weight is less than or equal to 0.0 (got %s)", weight);
      END_MIDLANDS_MAP.computeIfAbsent(highlands, key -> new WeightedPicker<>()).add(midlands, weight);
      ADDED_BIOMES.add(midlands);
   }

   public static void addEndBarrensReplacement(ResourceKey<Biome> highlands, ResourceKey<Biome> barrens, double weight) {
      Preconditions.checkNotNull(highlands, "highlands entry is null");
      Preconditions.checkNotNull(barrens, "midlands entry is null");
      Preconditions.checkArgument(weight > 0.0, "Weight is less than or equal to 0.0 (got %s)", weight);
      END_BARRENS_MAP.computeIfAbsent(highlands, key -> new WeightedPicker<>()).add(barrens, weight);
      ADDED_BIOMES.add(barrens);
   }

   public static TheEndBiomeData.Overrides createOverrides(HolderGetter<Biome> biomes) {
      return new TheEndBiomeData.Overrides(biomes);
   }

   static {
      END_BIOMES_MAP.computeIfAbsent(Biomes.THE_END, key -> new WeightedPicker<>()).add(Biomes.THE_END, 1.0);
      END_BIOMES_MAP.computeIfAbsent(Biomes.END_HIGHLANDS, key -> new WeightedPicker<>()).add(Biomes.END_HIGHLANDS, 1.0);
      END_BIOMES_MAP.computeIfAbsent(Biomes.SMALL_END_ISLANDS, key -> new WeightedPicker<>()).add(Biomes.SMALL_END_ISLANDS, 1.0);
      END_MIDLANDS_MAP.computeIfAbsent(Biomes.END_HIGHLANDS, key -> new WeightedPicker<>()).add(Biomes.END_MIDLANDS, 1.0);
      END_BARRENS_MAP.computeIfAbsent(Biomes.END_HIGHLANDS, key -> new WeightedPicker<>()).add(Biomes.END_BARRENS, 1.0);
   }

   public static class Overrides {
      public final Set<Holder<Biome>> customBiomes;
      private final Holder<Biome> endMidlands;
      private final Holder<Biome> endBarrens;
      private final Holder<Biome> endHighlands;
      private final @Nullable Map<Holder<Biome>, WeightedPicker<Holder<Biome>>> endBiomesMap;
      private final @Nullable Map<Holder<Biome>, WeightedPicker<Holder<Biome>>> endMidlandsMap;
      private final @Nullable Map<Holder<Biome>, WeightedPicker<Holder<Biome>>> endBarrensMap;
      private final Map<Sampler, ImprovedNoise> samplers = new WeakHashMap<>();

      public Overrides(HolderGetter<Biome> biomeRegistry) {
         this.customBiomes = TheEndBiomeData.ADDED_BIOMES.stream().<Holder<Biome>>map(biomeRegistry::getOrThrow).collect(Collectors.toSet());
         this.endMidlands = biomeRegistry.getOrThrow(Biomes.END_MIDLANDS);
         this.endBarrens = biomeRegistry.getOrThrow(Biomes.END_BARRENS);
         this.endHighlands = biomeRegistry.getOrThrow(Biomes.END_HIGHLANDS);
         this.endBiomesMap = this.resolveOverrides(biomeRegistry, TheEndBiomeData.END_BIOMES_MAP, Biomes.THE_END);
         this.endMidlandsMap = this.resolveOverrides(biomeRegistry, TheEndBiomeData.END_MIDLANDS_MAP, Biomes.END_MIDLANDS);
         this.endBarrensMap = this.resolveOverrides(biomeRegistry, TheEndBiomeData.END_BARRENS_MAP, Biomes.END_BARRENS);
      }

      private @Nullable Map<Holder<Biome>, WeightedPicker<Holder<Biome>>> resolveOverrides(
         HolderGetter<Biome> biomeRegistry, Map<ResourceKey<Biome>, WeightedPicker<ResourceKey<Biome>>> overrides, ResourceKey<Biome> vanillaKey
      ) {
         Map<Holder<Biome>, WeightedPicker<Holder<Biome>>> result = new Object2ObjectOpenCustomHashMap(
            overrides.size(), TheEndBiomeData.ResourceKeyHashStrategy.INSTANCE
         );

         for (Entry<ResourceKey<Biome>, WeightedPicker<ResourceKey<Biome>>> entry : overrides.entrySet()) {
            WeightedPicker<ResourceKey<Biome>> picker = entry.getValue();
            int count = picker.getEntryCount();
            if (count != 0 && (count != 1 || entry.getKey() != vanillaKey)) {
               result.put(biomeRegistry.getOrThrow(entry.getKey()), picker.map(biomeRegistry::getOrThrow));
            }
         }

         return result.isEmpty() ? null : result;
      }

      public Holder<Biome> pick(int x, int y, int z, Sampler noise, Holder<Biome> vanillaBiome) {
         boolean isMidlands = vanillaBiome.is(this.endMidlands::is);
         if (isMidlands || vanillaBiome.is(this.endBarrens::is)) {
            Holder<Biome> highlandsReplacement = this.pick(this.endHighlands, this.endHighlands, this.endBiomesMap, x, z, noise);
            Map<Holder<Biome>, WeightedPicker<Holder<Biome>>> map = isMidlands ? this.endMidlandsMap : this.endBarrensMap;
            return this.pick(highlandsReplacement, vanillaBiome, map, x, z, noise);
         } else if (!TheEndBiomeData.END_BIOMES_MAP.containsKey(vanillaBiome.unwrapKey().orElseThrow())) {
            throw new IllegalStateException("Biome is not an End biome: " + vanillaBiome);
         } else {
            return this.pick(vanillaBiome, vanillaBiome, this.endBiomesMap, x, z, noise);
         }
      }

      private <T extends Holder<Biome>> T pick(T key, T defaultValue, Map<T, WeightedPicker<T>> pickers, int x, int z, Sampler noise) {
         if (pickers == null) {
            return defaultValue;
         }

         WeightedPicker<T> picker = pickers.get(key);
         if (picker == null) {
            return defaultValue;
         }

         int count = picker.getEntryCount();
         return count != 0 && (count != 1 || !key.is(this.endHighlands::is))
            ? picker.pickFromNoise(((MultiNoiseSamplerHooks)noise).fabric_getEndBiomesSampler(), x / 64.0, 0.0, z / 64.0)
            : defaultValue;
      }
   }

   enum ResourceKeyHashStrategy implements Strategy<Holder<?>> {
      INSTANCE;

      public boolean equals(Holder<?> a, Holder<?> b) {
         if (a == b) {
            return true;
         } else if (a != null && b != null) {
            return a.kind() != b.kind() ? false : (Boolean)a.unwrap().map(key -> b.unwrapKey().get() == key, b.value()::equals);
         } else {
            return false;
         }
      }

      public int hashCode(Holder<?> a) {
         return a == null ? 0 : (Integer)a.unwrap().map(System::identityHashCode, Object::hashCode);
      }
   }
}
