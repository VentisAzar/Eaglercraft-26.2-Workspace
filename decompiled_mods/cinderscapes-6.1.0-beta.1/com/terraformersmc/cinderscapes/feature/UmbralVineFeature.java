package com.terraformersmc.cinderscapes.feature;

import com.terraformersmc.cinderscapes.block.GhastlyEctoplasmBlock;
import com.terraformersmc.cinderscapes.init.CinderscapesBlocks;
import com.terraformersmc.cinderscapes.util.MathHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction8;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class UmbralVineFeature extends Feature<NoneFeatureConfiguration> {
   public UmbralVineFeature() {
      super(NoneFeatureConfiguration.CODEC);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      RandomSource random = context.random();
      BlockPos pos = context.origin();
      WorldGenLevel level = context.level();

      while (pos.getY() > context.chunkGenerator().getSeaLevel()) {
         if (level.getBlockState(pos).getBlock() == Blocks.NETHERRACK && !level.isEmptyBlock(pos.above())) {
            boolean airBelow = false;

            for (int y = 0; y < 6; y++) {
               if (level.isEmptyBlock(pos.below(y))) {
                  airBelow = true;
               }
            }

            if (airBelow) {
               if (level.isEmptyBlock(pos.north()) && !level.isEmptyBlock(pos.south()) && !level.isEmptyBlock(pos.east()) && !level.isEmptyBlock(pos.west())) {
                  return this.angleVine(level, pos, Direction8.NORTH, random);
               }

               if (level.isEmptyBlock(pos.south()) && !level.isEmptyBlock(pos.north()) && !level.isEmptyBlock(pos.east()) && !level.isEmptyBlock(pos.west())) {
                  return this.angleVine(level, pos, Direction8.SOUTH, random);
               }

               if (level.isEmptyBlock(pos.east()) && !level.isEmptyBlock(pos.south()) && !level.isEmptyBlock(pos.north()) && !level.isEmptyBlock(pos.west())) {
                  return this.angleVine(level, pos, Direction8.EAST, random);
               }

               if (level.isEmptyBlock(pos.west()) && !level.isEmptyBlock(pos.south()) && !level.isEmptyBlock(pos.east()) && !level.isEmptyBlock(pos.north())) {
                  return this.angleVine(level, pos, Direction8.WEST, random);
               }
            }
         }

         pos = pos.below();
      }

      return false;
   }

   public boolean angleVine(WorldGenLevel level, BlockPos origin, Direction8 dir, RandomSource random) {
      int eightWayOffset = random.nextBoolean() ? 1 : -1;
      return this.buildVine(level, origin, dir, random)
         || this.buildVine(level, origin, this.getEightWayClockwiseRotation(dir, eightWayOffset), random)
         || this.buildVine(level, origin, this.getEightWayClockwiseRotation(dir, -eightWayOffset), random);
   }

   public boolean buildVine(WorldGenLevel level, BlockPos origin, Direction8 dir, RandomSource random) {
      ChunkPos chunkOrigin = ChunkPos.containing(origin);
      MutableBlockPos terminus = origin.mutable();
      terminus.move(5 * dir.getStepX(), 0, 5 * dir.getStepZ());

      while (chunkOrigin.getChessboardDistance(ChunkPos.containing(terminus)) < 2) {
         if (level.getBlockState(terminus).getBlock() == Blocks.NETHERRACK) {
            return modifiedLine(level, CinderscapesBlocks.TWILIGHT_VINE_BLOCK.defaultBlockState(), terminus, origin, random);
         }

         terminus.move(dir.getStepX(), 0, dir.getStepZ());
      }

      return false;
   }

   public static boolean modifiedLine(WorldGenLevel level, BlockState state, BlockPos to, BlockPos from, RandomSource random) {
      int dx = to.getX() - from.getX();
      int dy = to.getY() - from.getY();
      int dz = to.getZ() - from.getZ();
      int dt = Math.max(Math.max(Math.abs(dx), Math.abs(dy)), Math.abs(dz));
      int randomDroop = -(random.nextInt(dt / 2) + 1);
      dt = Math.round(MathHelper.max(Math.abs(dx), Math.abs(dy), Math.abs(dz), Math.abs(randomDroop)));

      for (float t = 0.0F; t < dt; t += 0.25F) {
         BlockPos pos = BlockPos.containing(
            from.getX() + (float)dx / dt * t,
            from.getY() + (float)dy / dt * t + MathHelper.map(t * t - dt * t, -dt * dt / 4.0F, 0.0F, randomDroop, 0.0F),
            from.getZ() + (float)dz / dt * t
         );
         if (!level.isEmptyBlock(pos) && level.getBlockState(pos).getBlock() != Blocks.NETHERRACK) {
            return false;
         }
      }

      for (float t = 0.0F; t < dt; t += 0.25F) {
         BlockPos pos = BlockPos.containing(
            from.getX() + (float)dx / dt * t,
            from.getY() + (float)dy / dt * t + MathHelper.map(t * t - dt * t, -dt * dt / 4.0F, 0.0F, randomDroop, 0.0F),
            from.getZ() + (float)dz / dt * t
         );
         level.setBlock(pos, state, 0);
         if (random.nextFloat() > 0.8F) {
            int ectoHeight = random.nextInt(3) + 1;
            boolean clear = true;

            for (int i = 1; i <= ectoHeight; i++) {
               if (!level.isEmptyBlock(pos.below(i))) {
                  clear = false;
               }
            }

            if (clear) {
               for (int i = 1; i <= ectoHeight; i++) {
                  if (level.isEmptyBlock(pos.below(i))) {
                     BlockState ectoState = ((GhastlyEctoplasmBlock)CinderscapesBlocks.GHASTLY_ECTOPLASM).typeOf(GhastlyEctoplasmBlock.Type.MIDDLE);
                     if (i == ectoHeight) {
                        ectoState = ((GhastlyEctoplasmBlock)CinderscapesBlocks.GHASTLY_ECTOPLASM).typeOf(GhastlyEctoplasmBlock.Type.BOTTOM);
                     }

                     if (i == 1 && ectoHeight >= 3) {
                        ectoState = ((GhastlyEctoplasmBlock)CinderscapesBlocks.GHASTLY_ECTOPLASM).typeOf(GhastlyEctoplasmBlock.Type.TOP);
                     }

                     level.setBlock(pos.below(i), ectoState, 0);
                  }
               }
            }
         }
      }

      return true;
   }

   private Direction8 getEightWayClockwiseRotation(Direction8 direction, int increment) {
      assert increment >= -8;
      return Direction8.values()[(direction.ordinal() + increment + 8) % 8];
   }
}
