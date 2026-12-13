package dev.architectury.fluid;

import com.mojang.serialization.Codec;
import dev.architectury.fluid.fabric.FluidStackTemplateImpl;
import dev.architectury.hooks.fluid.FluidStackTemplateHooks;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class FluidStackTemplate implements DataComponentHolder {
   private static final FluidStackTemplate.FluidStackTemplateAdapter<Object, Object> ADAPTER = adapt(FluidStackTemplate::getValue, FluidStackTemplate::new);
   public static final Codec<FluidStackTemplate> CODEC = ADAPTER.codec();
   public static final StreamCodec<RegistryFriendlyByteBuf, FluidStackTemplate> STREAM_CODEC = ADAPTER.streamCodec();
   private final Object value;

   private FluidStackTemplate(Supplier<Fluid> fluid, long amount, DataComponentPatch patch) {
      this(ADAPTER.of(fluid, amount, patch));
   }

   private FluidStackTemplate(Object value) {
      this.value = Objects.requireNonNull(value);
   }

   private Object getValue() {
      return this.value;
   }

   @ExpectPlatform
   @Transformed
   private static FluidStackTemplate.FluidStackTemplateAdapter<Object, Object> adapt(
      Function<FluidStackTemplate, Object> toValue, Function<Object, FluidStackTemplate> fromValue
   ) {
      return FluidStackTemplateImpl.adapt(toValue, fromValue);
   }

   public static Object of(FluidStackTemplate stack) {
      return new FluidStackTemplate(stack);
   }

   public static FluidStackTemplate of(Holder<Fluid> fluid, long amount) {
      return new FluidStackTemplate(fluid::value, amount, DataComponentPatch.EMPTY);
   }

   public static FluidStackTemplate of(Holder<Fluid> fluid, long amount, DataComponentPatch patch) {
      return new FluidStackTemplate(fluid::value, amount, patch);
   }

   public FluidStack create() {
      return FluidStack.create((Fluid)this.fluid().value(), this.amount(), this.getPatch());
   }

   public Holder<Fluid> fluid() {
      return ADAPTER.fluid(this.value);
   }

   public long amount() {
      return ADAPTER.amount(this.value);
   }

   public DataComponentMap getComponents() {
      return ADAPTER.components(this.value);
   }

   public DataComponentPatch getPatch() {
      return ADAPTER.patch(this.value);
   }

   public void apply(DataComponentPatch patch) {
      ADAPTER.apply(this.value, patch);
   }

   public void apply(int amount, DataComponentPatch patch) {
      ADAPTER.apply(this.value, amount, patch);
   }

   public String getTranslationKey() {
      return FluidStackTemplateHooks.getTranslationKey(this);
   }

   public FluidStackTemplate copy() {
      return new FluidStackTemplate(ADAPTER.copy(this.value));
   }

   @Override
   public int hashCode() {
      return ADAPTER.hashCode(this.value);
   }

   @Override
   public boolean equals(Object o) {
      return !(o instanceof FluidStackTemplate) ? false : this.isFluidStackEqual((FluidStackTemplate)o);
   }

   public boolean isFluidStackEqual(FluidStackTemplate other) {
      return this.fluid() == other.fluid() && this.amount() == other.amount() && this.isComponentEqual(other);
   }

   public boolean isFluidEqual(FluidStackTemplate other) {
      return this.fluid() == other.fluid();
   }

   public boolean isComponentEqual(FluidStackTemplate other) {
      DataComponentMap patch = this.getComponents();
      DataComponentMap otherPatch = other.getComponents();
      return Objects.equals(patch, otherPatch);
   }

   public static FluidStackTemplate read(RegistryFriendlyByteBuf buf) {
      return FluidStackTemplateHooks.read(buf);
   }

   public static Optional<FluidStackTemplate> read(Provider provider, Tag tag) {
      return FluidStackTemplateHooks.read(provider, tag);
   }

   public void write(RegistryFriendlyByteBuf buf) {
      FluidStackTemplateHooks.write(this, buf);
   }

   public Tag write(Provider provider, Tag tag) {
      return FluidStackTemplateHooks.write(provider, this, tag);
   }

   public FluidStackTemplate copyWithAmount(long amount) {
      return new FluidStackTemplate(() -> (Fluid)this.fluid().value(), amount, this.getPatch());
   }

   @Internal
   public static void init() {
   }

   @Internal
   public interface FluidStackTemplateAdapter<T, R> {
      T of(Supplier<Fluid> var1, long var2, @Nullable DataComponentPatch var4);

      Holder<Fluid> fluid(T var1);

      long amount(T var1);

      T withAmount(T var1, int var2);

      DataComponentMap components(T var1);

      DataComponentPatch patch(T var1);

      R apply(T var1, DataComponentPatch var2);

      R apply(T var1, int var2, DataComponentPatch var3);

      @Nullable
      <D> D get(T var1, DataComponentType<D> var2);

      @Nullable
      <D> D get(T var1, Supplier<DataComponentType<D>> var2);

      T copy(T var1);

      int hashCode(T var1);

      Codec<FluidStackTemplate> codec();

      StreamCodec<RegistryFriendlyByteBuf, FluidStackTemplate> streamCodec();
   }
}
