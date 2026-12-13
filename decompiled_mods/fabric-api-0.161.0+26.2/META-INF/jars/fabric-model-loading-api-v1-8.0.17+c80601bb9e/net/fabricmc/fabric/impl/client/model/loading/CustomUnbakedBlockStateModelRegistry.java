package net.fabricmc.fabric.impl.client.model.loading;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel.Unbaked;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.ExtraCodecs.LateBoundIdMapper;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;

public class CustomUnbakedBlockStateModelRegistry {
   private static final String TYPE_KEY = "fabric:type";
   private static final LateBoundIdMapper<Identifier, MapCodec<? extends CustomUnbakedBlockStateModel>> ID_MAPPER = new LateBoundIdMapper();
   private static final MapCodec<CustomUnbakedBlockStateModel> CUSTOM_MODEL_MAP_CODEC = ID_MAPPER.codec(Identifier.CODEC)
      .dispatchMap("fabric:type", CustomUnbakedBlockStateModel::codec, codec -> codec);
   private static final MapCodec<net.minecraft.client.renderer.block.dispatch.SingleVariant.Unbaked> SIMPLE_MODEL_MAP_CODEC = Variant.MAP_CODEC
      .xmap(
         net.minecraft.client.renderer.block.dispatch.SingleVariant.Unbaked::new, net.minecraft.client.renderer.block.dispatch.SingleVariant.Unbaked::variant
      );
   private static final MapCodec<Either<CustomUnbakedBlockStateModel, net.minecraft.client.renderer.block.dispatch.SingleVariant.Unbaked>> VARIANT_MAP_CODEC = new CustomUnbakedBlockStateModelRegistry.KeyExistsCodec(
      "fabric:type", CUSTOM_MODEL_MAP_CODEC, SIMPLE_MODEL_MAP_CODEC
   );
   private static final Codec<Either<CustomUnbakedBlockStateModel, net.minecraft.client.renderer.block.dispatch.SingleVariant.Unbaked>> VARIANT_CODEC = VARIANT_MAP_CODEC.codec();
   private static final Codec<Weighted<Either<CustomUnbakedBlockStateModel, net.minecraft.client.renderer.block.dispatch.SingleVariant.Unbaked>>> WEIGHTED_VARIANT_CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            VARIANT_MAP_CODEC.forGetter(Weighted::value), ExtraCodecs.POSITIVE_INT.optionalFieldOf("weight", 1).forGetter(Weighted::weight)
         )
         .apply(instance, Weighted::new)
   );
   public static final Codec<net.minecraft.client.renderer.block.dispatch.WeightedVariants.Unbaked> WEIGHTED_MODEL_CODEC = ExtraCodecs.nonEmptyList(
         WEIGHTED_VARIANT_CODEC.listOf()
      )
      .flatComapMap(
         weightedVariants -> new net.minecraft.client.renderer.block.dispatch.WeightedVariants.Unbaked(
            WeightedList.of(
               Lists.transform(weightedVariants, weighted -> weighted.map(either -> (Unbaked)either.map(Function.identity(), Function.identity())))
            )
         ),
         model -> {
            List<Weighted<Unbaked>> entries = model.entries().unwrap();
            List<Weighted<Either<CustomUnbakedBlockStateModel, net.minecraft.client.renderer.block.dispatch.SingleVariant.Unbaked>>> weightedVariants = new ArrayList<>(
               entries.size()
            );

            for (Weighted<Unbaked> weighted : entries) {
               switch ((Unbaked)weighted.value()) {
                  case CustomUnbakedBlockStateModel custom:
                     weightedVariants.add(new Weighted(Either.left(custom), weighted.weight()));
                     break;
                  case net.minecraft.client.renderer.block.dispatch.SingleVariant.Unbaked simple:
                     weightedVariants.add(new Weighted(Either.right(simple), weighted.weight()));
                     break;
                  default:
                     return DataResult.error(() -> "Only custom models or single variants are supported");
               }
            }

            return DataResult.success(weightedVariants);
         }
      );
   public static final Codec<Unbaked> MODEL_CODEC = Codec.either(WEIGHTED_MODEL_CODEC, VARIANT_CODEC)
      .flatComapMap(either -> (Unbaked)either.map(Function.identity(), right -> (Unbaked)right.map(Function.identity(), Function.identity())), model -> {
         Objects.requireNonNull(model);

         return switch (model) {
            case CustomUnbakedBlockStateModel custom -> DataResult.success(Either.right(Either.left(custom)));
            case net.minecraft.client.renderer.block.dispatch.SingleVariant.Unbaked simple -> DataResult.success(Either.right(Either.right(simple)));
            case net.minecraft.client.renderer.block.dispatch.WeightedVariants.Unbaked weighted -> DataResult.success(Either.left(weighted));
            default -> DataResult.error(() -> "Only a custom model or a single variant or a list of variants are supported");
         };
      });

   public static void register(Identifier id, MapCodec<? extends CustomUnbakedBlockStateModel> codec) {
      ID_MAPPER.put(id, codec);
   }

   private static class KeyExistsCodec<E, N> extends MapCodec<Either<E, N>> {
      private final String key;
      private final MapCodec<E> exists;
      private final MapCodec<N> notExists;

      KeyExistsCodec(String key, MapCodec<E> exists, MapCodec<N> notExists) {
         this.key = key;
         this.exists = exists;
         this.notExists = notExists;
      }

      public <T> Stream<T> keys(DynamicOps<T> ops) {
         return Stream.concat(this.exists.keys(ops), this.notExists.keys(ops));
      }

      public <T> DataResult<Either<E, N>> decode(DynamicOps<T> ops, MapLike<T> input) {
         return input.get(this.key) != null ? this.exists.decode(ops, input).map(Either::left) : this.notExists.decode(ops, input).map(Either::right);
      }

      public <T> RecordBuilder<T> encode(Either<E, N> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
         return (RecordBuilder<T>)input.map(left -> this.exists.encode(left, ops, prefix), right -> this.notExists.encode(right, ops, prefix));
      }

      public String toString() {
         return "KeyExistsCodec[" + this.key + " " + this.exists + " " + this.notExists + "]";
      }
   }
}
