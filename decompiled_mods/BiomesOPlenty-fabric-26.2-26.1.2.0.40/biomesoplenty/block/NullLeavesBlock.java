package biomesoplenty.block;

import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.init.ModParticles;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class NullLeavesBlock extends TintedParticleLeavesBlock {
   public NullLeavesBlock(Properties p_273704_) {
      super(0.01F, p_273704_);
   }

   public void tick(BlockState $$0, ServerLevel $$1, BlockPos $$2, RandomSource $$3) {
      $$1.setBlock($$2, updateDistance($$0, $$1, $$2), 3);
   }

   protected BlockState updateShape(
      BlockState state,
      LevelReader level,
      ScheduledTickAccess tickAccess,
      BlockPos pos,
      Direction facing,
      BlockPos facingPos,
      BlockState facingState,
      RandomSource random
   ) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         tickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      int $$6 = getDistanceAt(facingState) + 1;
      if ($$6 != 1 || (Integer)state.getValue(DISTANCE) != $$6) {
         tickAccess.scheduleTick(pos, this, 1);
      }

      return state;
   }

   private static BlockState updateDistance(BlockState $$0, LevelAccessor $$1, BlockPos $$2) {
      int $$3 = 7;
      MutableBlockPos $$4 = new MutableBlockPos();

      for (Direction $$5 : Direction.values()) {
         $$4.setWithOffset($$2, $$5);
         $$3 = Math.min($$3, getDistanceAt($$1.getBlockState($$4)) + 1);
         if ($$3 == 1) {
            break;
         }
      }

      return (BlockState)$$0.setValue(DISTANCE, $$3);
   }

   private static int getDistanceAt(BlockState $$0) {
      return getOptionalDistanceAt($$0).orElse(7);
   }

   public static OptionalInt getOptionalDistanceAt(BlockState $$0) {
      if ($$0.is(BOPBlocks.NULL_BLOCK)) {
         return OptionalInt.of(0);
      } else {
         return $$0.hasProperty(DISTANCE) ? OptionalInt.of((Integer)$$0.getValue(DISTANCE)) : OptionalInt.empty();
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext $$0) {
      FluidState $$1 = $$0.getLevel().getFluidState($$0.getClickedPos());
      BlockState $$2 = (BlockState)((BlockState)this.defaultBlockState().setValue(PERSISTENT, true)).setValue(WATERLOGGED, $$1.getType() == Fluids.WATER);
      return updateDistance($$2, $$0.getLevel(), $$0.getClickedPos());
   }

   public void animateTick(BlockState p_221253_, Level p_221254_, BlockPos p_221255_, RandomSource p_221256_) {
      if (p_221256_.nextInt(20) == 0) {
         Direction direction = Direction.DOWN;
         Axis direction$axis = direction.getAxis();
         BlockPos blockpos = p_221255_.relative(direction);
         BlockState blockstate = p_221254_.getBlockState(blockpos);
         if (!isFaceFull(blockstate.getCollisionShape(p_221254_, blockpos), direction)) {
            double d0 = p_221255_.getX() + 0.5;
            double d1 = p_221255_.getY() + 0.5;
            double d2 = p_221255_.getZ() + 0.5;
            double d3 = p_221256_.nextDouble() * 0.5 - p_221256_.nextDouble() * 0.5;
            double d4 = direction$axis == Axis.X ? direction.getStepX() * 0.55 : d3;
            double d5 = direction$axis == Axis.Y ? direction.getStepY() * 0.55 : d3;
            double d6 = direction$axis == Axis.Z ? direction.getStepZ() * 0.55 : d3;
            p_221254_.addParticle(ModParticles.NULL, d0 + d4, d1 + d5, d2 + d6, 0.0, -0.05, 0.0);
         }
      }
   }
}
