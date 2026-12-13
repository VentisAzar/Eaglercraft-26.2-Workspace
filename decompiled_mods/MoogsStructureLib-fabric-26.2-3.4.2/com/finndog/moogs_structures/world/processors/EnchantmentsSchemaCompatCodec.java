package com.finndog.moogs_structures.world.processors;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class EnchantmentsSchemaCompatCodec {
   private static final String COMPONENTS_FIELD = "components";
   private static final String ENCHANTMENTS_KEY = "minecraft:enchantments";
   private static final String STORED_ENCHANTMENTS_KEY = "minecraft:stored_enchantments";
   private static final String LEVELS_FIELD = "levels";

   private EnchantmentsSchemaCompatCodec() {
   }

   public static <A> Codec<A> wrap(final Codec<A> inner) {
      return new Codec<A>() {
         public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
            T normalised = EnchantmentsSchemaCompatCodec.normalise(ops, input);
            return inner.decode(ops, normalised);
         }

         public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
            return inner.encode(input, ops, prefix);
         }

         @Override
         public String toString() {
            return "EnchantmentsSchemaCompat[" + inner + "]";
         }
      };
   }

   private static <T> T normalise(DynamicOps<T> ops, T input) {
      Optional<MapLike<T>> rootOpt = ops.getMap(input).result();
      if (rootOpt.isEmpty()) {
         return input;
      }

      MapLike<T> root = rootOpt.get();
      T components = (T)root.get("components");
      if (components == null) {
         return input;
      }

      Optional<MapLike<T>> compMapOpt = ops.getMap(components).result();
      if (compMapOpt.isEmpty()) {
         return input;
      }

      MapLike<T> compMap = compMapOpt.get();
      Map<T, T> rewrittenComponents = new LinkedHashMap<>();
      boolean[] changed = new boolean[]{false};
      compMap.entries().forEach(pair -> {
         T key = (T)pair.getFirst();
         T value = (T)pair.getSecond();
         String keyStr = (String)ops.getStringValue(key).result().orElse(null);
         if ("minecraft:enchantments".equals(keyStr) || "minecraft:stored_enchantments".equals(keyStr)) {
            Optional<MapLike<T>> valueMap = ops.getMap(value).result();
            if (valueMap.isPresent()) {
               T levels = (T)valueMap.get().get("levels");
               if (levels != null) {
                  rewrittenComponents.put(key, levels);
                  changed[0] = true;
                  return;
               }
            }
         }

         rewrittenComponents.put(key, value);
      });
      if (!changed[0]) {
         return input;
      }

      T newComponents = (T)ops.createMap(rewrittenComponents);
      Map<T, T> rewrittenRoot = new LinkedHashMap<>();
      root.entries().forEach(pair -> {
         T key = (T)pair.getFirst();
         T value = (T)pair.getSecond();
         String keyStr = (String)ops.getStringValue(key).result().orElse(null);
         if ("components".equals(keyStr)) {
            rewrittenRoot.put(key, newComponents);
         } else {
            rewrittenRoot.put(key, value);
         }
      });
      return (T)ops.createMap(rewrittenRoot);
   }
}
