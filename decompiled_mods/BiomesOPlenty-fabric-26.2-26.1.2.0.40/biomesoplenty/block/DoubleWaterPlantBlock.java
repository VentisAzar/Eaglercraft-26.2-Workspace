package biomesoplenty.block;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class DoubleWaterPlantBlock extends DoublePlantBlock implements SimpleWaterloggedBlock, BonemealableBlock {
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   public DoubleWaterPlantBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(HALF, DoubleBlockHalf.LOWER)).setValue(WATERLOGGED, true)
      );
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      FluidState ifluidstate = context.getLevel().getFluidState(context.getClickedPos());
      BlockPos blockpos = context.getClickedPos();
      return blockpos.getY() < 255 && context.getLevel().getBlockState(blockpos.above()).canBeReplaced(context)
         ? (BlockState)this.defaultBlockState().setValue(WATERLOGGED, ifluidstate.is(FluidTags.WATER) && ifluidstate.getAmount() == 8)
         : null;
   }

   protected BlockState updateShape(
      BlockState stateIn,
      LevelReader worldIn,
      ScheduledTickAccess tickAccess,
      BlockPos currentPos,
      Direction facing,
      BlockPos facingPos,
      BlockState facingState,
      RandomSource randomSource
   ) {
      if ((Boolean)stateIn.getValue(WATERLOGGED)) {
         tickAccess.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
      }

      return facing == Direction.DOWN && !this.canSurvive(stateIn, worldIn, currentPos)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(stateIn, worldIn, tickAccess, currentPos, facing, facingPos, facingState, randomSource);
   }

   public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      worldIn.setBlock(pos.above(), (BlockState)((BlockState)this.defaultBlockState().setValue(HALF, DoubleBlockHalf.UPPER)).setValue(WATERLOGGED, false), 3);
   }

   public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
      if (state.getValue(HALF) != DoubleBlockHalf.UPPER) {
         BlockPos posBelow = pos.below();
         BlockState existingState = worldIn.getBlockState(pos);
         Block existingBlock = existingState.getBlock();
         return (existingBlock == this || existingState.liquid())
            && this.isExposed(worldIn, pos.above())
            && worldIn.getBlockState(posBelow).isFaceSturdy(worldIn, posBelow, Direction.UP);
      } else {
         BlockState blockstate = worldIn.getBlockState(pos.below());
         return state.getBlock() != this
            ? worldIn.isEmptyBlock(pos)
            : this.isExposed(worldIn, pos)
               && blockstate.getBlock() == this
               && blockstate.getValue(HALF) == DoubleBlockHalf.LOWER
               && (Boolean)blockstate.getValue(WATERLOGGED);
      }
   }

   public boolean isValidBonemealTarget(LevelReader levelReader, BlockPos blockPos, BlockState blockState) {
      return true;
   }

   public boolean isBonemealSuccess(Level level, RandomSource randomSource, BlockPos blockPos, BlockState blockState) {
      return true;
   }

   public void performBonemeal(ServerLevel serverLevel, RandomSource randomSource, BlockPos blockPos, BlockState blockState) {
      popResource(serverLevel, blockPos, new ItemStack(this));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{WATERLOGGED, HALF});
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   protected boolean isExposed(LevelReader world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      return state.getBlock() == this ? !(Boolean)state.getValue(WATERLOGGED) : world.isEmptyBlock(pos);
   }
}
