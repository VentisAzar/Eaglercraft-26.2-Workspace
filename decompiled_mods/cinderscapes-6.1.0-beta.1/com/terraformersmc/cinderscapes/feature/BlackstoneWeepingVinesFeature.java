package com.terraformersmc.cinderscapes.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class BlackstoneWeepingVinesFeature extends Feature<NoneFeatureConfiguration> {
   public BlackstoneWeepingVinesFeature() {
      super(NoneFeatureConfiguration.CODEC);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      RandomSource random = context.random();
      BlockPos pos = context.origin();
      WorldGenLevel level = context.level();
      if (!level.isEmptyBlock(pos)) {
         return false;
      }

      Block block = level.getBlockState(pos.above()).getBlock();
      if (block != Blocks.BLACKSTONE && block != Blocks.NETHER_WART_BLOCK) {
         return false;
      }

      this.generateNetherWartBlocksInArea(level, random, pos);
      this.generateVinesInArea(level, random, pos);
      return true;
   }

   private void generateNetherWartBlocksInArea(WorldGenLevel level, RandomSource random, BlockPos pos) {
      level.setBlock(pos, Blocks.NETHER_WART_BLOCK.defaultBlockState(), 2);
      MutableBlockPos mutable = new MutableBlockPos();
      MutableBlockPos mutable2 = new MutableBlockPos();

      for (int i = 0; i < 200; i++) {
         mutable.setWithOffset(pos, random.nextInt(6) - random.nextInt(6), random.nextInt(2) - random.nextInt(5), random.nextInt(6) - random.nextInt(6));
         if (level.isEmptyBlock(mutable)) {
            int j = 0;

            for (Direction direction : Direction.values()) {
               BlockState state = level.getBlockState(mutable2.setWithOffset(mutable, direction));
               if (state.is(Blocks.BLACKSTONE) || state.is(Blocks.NETHER_WART_BLOCK)) {
                  j++;
               }

               if (j > 1) {
                  break;
               }
            }

            if (j == 1) {
               level.setBlock(mutable, Blocks.NETHER_WART_BLOCK.defaultBlockState(), 2);
            }
         }
      }
   }

   private void generateVinesInArea(WorldGenLevel level, RandomSource random, BlockPos pos) {
      MutableBlockPos mutable = new MutableBlockPos();

      for (int i = 0; i < 100; i++) {
         mutable.setWithOffset(pos, random.nextInt(8) - random.nextInt(8), random.nextInt(2) - random.nextInt(7), random.nextInt(8) - random.nextInt(8));
         if (level.isEmptyBlock(mutable)) {
            BlockState state = level.getBlockState(mutable.above());
            if (state.is(Blocks.BLACKSTONE) || state.is(Blocks.NETHER_WART_BLOCK)) {
               int j = Mth.nextInt(random, 1, 8);
               if (random.nextInt(6) == 0) {
                  j *= 2;
               }

               if (random.nextInt(5) == 0) {
                  j = 1;
               }

               generateVineColumn(level, random, mutable, j);
            }
         }
      }
   }

   public static void generateVineColumn(WorldGenLevel level, RandomSource random, MutableBlockPos pos, int length) {
      for (int i = 0; i <= length; i++) {
         if (level.isEmptyBlock(pos)) {
            if (i == length || !level.isEmptyBlock(pos.below())) {
               level.setBlock(pos, Blocks.WEEPING_VINES.defaultBlockState(), 2);
               break;
            }

            level.setBlock(pos, Blocks.WEEPING_VINES_PLANT.defaultBlockState(), 2);
         }

         pos.move(Direction.DOWN);
      }
   }
}
