package com.crispytwig.naturalist.world.entity.variant;

import com.crispytwig.naturalist.Naturalist;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.ValueInput;

public final class MobVariantUtil {
   private MobVariantUtil() {
   }

   public static Optional<Reference<MobVariant>> byId(Provider provider, ResourceKey<Registry<MobVariant>> registryKey, Identifier id) {
      return provider.lookup(registryKey).flatMap(lookup -> lookup.get(ResourceKey.create(registryKey, id)));
   }

   public static Optional<Reference<MobVariant>> byKey(Provider provider, ResourceKey<Registry<MobVariant>> registryKey, ResourceKey<MobVariant> key) {
      return provider.lookup(registryKey).flatMap(lookup -> lookup.get(key));
   }

   public static Optional<Identifier> readVariantId(CompoundTag tag, String[] legacyNames) {
      Tag value = tag.get("Variant");
      if (value instanceof StringTag var7) {
         StringTag var10000 = var7;

         try {
            var9 = var10000.value();
         } catch (Throwable var6) {
            throw new MatchException(var6.toString(), var6);
         }

         String var5 = var9;
         String string = var5;
         return Optional.ofNullable(Identifier.tryParse(string));
      } else if (legacyNames != null && legacyNames.length > 0 && value instanceof NumericTag numeric) {
         String name = legacyNames[Math.floorMod(numeric.intValue(), legacyNames.length)];
         return Optional.of(Naturalist.location(name));
      } else {
         return Optional.empty();
      }
   }

   public static Optional<Identifier> readVariantId(ValueInput input, String[] legacyNames) {
      Optional<String> string = input.getString("Variant");
      if (string.isPresent()) {
         return Optional.ofNullable(Identifier.tryParse(string.get()));
      }

      if (legacyNames != null && legacyNames.length > 0) {
         Optional<Integer> index = input.getInt("Variant");
         if (index.isPresent()) {
            return Optional.of(Naturalist.location(legacyNames[Math.floorMod(index.get(), legacyNames.length)]));
         }
      }

      return Optional.empty();
   }

   public static Optional<Reference<MobVariant>> selectVariantForSpawn(ServerLevelAccessor level, BlockPos pos, ResourceKey<Registry<MobVariant>> registryKey) {
      Optional<Registry<MobVariant>> maybeRegistry = level.registryAccess().lookup(registryKey);
      if (maybeRegistry.isEmpty()) {
         return Optional.empty();
      }

      Registry<MobVariant> registry = maybeRegistry.get();
      Holder<Biome> biome = level.getBiome(pos);
      List<Reference<MobVariant>> pool = registry.listElements()
         .filter(holder -> ((MobVariant)holder.value()).weight() > 0)
         .filter(holder -> ((MobVariant)holder.value()).biomes().map(biomes -> biomes.contains(biome)).orElse(false))
         .toList();
      if (pool.isEmpty()) {
         pool = registry.listElements().filter(holder -> ((MobVariant)holder.value()).weight() > 0 && ((MobVariant)holder.value()).biomes().isEmpty()).toList();
      }

      return weightedChoice(highestPriority(pool), level.getRandom());
   }

   private static List<Reference<MobVariant>> highestPriority(List<Reference<MobVariant>> pool) {
      int max = pool.stream().mapToInt(holder -> ((MobVariant)holder.value()).priority()).max().orElse(0);
      return pool.stream().filter(holder -> ((MobVariant)holder.value()).priority() == max).toList();
   }

   private static Optional<Reference<MobVariant>> weightedChoice(List<Reference<MobVariant>> pool, RandomSource random) {
      int total = pool.stream().mapToInt(holderx -> ((MobVariant)holderx.value()).weight()).sum();
      if (total <= 0) {
         return Optional.empty();
      }

      int roll = random.nextInt(total);

      for (Reference<MobVariant> holder : pool) {
         roll -= ((MobVariant)holder.value()).weight();
         if (roll < 0) {
            return Optional.of(holder);
         }
      }

      return Optional.empty();
   }
}
