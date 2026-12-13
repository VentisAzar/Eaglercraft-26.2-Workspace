package biomesoplenty.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.FluidState;

public class DoubleWatersidePlantBlock extends DoublePlantBlockBOP {
   public DoubleWatersidePlantBlock(Properties properties) {
      super(properties);
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      if (state.getBlock() != this) {
         return super.canSurvive(state, level, pos);
      }

      if (state.getValue(HALF) != DoubleBlockHalf.UPPER) {
         BlockState soil = level.getBlockState(pos.below());
         if (!this.mayPlaceOn(soil, level, pos.below())) {
            return false;
         }

         BlockPos blockpos = pos.below();

         for (Direction dir : Plane.HORIZONTAL) {
            BlockState BlockState = level.getBlockState(blockpos.relative(dir));
            FluidState ifluidstate = level.getFluidState(blockpos.relative(dir));
            if (ifluidstate.is(FluidTags.WATER) || BlockState.getBlock() == Blocks.FROSTED_ICE) {
               return true;
            }
         }

         return false;
      } else {
         BlockState below = level.getBlockState(pos.below());
         return below.getBlock() == this && below.getValue(HALF) == DoubleBlockHalf.LOWER;
      }
   }
}
