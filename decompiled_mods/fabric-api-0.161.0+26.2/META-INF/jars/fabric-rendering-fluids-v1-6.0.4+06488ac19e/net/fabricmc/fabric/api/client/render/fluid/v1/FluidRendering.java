package net.fabricmc.fabric.api.client.render.fluid.v1;

import net.fabricmc.fabric.impl.client.rendering.fluid.FluidRenderingImpl;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.FluidRenderer.Output;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public final class FluidRendering {
   private FluidRendering() {
   }

   public static void render(
      FluidRenderer fluidRenderer,
      FluidRenderHandler handler,
      BlockAndTintGetter level,
      BlockPos pos,
      Output output,
      BlockState blockState,
      FluidState fluidState,
      FluidRendering.DefaultRenderer defaultRenderer
   ) {
      FluidRenderingImpl.render(fluidRenderer, handler, level, pos, output, blockState, fluidState, defaultRenderer);
   }

   public interface DefaultRenderer {
      default void render(
         FluidRenderer fluidRenderer,
         FluidRenderHandler handler,
         BlockAndTintGetter level,
         BlockPos pos,
         Output output,
         BlockState blockState,
         FluidState fluidState
      ) {
         FluidRenderingImpl.renderVanillaDefault(fluidRenderer, level, pos, output, blockState, fluidState);
      }
   }
}
