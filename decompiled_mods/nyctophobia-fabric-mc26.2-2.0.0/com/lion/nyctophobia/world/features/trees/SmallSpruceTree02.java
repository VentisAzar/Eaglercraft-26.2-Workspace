package com.lion.nyctophobia.world.features.trees;

import com.lion.nyctophobia.world.features.surfaceFeatures.FeatureHelper;
import com.lion.nyctophobia.world.features.trees.config.NTreeFeatureConfig;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

public class SmallSpruceTree02 extends BaseSpruceTree {
   private final int trunkHeight = 12;

   public SmallSpruceTree02(Codec<NTreeFeatureConfig> configCodec) {
      super(configCodec);
   }

   @Override
   public boolean place(FeaturePlaceContext<NTreeFeatureConfig> context) {
      WorldGenLevel world = context.level();
      BlockPos blockPos = context.origin();
      MutableBlockPos mutable = new MutableBlockPos().set(blockPos);
      BlockState wood = ((NTreeFeatureConfig)context.config()).woodState;
      BlockState leaf = ((NTreeFeatureConfig)context.config()).leafState;
      int offsetTrunk = context.random().nextInt(2);
      if (!FeatureHelper.canBePlaced(world, blockPos.below(), world.getBlockState(blockPos.below()))) {
         return false;
      }

      if (!FeatureHelper.canGenerate(world, blockPos, 12)) {
         return false;
      }

      for (int i = 0; i < 12 + offsetTrunk; i++) {
         world.setBlock(blockPos.above(i), wood, 2);
         mutable.move(0, 1, 0);
      }

      this.setLeaves(context, mutable.offset(0, 2, 0), leaf);
      this.setLeaves(context, mutable.offset(0, 1, 0), leaf);
      this.setLeaves(context, mutable.offset(0, 0, 0), leaf);
      this.randomSpreadOne(context, mutable.offset(0, 0, 0), false, 2);
      this.generateOneStar(context, mutable.offset(0, -1, 0), false);
      this.randomSpreadOne(context, mutable.offset(0, -2, 0), false, 2);
      this.randomSpreadTwo(context, mutable.offset(0, -3, 0), false, 2);
      this.generateOneStar(context, mutable.offset(0, -4, 0), false);
      this.randomSpreadOne(context, mutable.offset(0, -5, 0), false, 2);
      this.generateTwoStar(context, mutable.offset(0, -6, 0), false);
      this.randomSpreadTwo(context, mutable.offset(0, -7, 0), false, 2);
      this.generateTwoStar(context, mutable.offset(0, -8, 0), false);
      this.randomSpreadThree(context, mutable.offset(0, -8, 0), false, 4);
      this.randomSpreadTwo(context, mutable.offset(0, -9, 0), false, 2);
      this.generateOneStar(context, mutable.offset(0, -10, 0), false);
      this.randomSpreadTwo(context, mutable.offset(0, -10, 0), false, 2);
      this.generateThreeStar(context, mutable.offset(0, -11, 0), false);
      return false;
   }
}
