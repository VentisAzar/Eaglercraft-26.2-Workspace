package biomesoplenty.worldgen.feature.tree;

import biomesoplenty.worldgen.feature.configurations.TwigletTreeConfiguration;
import com.mojang.serialization.Codec;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageSetter;

public class TwigletTreeFeature extends BOPTreeFeature<TwigletTreeConfiguration> {
   public TwigletTreeFeature(Codec<TwigletTreeConfiguration> codec) {
      super(codec);
   }

   protected boolean doPlace(
      WorldGenLevel world,
      RandomSource random,
      BlockPos startPos,
      BiConsumer<BlockPos, BlockState> roots,
      BiConsumer<BlockPos, BlockState> logs,
      FoliageSetter leaves,
      TreeConfiguration configBase
   ) {
      TwigletTreeConfiguration config = (TwigletTreeConfiguration)configBase;

      while (
         startPos.getY() >= world.getMinY() + 1
            && startPos.getY() <= world.getMaxY() - 1
            && (world.isEmptyBlock(startPos) || world.getBlockState(startPos).is(BlockTags.LEAVES))
      ) {
         startPos = startPos.below();
      }

      if (world.getBlockState(startPos).getBlock() == Blocks.BEDROCK) {
         return false;
      }

      int height = config.minHeight + random.nextInt(1 + config.maxHeight - config.minHeight);
      int baseHeight = height / 3;
      BlockPos pos = startPos.above();

      for (int y = 0; y < height; y++) {
         if (!this.placeLog(world, pos.above(y), logs, config)) {
            return true;
         }

         float leafChance = (height - y) % 2 == 0 ? config.leafChanceEven : config.leafChanceOdd;
         if (y > baseHeight) {
            if (random.nextFloat() < leafChance) {
               this.placeLeaves(world, pos.offset(1, y, 0), leaves, config);
            }

            if (random.nextFloat() < leafChance) {
               this.placeLeaves(world, pos.offset(-1, y, 0), leaves, config);
            }

            if (random.nextFloat() < leafChance) {
               this.placeLeaves(world, pos.offset(0, y, 1), leaves, config);
            }

            if (random.nextFloat() < leafChance) {
               this.placeLeaves(world, pos.offset(0, y, -1), leaves, config);
            }

            for (Direction dir : Plane.HORIZONTAL) {
               BlockPos fruitPos = pos.offset(dir.getStepX(), y, dir.getStepZ());
               BlockState trunkFruit = config.trunkFruitProvider.getState(world, random, fruitPos);
               if (trunkFruit.getBlock() != Blocks.AIR && random.nextInt(4) == 0) {
                  if (trunkFruit.getBlock() == Blocks.COCOA) {
                     fruitPos = pos.offset(dir.getOpposite().getStepX(), 0, dir.getOpposite().getStepZ());
                  }

                  this.generateTrunkFruit(world, random.nextInt(3), fruitPos, dir, config);
               }
            }
         }
      }

      this.placeLeaves(world, pos.offset(0, height, 0), leaves, config);
      return true;
   }

   private void generateTrunkFruit(WorldGenLevel world, int age, BlockPos pos, Direction direction, TwigletTreeConfiguration config) {
      BlockState trunkFruit = config.trunkFruitProvider.getState(world, world.getRandom(), pos);
      if (trunkFruit == Blocks.COCOA.defaultBlockState()) {
         if (world.getBlockState(pos).getBlock() == Blocks.AIR || world.getBlockState(pos).getBlock() instanceof VegetationBlock) {
            this.setBlock(world, pos, (BlockState)((BlockState)trunkFruit.setValue(CocoaBlock.AGE, age)).setValue(CocoaBlock.FACING, direction));
         }
      } else if (world.getBlockState(pos).getBlock() == Blocks.AIR || world.getBlockState(pos).getBlock() instanceof VegetationBlock) {
         this.setBlock(world, pos, (BlockState)trunkFruit.setValue(CocoaBlock.FACING, direction));
      }
   }
}
