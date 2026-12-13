package com.terraformersmc.cinderscapes.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ShroomlightBushFeature extends Feature<NoneFeatureConfiguration> {
   public ShroomlightBushFeature() {
      super(NoneFeatureConfiguration.CODEC);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      BlockPos pos = context.origin();
      WorldGenLevel level = context.level();

      while (pos.getY() > 3) {
         if (pos.getY() <= 124 && !level.isEmptyBlock(pos.below())) {
            int x = -1;

            label85:
            while (true) {
               if (x > 1) {
                  for (int xi = -1; xi <= 1; xi++) {
                     for (int yi = -1; yi <= 1; yi++) {
                        for (int zi = -1; zi <= 1; zi++) {
                           BlockPos question = pos.east(xi).above(yi).south(zi);
                           if (Math.sqrt(xi * xi + yi * yi + zi * zi) <= 1.5) {
                              level.setBlock(question, Blocks.SHROOMLIGHT.defaultBlockState(), 0);
                           }
                        }
                     }
                  }

                  return true;
               }

               for (int y = -1; y <= 2; y++) {
                  for (int z = -1; z <= 1; z++) {
                     Block block = level.getBlockState(pos.above(y).north(z).east(x)).getBlock();
                     if (y >= 0
                        ? block != Blocks.AIR
                        : block != Blocks.NETHERRACK && !block.defaultBlockState().is(BlockTags.WART_BLOCKS) && !block.defaultBlockState().is(BlockTags.NYLIUM)
                        )
                      {
                        break label85;
                     }
                  }
               }

               x++;
            }
         }

         pos = pos.below();
      }

      return false;
   }
}
