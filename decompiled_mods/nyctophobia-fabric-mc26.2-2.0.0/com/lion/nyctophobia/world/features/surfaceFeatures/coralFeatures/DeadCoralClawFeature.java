package com.lion.nyctophobia.world.features.surfaceFeatures.coralFeatures;

import com.google.common.collect.Lists;
import com.lion.nyctophobia.world.features.surfaceFeatures.DeadCoralFeature;
import com.mojang.serialization.Codec;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class DeadCoralClawFeature extends DeadCoralFeature {
   public DeadCoralClawFeature(Codec<NoneFeatureConfiguration> codec) {
      super(codec);
   }

   @Override
   protected boolean generateCoral(LevelAccessor world, RandomSource random, BlockPos pos, BlockState state) {
      if (!this.generateCoralPiece(world, random, pos, state)) {
         return false;
      }

      Direction direction = Plane.HORIZONTAL.getRandomDirection(world.getRandom());
      int i = random.nextInt(2) + 2;
      List<Direction> list = Lists.newArrayList(new Direction[]{direction, direction.getClockWise(), direction.getCounterClockWise()});
      Collections.shuffle(list, new Random());

      for (Direction direction2 : list.subList(0, i)) {
         MutableBlockPos mutable = pos.mutable();
         int j = random.nextInt(2) + 1;
         mutable.move(direction2);
         int k;
         Direction direction3;
         if (direction2 == direction) {
            direction3 = direction;
            k = random.nextInt(3) + 2;
         } else {
            mutable.move(Direction.UP);
            Direction[] directions = new Direction[]{direction2, Direction.UP};
            direction3 = (Direction)Util.getRandom(directions, world.getRandom());
            k = random.nextInt(3) + 3;
         }

         for (int directions = 0; directions < j && this.generateCoralPiece(world, random, mutable, state); directions++) {
            mutable.move(direction3);
         }

         mutable.move(direction3.getOpposite());
         mutable.move(Direction.UP);

         for (int var17 = 0; var17 < k; var17++) {
            mutable.move(direction);
            if (!this.generateCoralPiece(world, random, mutable, state)) {
               break;
            }

            if (random.nextFloat() < 0.25F) {
               mutable.move(Direction.UP);
            }
         }
      }

      return true;
   }
}
