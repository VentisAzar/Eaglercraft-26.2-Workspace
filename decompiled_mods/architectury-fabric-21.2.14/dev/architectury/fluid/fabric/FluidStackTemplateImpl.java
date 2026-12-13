package dev.architectury.fluid.fabric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.architectury.fluid.FluidStackTemplate;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public enum FluidStackTemplateImpl implements FluidStackTemplate.FluidStackTemplateAdapter<FluidStackTemplateImpl.Pair, FluidStackImpl.Pair> {
   INSTANCE;

   public static Function<FluidStackTemplate, Object> toValue;
   public static Function<Object, FluidStackTemplate> fromValue;

   public static FluidStackTemplate.FluidStackTemplateAdapter<Object, Object> adapt(
      Function<FluidStackTemplate, Object> toValue, Function<Object, FluidStackTemplate> fromValue
   ) {
      FluidStackTemplateImpl.toValue = toValue;
      FluidStackTemplateImpl.fromValue = fromValue;
      return INSTANCE;
   }

   public FluidStackTemplateImpl.Pair of(Supplier<Fluid> fluid, long amount, @Nullable DataComponentPatch patch) {
      Fluid fluidType = Objects.requireNonNull(fluid).get();
      if (fluidType instanceof FlowingFluid flowingFluid) {
         fluidType = flowingFluid.getSource();
      }

      return new FluidStackTemplateImpl.Pair(fluidType, patch, amount);
   }

   public Holder<Fluid> fluid(FluidStackTemplateImpl.Pair object) {
      return object.fluid.builtInRegistryHolder();
   }

   public long amount(FluidStackTemplateImpl.Pair object) {
      return object.amount;
   }

   public FluidStackTemplateImpl.Pair withAmount(FluidStackTemplateImpl.Pair object, int amount) {
      return new FluidStackTemplateImpl.Pair(object.fluid, object.components, amount);
   }

   public DataComponentMap components(FluidStackTemplateImpl.Pair value) {
      return value.components;
   }

   public DataComponentPatch patch(FluidStackTemplateImpl.Pair value) {
      return value.components.asPatch();
   }

   public FluidStackImpl.Pair apply(FluidStackTemplateImpl.Pair value, DataComponentPatch patch) {
      FluidStackImpl.Pair newPair = new FluidStackImpl.Pair(value.fluid, value.components, value.amount);
      newPair.components.applyPatch(patch);
      return newPair;
   }

   public FluidStackImpl.Pair apply(FluidStackTemplateImpl.Pair value, int amount, DataComponentPatch patch) {
      FluidStackImpl.Pair newPair = new FluidStackImpl.Pair(value.fluid, value.components, amount);
      newPair.components.applyPatch(patch);
      return newPair;
   }

   public <D> @org.jspecify.annotations.Nullable D get(FluidStackTemplateImpl.Pair value, DataComponentType<D> type) {
      return (D)value.components.get(type);
   }

   public <D> @org.jspecify.annotations.Nullable D get(FluidStackTemplateImpl.Pair value, Supplier<DataComponentType<D>> type) {
      return (D)value.components.get(type.get());
   }

   public FluidStackTemplateImpl.Pair copy(FluidStackTemplateImpl.Pair value) {
      return new FluidStackTemplateImpl.Pair(value.fluid, value.components.copy(), value.amount);
   }

   public int hashCode(FluidStackTemplateImpl.Pair value) {
      int code = 1;
      code = 31 * code + value.fluid.hashCode();
      code = 31 * code + Long.hashCode(value.amount);
      return 31 * code + value.components.hashCode();
   }

   @Override
   public Codec<FluidStackTemplate> codec() {
      return RecordCodecBuilder.create(
         instance -> instance.group(
               BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("fluid").forGetter(FluidStackTemplate::fluid),
               Codec.LONG
                  .validate(
                     value -> value.compareTo(0L) >= 0 && value.compareTo(Long.MAX_VALUE) <= 0
                        ? DataResult.success(value)
                        : DataResult.error(() -> "Value must be non-negative: " + value)
                  )
                  .fieldOf("amount")
                  .forGetter(FluidStackTemplate::amount),
               DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStackTemplate::getPatch)
            )
            .apply(instance, FluidStackTemplate::of)
      );
   }

   @Override
   public StreamCodec<RegistryFriendlyByteBuf, FluidStackTemplate> streamCodec() {
      return StreamCodec.composite(
         ByteBufCodecs.holderRegistry(Registries.FLUID),
         FluidStackTemplate::fluid,
         StreamCodec.of(ByteBuf::writeLong, ByteBuf::readLong),
         FluidStackTemplate::amount,
         DataComponentPatch.STREAM_CODEC,
         FluidStackTemplate::getPatch,
         FluidStackTemplate::of
      );
   }

   static {
      FluidStackTemplate.init();
   }

   public static class Pair {
      public final Fluid fluid;
      public final PatchedDataComponentMap components;
      public final long amount;

      public Pair(Fluid fluid, @Nullable DataComponentPatch patch, long amount) {
         this(
            fluid,
            patch == null ? new PatchedDataComponentMap(DataComponentMap.EMPTY) : PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, patch),
            amount
         );
      }

      public Pair(Fluid fluid, PatchedDataComponentMap components, long amount) {
         this.fluid = fluid;
         this.components = components;
         this.amount = amount;
      }

      public FluidVariant toVariant() {
         return FluidVariant.of(this.fluid, this.getPatch());
      }

      public DataComponentPatch getPatch() {
         return this.amount > 0L && this.fluid != Fluids.EMPTY ? DataComponentPatch.EMPTY : this.components.asPatch();
      }
   }
}
