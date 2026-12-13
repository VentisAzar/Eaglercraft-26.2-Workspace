package com.lion.nyctophobia.world.features.trees;

import com.lion.nyctophobia.world.features.surfaceFeatures.FeatureHelper;
import com.lion.nyctophobia.world.features.trees.config.NTreeFeatureConfig;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

public class LargeSpruceTree01 extends BaseSpruceTree {
   private final int trunkHeight = 18;

   public LargeSpruceTree01(Codec<NTreeFeatureConfig> configCodec) {
      super(configCodec);
   }

   @Override
   public boolean place(FeaturePlaceContext<NTreeFeatureConfig> context) {
      WorldGenLevel world = context.level();
      BlockPos blockPos = context.origin();
      MutableBlockPos mutable = new MutableBlockPos().set(blockPos);
      BlockState wood = ((NTreeFeatureConfig)context.config()).woodState;
      BlockState leaf = ((NTreeFeatureConfig)context.config()).leafState;
      int offsetTrunk = context.random().nextInt(3);
      if (!FeatureHelper.canBePlaced(world, blockPos.below(), world.getBlockState(blockPos.below()))) {
         return false;
      }

      if (!FeatureHelper.canGenerate(world, blockPos, 18)) {
         return false;
      }

      for (int i = 0; i < 18 + offsetTrunk; i++) {
         world.setBlock(blockPos.above(i), wood, 2);
         mutable.move(0, 1, 0);
      }

      this.setLeaves(context, mutable.offset(0, 2, 0), leaf);
      this.setLeaves(context, mutable.offset(0, 1, 0), leaf);
      this.setLeaves(context, mutable.offset(0, 0, 0), leaf);
      this.randomSpreadTwo(context, mutable.offset(0, -1, 0), true, 2);
      this.randomSpreadOne(context, mutable.offset(0, -2, 0), false, 2);
      this.generateOneStar(context, mutable.offset(0, -3, 0), false);
      this.randomSpreadTwo(context, mutable.offset(0, -3, 0), false, 5);
      this.randomSpreadTwo(context, mutable.offset(0, -4, 0), false, 2);
      this.randomSpreadTwo(context, mutable.offset(0, -5, 0), false, 2);
      this.generateTwoStar(context, mutable.offset(0, -6, 0), false);
      this.randomSpreadThree(context, mutable.offset(0, -6, 0), true, 4);
      this.generateBranchesOne(context, mutable.offset(0, -6, 0), 1);
      this.randomSpreadTwo(context, mutable.offset(0, -7, 0), false, 2);
      this.generateOneStar(context, mutable.offset(0, -8, 0), false);
      this.randomSpreadTwo(context, mutable.offset(0, -8, 0), false, 2);
      this.generateTwoStar(context, mutable.offset(0, -9, 0), false);
      this.generateTwoStar(context, mutable.offset(0, -10, 0), false);
      this.randomSpreadThree(context, mutable.offset(0, -10, 0), false, 4);
      this.generateBranchesOne(context, mutable.offset(0, -10, 0), 1);
      this.generateThreeStar(context, mutable.offset(0, -11, 0), true);
      this.generateThreeStar(context, mutable.offset(0, -12, 0), false);
      this.randomSpreadFour(context, mutable.offset(0, -12, 0), false, 4);
      this.generateFourStar(context, mutable.offset(0, -13, 0), false);
      this.generateThreeStar(context, mutable.offset(0, -14, 0), false);
      this.generateBranchesOne(context, mutable.offset(0, -14, 0), 1);
      this.generateFourStar(context, mutable.offset(0, -15, 0), false);
      this.generateTwoStar(context, mutable.offset(0, -16, 0), true);
      return false;
   }
}
