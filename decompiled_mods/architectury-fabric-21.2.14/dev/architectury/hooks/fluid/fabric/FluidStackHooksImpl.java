package dev.architectury.hooks.fluid.fabric;

import com.mojang.logging.LogUtils;
import dev.architectury.fluid.FluidStack;
import java.util.Optional;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class FluidStackHooksImpl {
   private static final Logger LOGGER = LogUtils.getLogger();

   public static Component getName(FluidStack stack) {
      return FluidVariantAttributes.getName(FluidStackHooksFabric.toFabric(stack));
   }

   public static String getTranslationKey(FluidStack stack) {
      Identifier id = BuiltInRegistries.FLUID.getKey(stack.getFluid());
      return "block." + id.getNamespace() + "." + id.getPath();
   }

   public static FluidStack read(RegistryFriendlyByteBuf buf) {
      return (FluidStack)FluidStack.STREAM_CODEC.decode(buf);
   }

   public static void write(FluidStack stack, RegistryFriendlyByteBuf buf) {
      FluidStack.STREAM_CODEC.encode(buf, stack);
   }

   public static Optional<FluidStack> read(Provider provider, Tag tag) {
      return FluidStack.CODEC
         .parse(provider.createSerializationContext(NbtOps.INSTANCE), tag)
         .resultOrPartial(string -> LOGGER.error("Tried to load invalid fluid stack: '{}'", string));
   }

   public static FluidStack readOptional(Provider provider, CompoundTag tag) {
      return tag.isEmpty() ? FluidStack.empty() : read(provider, tag).orElse(FluidStack.empty());
   }

   public static Tag write(Provider provider, FluidStack stack, Tag tag) {
      return (Tag)FluidStack.CODEC.encode(stack, provider.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow(IllegalStateException::new);
   }

   public static long bucketAmount() {
      return 81000L;
   }

   public static int getLuminosity(FluidStack fluid, @Nullable Level level, @Nullable BlockPos pos) {
      return FluidVariantAttributes.getLuminance(FluidStackHooksFabric.toFabric(fluid));
   }

   public static int getTemperature(FluidStack fluid, @Nullable Level level, @Nullable BlockPos pos) {
      return FluidVariantAttributes.getTemperature(FluidStackHooksFabric.toFabric(fluid));
   }

   public static int getTemperature(Fluid fluid, @Nullable Level level, @Nullable BlockPos pos) {
      return FluidVariantAttributes.getTemperature(FluidVariant.of(fluid));
   }

   public static int getViscosity(FluidStack fluid, @Nullable Level level, @Nullable BlockPos pos) {
      return FluidVariantAttributes.getViscosity(FluidStackHooksFabric.toFabric(fluid), level);
   }

   public static int getViscosity(Fluid fluid, @Nullable Level level, @Nullable BlockPos pos) {
      return FluidVariantAttributes.getViscosity(FluidVariant.of(fluid), level);
   }
}
