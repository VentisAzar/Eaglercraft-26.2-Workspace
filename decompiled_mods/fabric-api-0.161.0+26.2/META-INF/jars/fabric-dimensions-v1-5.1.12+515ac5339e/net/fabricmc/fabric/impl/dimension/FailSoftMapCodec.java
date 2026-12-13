package net.fabricmc.fabric.impl.dimension;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.codecs.BaseMapCodec;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public record FailSoftMapCodec<K, V>(Codec<K> keyCodec, Codec<V> elementCodec) implements BaseMapCodec<K, V>, Codec<Map<K, V>> {
   private static final Logger LOGGER = LoggerFactory.getLogger("FailSoftMapCodec");

   public <T> DataResult<Pair<Map<K, V>, T>> decode(DynamicOps<T> ops, T input) {
      return ops.getMap(input).setLifecycle(Lifecycle.stable()).flatMap(map -> this.decode(ops, map)).map(r -> Pair.of(r, input));
   }

   public <T> DataResult<T> encode(Map<K, V> input, DynamicOps<T> ops, T prefix) {
      return this.encode(input, ops, ops.mapBuilder()).build(prefix);
   }

   public <T> DataResult<Map<K, V>> decode(DynamicOps<T> ops, MapLike<T> input) {
      Builder<K, V> builder = ImmutableMap.builder();
      input.entries().forEach(pair -> {
         try {
            DataResult<K> k = this.keyCodec().parse(ops, pair.getFirst());
            DataResult<V> v = this.elementCodec().parse(ops, pair.getSecond());
            Optional<K> optionalK = k.result();
            Optional<V> optionalV = v.result();
            if (optionalK.isEmpty()) {
               LOGGER.error("Failed to decode key {} from {}  {}", new Object[]{k, pair, k.resultOrPartial()});
            }

            if (optionalV.isEmpty()) {
               LOGGER.error("Failed to decode value {} from {}  {}", new Object[]{k, pair, v.resultOrPartial()});
            }

            if (optionalK.isPresent() && optionalV.isPresent()) {
               builder.put(optionalK.get(), optionalV.get());
            }
         } catch (Throwable e) {
            LOGGER.error("Decoding {}", pair, e);
         }
      });
      Map<K, V> elements = builder.build();
      return DataResult.success(elements);
   }

   @Override
   public String toString() {
      return "FailSoftMapCodec[" + this.keyCodec + " -> " + this.elementCodec + "]";
   }
}
