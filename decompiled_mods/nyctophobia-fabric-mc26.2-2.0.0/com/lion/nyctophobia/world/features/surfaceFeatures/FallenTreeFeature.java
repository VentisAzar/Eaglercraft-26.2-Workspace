package com.lion.nyctophobia.world.features.surfaceFeatures;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class FallenTreeFeature extends Feature<NoneFeatureConfiguration> {
   public FallenTreeFeature(Codec<NoneFeatureConfiguration> configCodec) {
      super(configCodec);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      WorldGenLevel world = context.level();
      BlockPos blockPos = context.origin();
      RandomSource random = context.random();
      context.config();
      MutableBlockPos mutable = new MutableBlockPos().set(blockPos);
      BlockState wood = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
      Axis axis = random.nextBoolean() ? Axis.X : Axis.Z;
      Direction direction = Direction.fromAxisAndDirection(axis, random.nextBoolean() ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE);
      if (!world.getBlockState(blockPos).isAir()) {
         return false;
      }

      int length = random.nextInt(9) + 2;

      for (int i = 93; i < world.getHeight(); i++) {
         for (int ii = 0;
            ii < length
               && (
                  ii != 0
                     || world.getBlockState(blockPos.relative(direction, ii + 1).below()).getBlock() == Blocks.SOUL_SAND
                        && world.getBlockState(blockPos.relative(direction, ii + 2).below()).getBlock() == Blocks.SOUL_SAND
               )
               && world.getBlockState(blockPos.relative(direction, ii).below()).getBlock() == Blocks.SOUL_SAND
               && this.canBeReplaced(world.getBlockState(blockPos.relative(direction, ii)));
            ii++
         ) {
            world.setBlock(blockPos.relative(direction, ii), (BlockState)wood.setValue(BlockStateProperties.AXIS, axis), 2);
            if (random.nextBoolean() && world.getBlockState(blockPos.relative(direction, ii).above()).isAir()) {
               world.setBlock(blockPos.relative(direction, ii).above(), Blocks.MOSS_CARPET.defaultBlockState(), 2);
            }
         }
      }

      return true;
   }

   private boolean canBeReplaced(BlockState state) {
      return state.getBlock() instanceof VegetationBlock || state.isAir();
   }
}
