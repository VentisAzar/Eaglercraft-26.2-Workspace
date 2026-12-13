package ca.fxco.moreculling.api.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public interface MoreBlockCulling {
   default boolean moreculling$usesCustomShouldDrawFace(BlockState state) {
      return false;
   }

   default Optional<Boolean> moreculling$customShouldDrawFace(
      BlockGetter view, BlockState thisState, BlockState sideState, BlockPos thisPos, BlockPos sidePos, Direction side
   ) {
      return Optional.empty();
   }

   default boolean moreculling$shouldAttemptToCull(BlockState state, @Nullable Direction side, BlockGetter level, BlockPos pos) {
      return false;
   }

   default boolean moreculling$shouldAttemptToCullAgainst(BlockState state, @Nullable Direction side, BlockGetter level, BlockPos pos) {
      return false;
   }

   default boolean moreculling$cantCullAgainst(BlockState state, @Nullable Direction side) {
      return false;
   }

   default boolean moreculling$canCull() {
      return false;
   }

   default void moreculling$setCanCull(boolean canCull) {
   }
}
