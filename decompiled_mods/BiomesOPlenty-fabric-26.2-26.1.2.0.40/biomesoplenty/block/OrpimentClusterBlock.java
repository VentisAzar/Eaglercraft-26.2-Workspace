package biomesoplenty.block;

import biomesoplenty.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class OrpimentClusterBlock extends DoublePlantBlockBOP {
   protected static final VoxelShape SHAPE = box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
   protected static final VoxelShape SHAPE_TOP = box(6.0, 0.0, 6.0, 10.0, 8.0, 10.0);

   public OrpimentClusterBlock(Properties properties) {
      super(properties);
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext selectionContext) {
      return state.getValue(HALF) == DoubleBlockHalf.UPPER ? SHAPE_TOP : SHAPE;
   }

   public boolean canSurvive(BlockState state, LevelReader worldReader, BlockPos pos) {
      if (state.getBlock() != this) {
         return super.canSurvive(state, worldReader, pos);
      } else if (state.getValue(HALF) != DoubleBlockHalf.UPPER) {
         BlockState soil = worldReader.getBlockState(pos.below());
         return soil.is(ModTags.Blocks.ORPIMENT_DECORATION_PLACEABLE) && soil.isFaceSturdy(worldReader, pos.below(), Direction.UP);
      } else {
         BlockState below = worldReader.getBlockState(pos.below());
         return below.getBlock() == this && below.getValue(HALF) == DoubleBlockHalf.LOWER;
      }
   }

   protected boolean isPathfindable(BlockState state, PathComputationType computationType) {
      return false;
   }
}
