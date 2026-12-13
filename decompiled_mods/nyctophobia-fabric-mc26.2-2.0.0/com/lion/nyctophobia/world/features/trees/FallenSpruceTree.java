package com.lion.nyctophobia.world.features.trees;

import com.lion.nyctophobia.world.features.trees.config.NTreeFeatureConfig;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

public class FallenSpruceTree extends BaseSpruceTree {
   private final boolean mossy;

   public FallenSpruceTree(Codec<NTreeFeatureConfig> configCodec, boolean mossy) {
      super(configCodec);
      this.mossy = mossy;
   }

   @Override
   public boolean place(FeaturePlaceContext<NTreeFeatureConfig> context) {
      WorldGenLevel world = context.level();
      BlockPos blockPos = context.origin();
      RandomSource random = context.random();
      BlockState wood = ((NTreeFeatureConfig)context.config()).woodState;
      Axis axis = random.nextBoolean() ? Axis.X : Axis.Z;
      Direction direction = Direction.fromAxisAndDirection(axis, random.nextBoolean() ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE);
      int length = random.nextInt(9) + 2;
      if (!world.getBlockState(blockPos).isAir()) {
         return false;
      }

      for (int i = 0;
         i < length
            && (
               world.getBlockState(blockPos.relative(direction, i).below()).isRedstoneConductor(world, blockPos.relative(direction, i).below())
                  || world.getBlockState(blockPos.relative(direction, i).below()).getBlock() == Blocks.SOUL_SAND
            )
            && this.canBeReplaced(world.getBlockState(blockPos.relative(direction, i)));
         i++
      ) {
         world.setBlock(blockPos.relative(direction, i), (BlockState)wood.setValue(BlockStateProperties.AXIS, axis), 2);
         if (this.mossy && random.nextBoolean() && world.getBlockState(blockPos.relative(direction, i).above()).isAir()) {
            world.setBlock(blockPos.relative(direction, i).above(), Blocks.MOSS_CARPET.defaultBlockState(), 2);
         }
      }

      return false;
   }

   private boolean canBeReplaced(BlockState state) {
      return state.getBlock() instanceof VegetationBlock || state.isAir();
   }
}
