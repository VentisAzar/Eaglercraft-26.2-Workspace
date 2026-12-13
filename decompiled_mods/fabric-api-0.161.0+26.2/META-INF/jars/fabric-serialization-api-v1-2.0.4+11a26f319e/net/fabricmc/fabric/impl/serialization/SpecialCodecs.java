package net.fabricmc.fabric.impl.serialization;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public interface SpecialCodecs {
   Codec<long[]> LONG_ARRAY = Codec.LONG_STREAM.xmap(LongStream::toArray, LongStream::of);
   Codec<byte[]> BYTE_ARRAY = Codec.BYTE_BUFFER.xmap(buf -> {
      if (buf.hasArray()) {
         return buf.array();
      }

      byte[] bytes = new byte[buf.capacity()];
      buf.get(bytes);
      return bytes;
   }, ByteBuffer::wrap);
   MapCodec<Collection<String>> KEYS_EXTRACT = new MapCodec<Collection<String>>() {
      public <T> DataResult<Collection<String>> decode(DynamicOps<T> ops, MapLike<T> input) {
         return DataResult.success(input.entries().map(entry -> (String)ops.getStringValue(entry.getFirst()).getOrThrow()).toList());
      }

      public <T> RecordBuilder<T> encode(Collection<String> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
         return prefix;
      }

      public <T> Stream<T> keys(DynamicOps<T> ops) {
         return Stream.empty();
      }
   };

   static MapCodec<Boolean> contains(final String key) {
      return new MapCodec<Boolean>() {
         public <T> DataResult<Boolean> decode(DynamicOps<T> ops, MapLike<T> input) {
            return DataResult.success(input.get(key) != null);
         }

         public <T> RecordBuilder<T> encode(Boolean input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return prefix;
         }

         public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.empty();
         }
      };
   }
}
