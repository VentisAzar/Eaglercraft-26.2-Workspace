package biomesoplenty.block;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public class SeaOatsBlock extends DoublePlantBlockBOP {
   public SeaOatsBlock(Properties properties) {
      super(properties);
   }

   public boolean canSurvive(BlockState state, LevelReader worldReader, BlockPos pos) {
      if (state.getBlock() != this) {
         return super.canSurvive(state, worldReader, pos);
      } else if (state.getValue(HALF) != DoubleBlockHalf.UPPER) {
         BlockState soil = worldReader.getBlockState(pos.below());
         return soil.is(BlockTags.SAND);
      } else {
         BlockState below = worldReader.getBlockState(pos.below());
         return below.getBlock() == this && below.getValue(HALF) == DoubleBlockHalf.LOWER;
      }
   }
}
