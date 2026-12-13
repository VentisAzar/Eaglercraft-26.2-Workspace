package net.caffeinemc.mods.sodium.fabric.render;

import java.util.Arrays;
import net.caffeinemc.mods.sodium.client.model.color.ColorProvider;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.render.helper.ColorHelper;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

public class FabricColorProviders {
   public static ColorProvider<FluidState> adapt(@Nullable BlockTintSource handler) {
      return new FabricColorProviders.FabricFluidAdapter(handler);
   }

   private static class FabricFluidAdapter implements ColorProvider<FluidState> {
      private final @Nullable BlockTintSource handler;

      public FabricFluidAdapter(@Nullable BlockTintSource handler) {
         this.handler = handler;
      }

      public void getColors(LevelSlice slice, BlockPos pos, MutableBlockPos scratchPos, FluidState state, ModelQuadView quad, int[] output, boolean smooth) {
         if (this.handler == null) {
            Arrays.fill(output, -1);
         } else {
            int color = this.handler.colorInWorld(state.createLegacyBlock(), slice, pos);
            color = ColorHelper.makeOpaqueIfTransparent(color);
            Arrays.fill(output, color);
         }
      }
   }
}
