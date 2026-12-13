package ca.fxco.moreculling.api.blockstate;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public interface MoreStateCulling {
   default boolean moreculling$hasTextureTranslucency(@Nullable Direction direction) {
      return true;
   }

   default void moreculling$setHasTextureTranslucency(boolean value) {
   }

   default boolean moreculling$hasQuadsOnSide(@Nullable Direction direction) {
      return true;
   }

   default void moreculling$setHasQuadsOnSide(byte value) {
   }

   boolean moreculling$usesCustomShouldDrawFace();

   Optional<Boolean> moreculling$customShouldDrawFace(BlockGetter var1, BlockState var2, BlockPos var3, BlockPos var4, Direction var5);

   boolean moreculling$shouldAttemptToCull(Direction var1, BlockGetter var2, BlockPos var3);

   boolean moreculling$shouldAttemptToCullAgainst(Direction var1, BlockGetter var2, BlockPos var3);

   boolean moreculling$cantCullAgainst(Direction var1);

   default boolean moreculling$canCull() {
      return false;
   }
}
