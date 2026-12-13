package net.caffeinemc.mods.sodium.client.model.color;

import java.util.Arrays;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.model.quad.blender.BlendedColorProvider;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class DefaultColorProviders {
   public static ColorProvider<BlockState> adapt(BlockTintSource color) {
      return new DefaultColorProviders.VanillaAdapter(color);
   }

   public static ColorProvider<BlockState> adapt(BlockTintSource[] colors) {
      return new DefaultColorProviders.VanillaAdapter(colors);
   }

   public static class FoliageColorProvider<T> extends BlendedColorProvider<T> {
      public static final ColorProvider<BlockState> BLOCKS = new DefaultColorProviders.FoliageColorProvider<>();

      private FoliageColorProvider() {
      }

      @Override
      protected int getColor(LevelSlice slice, T state, BlockPos pos) {
         return 0xFF000000 | BiomeColors.getAverageFoliageColor(slice, pos);
      }
   }

   public static class GrassColorProvider<T> extends BlendedColorProvider<T> {
      public static final ColorProvider<BlockState> BLOCKS = new DefaultColorProviders.GrassColorProvider<>();

      private GrassColorProvider() {
      }

      @Override
      protected int getColor(LevelSlice slice, T state, BlockPos pos) {
         return 0xFF000000 | BiomeColors.getAverageGrassColor(slice, pos);
      }
   }

   private static class VanillaAdapter implements ColorProvider<BlockState> {
      private final BlockTintSource[] color;

      private VanillaAdapter(BlockTintSource color) {
         this.color = new BlockTintSource[]{color};
      }

      public VanillaAdapter(BlockTintSource[] colors) {
         this.color = colors;
      }

      public void getColors(LevelSlice slice, BlockPos pos, MutableBlockPos scratchPos, BlockState state, ModelQuadView quad, int[] output, boolean smooth) {
         if (quad.getTintIndex() >= this.color.length) {
            Arrays.fill(output, -1);
         } else {
            Arrays.fill(output, 0xFF000000 | this.color[quad.getTintIndex()].colorInWorld(state, slice, pos));
         }
      }
   }
}
