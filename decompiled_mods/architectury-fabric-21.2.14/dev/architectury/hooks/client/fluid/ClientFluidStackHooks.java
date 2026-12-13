package dev.architectury.hooks.client.fluid;

import dev.architectury.fluid.FluidStack;
import dev.architectury.hooks.client.fluid.fabric.ClientFluidStackHooksImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

public class ClientFluidStackHooks {
   private ClientFluidStackHooks() {
   }

   @ExpectPlatform
   @Nullable
   @Transformed
   public static TextureAtlasSprite getStillTexture(@Nullable BlockAndLightGetter level, @Nullable BlockPos pos, FluidState state) {
      return ClientFluidStackHooksImpl.getStillTexture(level, pos, state);
   }

   @ExpectPlatform
   @Nullable
   @Transformed
   public static TextureAtlasSprite getStillTexture(FluidStack stack) {
      return ClientFluidStackHooksImpl.getStillTexture(stack);
   }

   @ExpectPlatform
   @Nullable
   @Transformed
   public static TextureAtlasSprite getStillTexture(Fluid fluid) {
      return ClientFluidStackHooksImpl.getStillTexture(fluid);
   }

   @ExpectPlatform
   @Nullable
   @Transformed
   public static TextureAtlasSprite getFlowingTexture(@Nullable BlockAndLightGetter level, @Nullable BlockPos pos, FluidState state) {
      return ClientFluidStackHooksImpl.getFlowingTexture(level, pos, state);
   }

   @ExpectPlatform
   @Nullable
   @Transformed
   public static TextureAtlasSprite getFlowingTexture(FluidStack stack) {
      return ClientFluidStackHooksImpl.getFlowingTexture(stack);
   }

   @ExpectPlatform
   @Nullable
   @Transformed
   public static TextureAtlasSprite getFlowingTexture(Fluid fluid) {
      return ClientFluidStackHooksImpl.getFlowingTexture(fluid);
   }

   @ExpectPlatform
   @Transformed
   public static int getColor(@Nullable BlockAndLightGetter level, @Nullable BlockPos pos, FluidState state) {
      return ClientFluidStackHooksImpl.getColor(level, pos, state);
   }

   @ExpectPlatform
   @Transformed
   public static int getColor(FluidStack stack) {
      return ClientFluidStackHooksImpl.getColor(stack);
   }

   @ExpectPlatform
   @Transformed
   public static int getColor(Fluid fluid) {
      return ClientFluidStackHooksImpl.getColor(fluid);
   }
}
