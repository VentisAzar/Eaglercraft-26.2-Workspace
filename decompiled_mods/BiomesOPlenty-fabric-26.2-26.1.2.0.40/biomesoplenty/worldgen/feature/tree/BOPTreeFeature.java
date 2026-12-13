package biomesoplenty.worldgen.feature.tree;

import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.worldgen.feature.configurations.BOPTreeConfiguration;
import com.mojang.serialization.Codec;
import java.util.Collection;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageSetter;

public abstract class BOPTreeFeature<FC extends BOPTreeConfiguration> extends TreeFeature {
   protected BOPTreeFeature(Codec<FC> codec) {
      super(codec);
   }

   public boolean placeLeaves(WorldGenLevel level, BlockPos pos, FoliageSetter leaves, FC config) {
      if (this.canReplace(level, pos)) {
         leaves.set(pos, config.foliageProvider.getState(level, level.getRandom(), pos));
         return true;
      } else {
         return false;
      }
   }

   public boolean placeAltLeaves(WorldGenLevel level, BlockPos pos, FoliageSetter leaves, FC config) {
      if (this.canReplace(level, pos)) {
         leaves.set(pos, config.altFoliageProvider.getState(level, level.getRandom(), pos));
         return true;
      } else {
         return false;
      }
   }

   public boolean placeLog(WorldGenLevel world, BlockPos pos, BiConsumer<BlockPos, BlockState> logs, FC config) {
      return this.placeLog(world, pos, null, logs, config);
   }

   public boolean placeLog(WorldGenLevel level, BlockPos pos, Axis axis, BiConsumer<BlockPos, BlockState> logs, FC config) {
      Property logAxisProperty = this.getLogAxisProperty(level, pos, config);
      BlockState log = config.trunkProvider.getState(level, level.getRandom(), pos);
      BlockState directedLog = axis != null && logAxisProperty != null ? (BlockState)log.setValue(logAxisProperty, axis) : log;
      if (this.canReplace(level, pos)) {
         logs.accept(pos, directedLog);
         return true;
      } else {
         return false;
      }
   }

   public boolean setVine(WorldGenLevel world, RandomSource rand, BlockPos pos, Direction side, int length, FC config) {
      BlockState vine = config.vineProvider.getState(world, rand, pos);
      BlockState directedVine = vine.getBlock() instanceof VineBlock
         ? (BlockState)((BlockState)((BlockState)((BlockState)vine.setValue(VineBlock.NORTH, side == Direction.NORTH))
                  .setValue(VineBlock.EAST, side == Direction.EAST))
               .setValue(VineBlock.SOUTH, side == Direction.SOUTH))
            .setValue(VineBlock.WEST, side == Direction.WEST)
         : vine;
      boolean setOne = false;

      while (world.getBlockState(pos).isAir() && length > 0 && rand.nextInt(12) > 0) {
         this.setBlock(world, pos, directedVine);
         setOne = true;
         length--;
         pos = pos.below();
      }

      return setOne;
   }

   public boolean setHanging(WorldGenLevel level, BlockPos pos, FC config) {
      BlockState hanging = config.hangingProvider.getState(level, level.getRandom(), pos);
      if (this.canReplace(level, pos)) {
         this.setBlock(level, pos, hanging);
      }

      return false;
   }

   public boolean setTrunkFruit(WorldGenLevel level, BlockPos pos, FC config) {
      BlockState trunkFruit = config.trunkFruitProvider.getState(level, level.getRandom(), pos);
      if (trunkFruit == null) {
         return false;
      }

      if (this.canReplace(level, pos)) {
         this.setBlock(level, pos, trunkFruit);
      }

      return false;
   }

   protected boolean canReplace(LevelAccessor level, BlockPos pos) {
      return TreeFeature.isAirOrLeaves(level, pos)
         || level.isStateAtPosition(
            pos,
            state -> {
               Block block = state.getBlock();
               return state.is(BlockTags.REPLACEABLE_BY_TREES)
                  || state.is(BlockItemTags.SAPLINGS.block())
                  || block == Blocks.VINE
                  || block == BOPBlocks.WILLOW_VINE
                  || block == BOPBlocks.DEAD_BRANCH
                  || block == Blocks.MOSS_CARPET
                  || block == BOPBlocks.SPANISH_MOSS
                  || block instanceof VegetationBlock;
            }
         );
   }

   protected Property getLogAxisProperty(WorldGenLevel level, BlockPos pos, FC config) {
      BlockState log = config.trunkProvider.getState(level, level.getRandom(), pos);

      for (Property property : log.getProperties()) {
         Collection allowedValues = property.getPossibleValues();
         if (allowedValues.contains(Axis.X) && allowedValues.contains(Axis.Y) && allowedValues.contains(Axis.Z)) {
            return property;
         }
      }

      return null;
   }

   public static boolean isFree(LevelSimulatedReader level, BlockPos pos) {
      return validTreePos(level, pos) || level.isStateAtPosition(pos, state -> state.is(BlockTags.LOGS));
   }
}
