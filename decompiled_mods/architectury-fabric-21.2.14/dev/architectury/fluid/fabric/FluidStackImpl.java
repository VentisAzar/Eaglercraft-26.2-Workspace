package dev.architectury.fluid.fabric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.architectury.fluid.FluidStack;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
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
public enum FluidStackImpl implements FluidStack.FluidStackAdapter<FluidStackImpl.Pair> {
   INSTANCE;

   public static Function<FluidStack, Object> toValue;
   public static Function<Object, FluidStack> fromValue;

   public static FluidStack.FluidStackAdapter<Object> adapt(Function<FluidStack, Object> toValue, Function<Object, FluidStack> fromValue) {
      FluidStackImpl.toValue = toValue;
      FluidStackImpl.fromValue = fromValue;
      return INSTANCE;
   }

   public FluidStackImpl.Pair create(Supplier<Fluid> fluid, long amount, @Nullable DataComponentPatch patch) {
      Fluid fluidType = Objects.requireNonNull(fluid).get();
      if (fluidType instanceof FlowingFluid flowingFluid) {
         fluidType = flowingFluid.getSource();
      }

      return new FluidStackImpl.Pair(fluidType, patch, amount);
   }

   public Supplier<Fluid> getRawFluidSupplier(FluidStackImpl.Pair object) {
      return () -> object.fluid;
   }

   public Fluid getFluid(FluidStackImpl.Pair object) {
      return object.fluid;
   }

   public long getAmount(FluidStackImpl.Pair object) {
      return object.amount;
   }

   public void setAmount(FluidStackImpl.Pair object, long amount) {
      object.amount = amount;
   }

   public DataComponentPatch getPatch(FluidStackImpl.Pair value) {
      return value.getPatch();
   }

   public PatchedDataComponentMap getComponents(FluidStackImpl.Pair value) {
      return value.components;
   }

   public void applyComponents(FluidStackImpl.Pair value, DataComponentPatch patch) {
      value.components.applyPatch(patch);
   }

   public void applyComponents(FluidStackImpl.Pair value, DataComponentMap patch) {
      value.components.setAll(patch);
   }

   @Nullable
   public <D> D set(FluidStackImpl.Pair value, DataComponentType<D> type, @Nullable D component) {
      return (D)value.components.set(type, component);
   }

   @Nullable
   public <D> D remove(FluidStackImpl.Pair value, DataComponentType<? extends D> type) {
      return (D)value.components.remove(type);
   }

   @Nullable
   public <D> D update(FluidStackImpl.Pair value, DataComponentType<D> type, D component, UnaryOperator<D> updater) {
      return (D)value.components.set(type, updater.apply((D)this.getComponents(value).getOrDefault(type, component)));
   }

   @Nullable
   public <D, U> D update(FluidStackImpl.Pair value, DataComponentType<D> type, D component, U updateContext, BiFunction<D, U, D> updater) {
      return (D)value.components.set(type, updater.apply((D)this.getComponents(value).getOrDefault(type, component), updateContext));
   }

   public FluidStackImpl.Pair copy(FluidStackImpl.Pair value) {
      return new FluidStackImpl.Pair(value.fluid, value.components.copy(), value.amount);
   }

   public int hashCode(FluidStackImpl.Pair value) {
      int code = 1;
      code = 31 * code + value.fluid.hashCode();
      code = 31 * code + Long.hashCode(value.amount);
      return 31 * code + value.components.hashCode();
   }

   @Override
   public Codec<FluidStack> codec() {
      return RecordCodecBuilder.create(
         instance -> instance.group(
               BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("fluid").forGetter(stack -> stack.getFluid().builtInRegistryHolder()),
               Codec.LONG
                  .validate(
                     value -> value.compareTo(0L) >= 0 && value.compareTo(Long.MAX_VALUE) <= 0
                        ? DataResult.success(value)
                        : DataResult.error(() -> "Value must be non-negative: " + value)
                  )
                  .fieldOf("amount")
                  .forGetter(FluidStack::getAmount),
               DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getPatch)
            )
            .apply(instance, FluidStack::create)
      );
   }

   @Override
   public StreamCodec<RegistryFriendlyByteBuf, FluidStack> streamCodec() {
      return StreamCodec.composite(
         ByteBufCodecs.holderRegistry(Registries.FLUID),
         stack -> stack.getFluid().builtInRegistryHolder(),
         StreamCodec.of(ByteBuf::writeLong, ByteBuf::readLong),
         FluidStack::getAmount,
         DataComponentPatch.STREAM_CODEC,
         FluidStack::getPatch,
         FluidStack::create
      );
   }

   static {
      FluidStack.init();
   }

   public static class Pair {
      public Fluid fluid;
      public PatchedDataComponentMap components;
      public long amount;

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
