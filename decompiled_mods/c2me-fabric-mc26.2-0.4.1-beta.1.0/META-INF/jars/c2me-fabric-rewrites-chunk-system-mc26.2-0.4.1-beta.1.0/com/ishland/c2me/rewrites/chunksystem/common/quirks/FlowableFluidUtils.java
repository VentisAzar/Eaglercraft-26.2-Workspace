package com.ishland.c2me.rewrites.chunksystem.common.quirks;

import com.ishland.c2me.base.mixin.access.IFlowableFluid;
import it.unimi.dsi.fastutil.shorts.Short2BooleanMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class FlowableFluidUtils {
   public static boolean needsPostProcessing(LevelReader world, BlockPos pos, BlockState blockState, FluidState fluidState) {
      if (!fluidState.isSource()) {
         return true;
      } else {
         return fluidState.isEmpty() ? false : canFormBubbleColumn(world, pos, blockState, fluidState) || canFlowNormally(world, pos, blockState, fluidState);
      }
   }

   private static boolean canFormBubbleColumn(LevelReader world, BlockPos pos, BlockState blockState, FluidState fluidState) {
      BlockPos belowPos = pos.below();
      BlockState belowBlockState = world.getBlockState(belowPos);
      return belowBlockState.is(BlockTags.ENABLES_BUBBLE_COLUMN_DRAG_DOWN) || belowBlockState.is(BlockTags.ENABLES_BUBBLE_COLUMN_PUSH_UP);
   }

   private static boolean canFlowNormally(LevelReader world, BlockPos pos, BlockState blockState, FluidState fluidState) {
      BlockPos belowPos = pos.below();
      BlockState belowBlockState = world.getBlockState(belowPos);
      FluidState belowFluidState = belowBlockState.getFluidState();
      if (((IFlowableFluid)fluidState.getType()).invokeCanFlowThrough(world, pos, blockState, Direction.DOWN, belowPos, belowBlockState, belowFluidState)) {
         FluidState fluidState3 = getUpdatedState((FlowingFluid)fluidState.getType(), world, belowPos, belowBlockState);
         if (fluidState3 == null) {
            return true;
         }

         Fluid fluid = fluidState3.getType();
         if (belowFluidState.canBeReplacedWith(world, belowPos, fluid, Direction.DOWN)
            && IFlowableFluid.invokeCanFillWithFluid(world, belowPos, belowBlockState, fluid)) {
            return true;
         }
      }

      return (fluidState.isSource() || !((IFlowableFluid)fluidState.getType()).invokeCanFlowDownTo(world, pos, blockState, belowPos, belowBlockState))
         && canSpreadToSidesNormally(world, pos, blockState, fluidState);
   }

   private static boolean canSpreadToSidesNormally(LevelReader world, BlockPos pos, BlockState blockState, FluidState fluidState) {
      int nextFluidLevel = fluidState.getAmount() - ((IFlowableFluid)fluidState.getType()).invokeGetLevelDecreasePerBlock(world);
      if ((Boolean)fluidState.getValue(FlowingFluid.FALLING)) {
         nextFluidLevel = 7;
      }

      if (nextFluidLevel > 0) {
         for (Direction direction : Plane.HORIZONTAL) {
            BlockPos offsetPos = pos.relative(direction);
            BlockState offsetBlockState = world.getBlockState(offsetPos);
            FluidState offsetFluidState = offsetBlockState.getFluidState();
            if (((IFlowableFluid)fluidState.getType()).invokeCanFlowThrough(world, pos, blockState, direction, offsetPos, offsetBlockState, offsetFluidState)) {
               FluidState fluidState2 = getUpdatedState((FlowingFluid)fluidState.getType(), world, offsetPos, offsetBlockState);
               if (fluidState2 == null) {
                  return true;
               }

               if (IFlowableFluid.invokeCanFillWithFluid(world, offsetPos, offsetBlockState, fluidState2.getType())) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static FluidState getUpdatedState(FlowingFluid receiver, LevelReader world, BlockPos pos, BlockState state) {
      int i = 0;
      int j = 0;
      MutableBlockPos mutable = new MutableBlockPos();

      for (Direction direction : Plane.HORIZONTAL) {
         BlockPos blockPos = mutable.setWithOffset(pos, direction);
         BlockState blockState = world.getBlockState(blockPos);
         FluidState fluidState = blockState.getFluidState();
         if (fluidState.getType().isSame(receiver) && IFlowableFluid.invokeReceivesFlow(direction, world, pos, state, blockPos, blockState)) {
            if (fluidState.isSource()) {
               j++;
            }

            i = Math.max(i, fluidState.getAmount());
         }
      }

      if (j >= 2) {
         return null;
      }

      BlockPos blockPos2 = mutable.setWithOffset(pos, Direction.UP);
      BlockState blockState3 = world.getBlockState(blockPos2);
      FluidState fluidState3 = blockState3.getFluidState();
      if (!fluidState3.isEmpty()
         && fluidState3.getType().isSame(receiver)
         && IFlowableFluid.invokeReceivesFlow(Direction.UP, world, pos, state, blockPos2, blockState3)) {
         return receiver.getFlowing(8, true);
      }

      int k = i - ((IFlowableFluid)receiver).invokeGetLevelDecreasePerBlock(world);
      return k <= 0 ? Fluids.EMPTY.defaultFluidState() : receiver.getFlowing(k, false);
   }

   private static class SpreadCache {
      private final FlowingFluid flowableFluid;
      private final BlockGetter world;
      private final BlockPos startPos;
      private final Short2ObjectMap<BlockState> stateCache = new Short2ObjectOpenHashMap();
      private final Short2BooleanMap flowDownCache = new Short2BooleanOpenHashMap();

      SpreadCache(FlowingFluid flowableFluid, BlockGetter world, BlockPos startPos) {
         this.flowableFluid = flowableFluid;
         this.world = world;
         this.startPos = startPos;
      }

      public BlockState getBlockState(BlockPos pos) {
         return this.getBlockState(pos, this.pack(pos));
      }

      private BlockState getBlockState(BlockPos pos, short packed) {
         return (BlockState)this.stateCache.computeIfAbsent(packed, packedPos -> this.world.getBlockState(pos));
      }

      public boolean canFlowDownTo(BlockPos pos) {
         return this.flowDownCache.computeIfAbsent(this.pack(pos), packed -> {
            BlockState blockState = this.getBlockState(pos, packed);
            BlockPos blockPos2 = pos.below();
            BlockState blockState2 = this.world.getBlockState(blockPos2);
            return ((IFlowableFluid)this.flowableFluid).invokeCanFlowDownTo(this.world, pos, blockState, blockPos2, blockState2);
         });
      }

      private short pack(BlockPos pos) {
         int i = pos.getX() - this.startPos.getX();
         int j = pos.getZ() - this.startPos.getZ();
         return (short)((i + 128 & 0xFF) << 8 | j + 128 & 0xFF);
      }
   }
}
