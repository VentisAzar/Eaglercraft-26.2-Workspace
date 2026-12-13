package biomesoplenty.worldgen.feature.tree;

import biomesoplenty.worldgen.feature.configurations.BasicTreeConfiguration;
import com.mojang.serialization.Codec;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageSetter;

public class BasicTreeFeature extends BOPTreeFeature<BasicTreeConfiguration> {
   public BasicTreeFeature(Codec<BasicTreeConfiguration> codec) {
      super(codec);
   }

   protected boolean doPlace(
      WorldGenLevel world,
      RandomSource random,
      BlockPos pos,
      BiConsumer<BlockPos, BlockState> roots,
      BiConsumer<BlockPos, BlockState> logs,
      FoliageSetter leaves,
      TreeConfiguration configBase
   ) {
      BasicTreeConfiguration config = (BasicTreeConfiguration)configBase;
      int height = random.nextInt(config.maxHeight - config.minHeight) + config.minHeight;
      boolean hasSpace = true;
      if (pos.getY() >= world.getMinY() + 1 && pos.getY() + height + 1 <= world.getMaxY()) {
         for (int y = pos.getY(); y <= pos.getY() + 1 + height; y++) {
            int radius = 1;
            if (y == pos.getY()) {
               radius = 0;
            }

            if (y >= pos.getY() + 1 + height - 2) {
               radius = 2;
            }

            for (int x = pos.getX() - radius; x <= pos.getX() + radius && hasSpace; x++) {
               for (int z = pos.getZ() - radius; z <= pos.getZ() + radius && hasSpace; z++) {
                  if (y >= world.getMinY() && y < world.getMaxY()) {
                     if (!this.canReplace(world, new BlockPos(x, y, z))) {
                        hasSpace = false;
                     }
                  } else {
                     hasSpace = false;
                  }
               }
            }
         }

         if (!hasSpace) {
            return false;
         }

         BlockPos soilPos = pos.below();
         Block soil = world.getBlockState(soilPos).getBlock();
         if (world.getBlockState(pos.below()).getBlock() == Blocks.GRASS_BLOCK || world.getBlockState(pos.below()).getBlock() == Blocks.MYCELIUM) {
            world.setBlock(soilPos, Blocks.DIRT.defaultBlockState(), 3);
         }

         int leavesLayers = config.leafLayers - 1;

         for (int y = pos.getY() + height - leavesLayers; y <= pos.getY() + height; y++) {
            int currentLayer = y - (pos.getY() + height);
            int leavesRadius = config.maxLeavesRadius - currentLayer / config.leavesLayerHeight;

            for (int x = pos.getX() - leavesRadius; x <= pos.getX() + leavesRadius; x++) {
               int xDiff = x - pos.getX();

               for (int z = pos.getZ() - leavesRadius; z <= pos.getZ() + leavesRadius; z++) {
                  int zDiff = z - pos.getZ();
                  if (Math.abs(xDiff) != leavesRadius || Math.abs(zDiff) != leavesRadius || random.nextInt(2) != 0 && currentLayer != 0) {
                     BlockPos leavesPos = new BlockPos(x, y, z);
                     if (this.canReplace(world, leavesPos)) {
                        if (config.altFoliageProvider.getState(world, random, pos) != Blocks.AIR.defaultBlockState()) {
                           if (random.nextInt(4) == 0) {
                              this.placeAltLeaves(world, leavesPos, leaves, config);
                           } else {
                              this.placeLeaves(world, leavesPos, leaves, config);
                           }
                        } else {
                           this.placeLeaves(world, leavesPos, leaves, config);
                        }
                     }

                     int hanging_height = random.nextInt(2) + 1;
                     if (config.hangingProvider.getState(world, random, pos) != Blocks.AIR.defaultBlockState() && random.nextInt(2) == 0) {
                        for (int i = 0; i < hanging_height; i++) {
                           if (this.canReplace(world, leavesPos.below(i))) {
                              this.setHanging(world, leavesPos.below(i), config);
                           }
                        }
                     }
                  }
               }
            }
         }

         this.generateTrunk(world, pos, height, logs, config);
         if (config.vineProvider.getState(world, random, pos) != Blocks.AIR.defaultBlockState()) {
            for (int y = pos.getY() - leavesLayers + height; y <= pos.getY() + height; y++) {
               int currentLayer = y - (pos.getY() + height);
               int leavesRadius = config.maxLeavesRadius + config.leavesOffset - currentLayer / config.leavesLayerHeight;

               for (int x = pos.getX() - leavesRadius; x <= pos.getX() + leavesRadius; x++) {
                  for (int z = pos.getZ() - leavesRadius; z <= pos.getZ() + leavesRadius; z++) {
                     BlockPos blockpos3 = new BlockPos(x, y, z);
                     if (world.getBlockState(blockpos3).is(BlockTags.LEAVES)) {
                        BlockPos westPos = blockpos3.west();
                        BlockPos eastPos = blockpos3.east();
                        BlockPos northPos = blockpos3.north();
                        BlockPos southPos = blockpos3.south();
                        if (random.nextInt(4) == 0 && this.canPlaceVinesOn(world, westPos)) {
                           this.extendVines(world, random, westPos, Direction.EAST, config);
                        }

                        if (random.nextInt(4) == 0 && this.canPlaceVinesOn(world, eastPos)) {
                           this.extendVines(world, random, eastPos, Direction.WEST, config);
                        }

                        if (random.nextInt(4) == 0 && this.canPlaceVinesOn(world, northPos)) {
                           this.extendVines(world, random, northPos, Direction.SOUTH, config);
                        }

                        if (random.nextInt(4) == 0 && this.canPlaceVinesOn(world, southPos)) {
                           this.extendVines(world, random, southPos, Direction.NORTH, config);
                        }
                     }
                  }
               }
            }
         }

         if (config.trunkFruitProvider.getState(world, random, pos) != Blocks.AIR.defaultBlockState() && random.nextInt(5) == 0 && height > 5) {
            for (int l3 = 0; l3 < 2; l3++) {
               for (Direction Direction : Plane.HORIZONTAL) {
                  if (random.nextInt(4 - l3) == 0) {
                     Direction Direction1 = Direction.getOpposite();
                     this.generateTrunkFruit(
                        world, random, random.nextInt(3), pos.offset(Direction1.getStepX(), height - 5 + l3, Direction1.getStepZ()), Direction, config
                     );
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   protected void generateTrunk(WorldGenLevel world, BlockPos start, int height, BiConsumer<BlockPos, BlockState> logs, BasicTreeConfiguration config) {
      for (int layer = 0; layer < height; layer++) {
         BlockPos blockpos2 = start.above(layer);
         if (this.canReplace(world, blockpos2)) {
            this.placeLog(world, start.above(layer), logs, config);
         }
      }
   }

   private void generateTrunkFruit(WorldGenLevel world, RandomSource random, int age, BlockPos pos, Direction direction, BasicTreeConfiguration config) {
      if (config.trunkFruitProvider.getState(world, random, pos) == Blocks.COCOA.defaultBlockState()) {
         this.setBlock(
            world,
            pos,
            (BlockState)((BlockState)config.trunkFruitProvider.getState(world, random, pos).setValue(CocoaBlock.AGE, age))
               .setValue(CocoaBlock.FACING, direction)
         );
      } else {
         this.setBlock(world, pos, (BlockState)config.trunkFruitProvider.getState(world, random, pos).setValue(CocoaBlock.FACING, direction));
      }
   }

   private BlockState getVineStateForSide(WorldGenLevel level, RandomSource random, BlockPos pos, Direction side, BasicTreeConfiguration config) {
      return config.vineProvider.getState(level, random, pos).getBlock() instanceof VineBlock
         ? (BlockState)config.vineProvider.getState(level, random, pos).setValue(VineBlock.getPropertyForFace(side), true)
         : config.vineProvider.getState(level, random, pos);
   }

   private void extendVines(WorldGenLevel world, RandomSource random, BlockPos pos, Direction side, BasicTreeConfiguration config) {
      BlockState vineState = this.getVineStateForSide(world, random, pos, side, config);
      this.setBlock(world, pos, vineState);
      int length = 4;

      for (BlockPos var8 = pos.below(); this.canPlaceVinesOn(world, var8) && length > 0; length--) {
         this.setBlock(world, var8, vineState);
         var8 = var8.below();
      }
   }

   protected boolean canPlaceVinesOn(LevelAccessor world, BlockPos pos) {
      return world.getBlockState(pos).isAir();
   }
}
