package bl4ckscor3.mod.snowundertrees.manager;

import bl4ckscor3.mod.snowundertrees.SnowUnderTrees;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import snownee.snow.Hooks;
import snownee.snow.SnowCommonConfig;

public interface SnowRealMagicManager extends SnowManager {
   @Override
   default boolean placeSnow(WorldGenLevel level, BlockPos pos) {
      return SnowUnderTrees.canSnow(level, pos) ? Hooks.convert(level, pos, level.getBlockState(pos), 1, 2, SnowCommonConfig.placeSnowOnBlockNaturally) : false;
   }

   @Override
   default boolean canBeReplaced(BlockState state) {
      return state.canBeReplaced() || Hooks.canContainState(state);
   }

   @Override
   default boolean isSnow(WorldGenLevel level, BlockPos pos) {
      Block block = level.getBlockState(pos).getBlock();
      return block == Blocks.SNOW || this.isSnowVariant(block);
   }

   @Override
   default BlockState getStateAfterMelting(BlockState stateNow, WorldGenLevel level, BlockPos pos) {
      if (SnowCommonConfig.snowNeverMelt) {
         return stateNow;
      }

      Block block = stateNow.getBlock();
      return this.isSnowVariant(block) ? this.getRaw(block, stateNow, level, pos) : Blocks.AIR.defaultBlockState();
   }

   boolean isSnowVariant(Block var1);

   BlockState getRaw(Block var1, BlockState var2, WorldGenLevel var3, BlockPos var4);
}
