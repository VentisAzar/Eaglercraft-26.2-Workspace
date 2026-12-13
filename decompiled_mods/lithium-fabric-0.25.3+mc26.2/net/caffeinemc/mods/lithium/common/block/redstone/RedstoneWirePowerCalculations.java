package net.caffeinemc.mods.lithium.common.block.redstone;

import net.caffeinemc.mods.lithium.common.util.DirectionConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.redstone.RedstoneWireEvaluator;

public class RedstoneWirePowerCalculations {
   private static final int MIN = 0;
   private static final int MAX = 15;
   private static final int MAX_WIRE = 14;

   public static int getNeighborBlockSignal(Block wireBlock, RedstoneWireEvaluator evaluator, Level level, BlockPos pos) {
      return getNeighborSignal(wireBlock, evaluator, level, pos, false, true);
   }

   public static int getNeighborWireSignal(Block wireBlock, RedstoneWireEvaluator evaluator, Level level, BlockPos pos) {
      return getNeighborSignal(wireBlock, evaluator, level, pos, true, false);
   }

   public static int getNeighborSignal(Block wireBlock, RedstoneWireEvaluator evaluator, Level level, BlockPos pos, boolean ignoreNonWires, boolean ignoreWires) {
      int signal = 0;
      LevelChunk chunk = level.getChunkAt(pos);
      if (!ignoreNonWires) {
         for (Direction dir : DirectionConstants.VERTICAL) {
            BlockPos side = pos.relative(dir);
            BlockState neighbor = chunk.getBlockState(side);
            if (!neighbor.isAir() && !neighbor.is(wireBlock)) {
               signal = Math.max(signal, getSignalFromVertical(level, side, neighbor, dir, wireBlock));
               if (signal >= 15) {
                  return 15;
               }
            }
         }
      }

      boolean checkWiresAbove = false;
      if (!ignoreWires) {
         BlockPos above = pos.above();
         checkWiresAbove = !chunk.getBlockState(above).isRedstoneConductor(level, above);
      }

      for (Direction dir : DirectionConstants.HORIZONTAL) {
         signal = Math.max(signal, getSignalFromSide(level, pos.relative(dir), dir, checkWiresAbove, ignoreNonWires, ignoreWires, wireBlock, evaluator));
         if (signal >= 15) {
            return 15;
         }
      }

      return signal;
   }

   private static int getSignalFromVertical(Level level, BlockPos pos, BlockState state, Direction toDir, Block wireBlock) {
      int signal = state.getSignal(level, pos, toDir);
      if (signal >= 15) {
         return 15;
      } else {
         return state.isRedstoneConductor(level, pos) ? Math.max(signal, getDirectSignalTo(level, pos, toDir.getOpposite(), wireBlock)) : signal;
      }
   }

   private static int getSignalFromSide(
      Level level,
      BlockPos pos,
      Direction toDir,
      boolean checkWiresAbove,
      boolean ignoreNonWires,
      boolean ignoreWires,
      Block wireBlock,
      RedstoneWireEvaluator evaluator
   ) {
      LevelChunk chunk = level.getChunkAt(pos);
      BlockState state = chunk.getBlockState(pos);
      if (state.is(wireBlock)) {
         return !ignoreWires ? evaluator.getWireSignal(pos, state) - 1 : 0;
      }

      int signal = 0;
      if (!ignoreNonWires) {
         signal = state.getSignal(level, pos, toDir);
         if (signal >= 15) {
            return 15;
         }
      }

      if (state.isRedstoneConductor(level, pos)) {
         if (!ignoreNonWires) {
            signal = Math.max(signal, getDirectSignalTo(level, pos, toDir.getOpposite(), wireBlock));
            if (signal >= 15) {
               return 15;
            }
         }

         if (!ignoreWires && checkWiresAbove && signal < 14) {
            BlockPos above = pos.above();
            BlockState aboveState = chunk.getBlockState(above);
            if (aboveState.is(wireBlock)) {
               signal = Math.max(signal, evaluator.getWireSignal(above, aboveState) - 1);
            }
         }
      } else if (!ignoreWires && signal < 14) {
         BlockPos below = pos.below();
         BlockState belowState = chunk.getBlockState(below);
         if (belowState.is(wireBlock)) {
            signal = Math.max(signal, evaluator.getWireSignal(below, belowState) - 1);
         }
      }

      return signal;
   }

   private static int getDirectSignalTo(Level level, BlockPos pos, Direction ignore, Block wireBlock) {
      int signal = 0;

      for (Direction dir : DirectionConstants.ALL) {
         if (dir != ignore) {
            BlockPos side = pos.relative(dir);
            BlockState neighbor = level.getBlockState(side);
            if (!neighbor.isAir() && !neighbor.is(wireBlock)) {
               signal = Math.max(signal, neighbor.getDirectSignal(level, side, dir));
               if (signal >= 15) {
                  return 15;
               }
            }
         }
      }

      return signal;
   }
}
