package dev.architectury.hooks.fluid;

import dev.architectury.fluid.FluidStack;
import dev.architectury.hooks.fluid.fabric.FluidStackHooksImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

public class FluidStackHooks {
   private FluidStackHooks() {
   }

   @ExpectPlatform
   @Transformed
   public static Component getName(FluidStack stack) {
      return FluidStackHooksImpl.getName(stack);
   }

   @ExpectPlatform
   @Transformed
   public static String getTranslationKey(FluidStack stack) {
      return FluidStackHooksImpl.getTranslationKey(stack);
   }

   @ExpectPlatform
   @Transformed
   public static FluidStack read(RegistryFriendlyByteBuf buf) {
      return FluidStackHooksImpl.read(buf);
   }

   @ExpectPlatform
   @Transformed
   public static void write(FluidStack stack, RegistryFriendlyByteBuf buf) {
      FluidStackHooksImpl.write(stack, buf);
   }

   @ExpectPlatform
   @Transformed
   public static Optional<FluidStack> read(Provider provider, Tag tag) {
      return FluidStackHooksImpl.read(provider, tag);
   }

   @ExpectPlatform
   @Transformed
   public static FluidStack readOptional(Provider provider, CompoundTag tag) {
      return FluidStackHooksImpl.readOptional(provider, tag);
   }

   @ExpectPlatform
   @Transformed
   public static Tag write(Provider provider, FluidStack stack, Tag tag) {
      return FluidStackHooksImpl.write(provider, stack, tag);
   }

   @ExpectPlatform
   @Transformed
   public static long bucketAmount() {
      return FluidStackHooksImpl.bucketAmount();
   }

   @ExpectPlatform
   @Transformed
   public static int getLuminosity(FluidStack fluid, @Nullable Level level, @Nullable BlockPos pos) {
      return FluidStackHooksImpl.getLuminosity(fluid, level, pos);
   }

   @ExpectPlatform
   @Transformed
   public static int getTemperature(FluidStack fluid, @Nullable Level level, @Nullable BlockPos pos) {
      return FluidStackHooksImpl.getTemperature(fluid, level, pos);
   }

   @ExpectPlatform
   @Transformed
   public static int getTemperature(Fluid fluid, @Nullable Level level, @Nullable BlockPos pos) {
      return FluidStackHooksImpl.getTemperature(fluid, level, pos);
   }

   @ExpectPlatform
   @Transformed
   public static int getViscosity(FluidStack fluid, @Nullable Level level, @Nullable BlockPos pos) {
      return FluidStackHooksImpl.getViscosity(fluid, level, pos);
   }

   @ExpectPlatform
   @Transformed
   public static int getViscosity(Fluid fluid, @Nullable Level level, @Nullable BlockPos pos) {
      return FluidStackHooksImpl.getViscosity(fluid, level, pos);
   }
}
