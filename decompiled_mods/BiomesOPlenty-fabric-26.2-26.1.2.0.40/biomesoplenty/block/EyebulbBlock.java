package biomesoplenty.block;

import biomesoplenty.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class EyebulbBlock extends DoublePlantBlockBOP {
   protected static final VoxelShape SHAPE = box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

   public EyebulbBlock(Properties properties) {
      super(properties);
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext selectionContext) {
      return SHAPE;
   }

   public boolean canSurvive(BlockState state, LevelReader worldReader, BlockPos pos) {
      if (state.getBlock() != this) {
         return super.canSurvive(state, worldReader, pos);
      } else if (state.getValue(HALF) != DoubleBlockHalf.UPPER) {
         BlockState soil = worldReader.getBlockState(pos.below());
         return soil.is(ModTags.Blocks.FLESH_DECORATION_PLACEABLE) && soil.isFaceSturdy(worldReader, pos.below(), Direction.UP);
      } else {
         BlockState below = worldReader.getBlockState(pos.below());
         return below.getBlock() == this && below.getValue(HALF) == DoubleBlockHalf.LOWER;
      }
   }
}
