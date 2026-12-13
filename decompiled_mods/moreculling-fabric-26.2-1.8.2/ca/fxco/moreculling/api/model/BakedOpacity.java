package ca.fxco.moreculling.api.model;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface BakedOpacity {
   default void moreculling$resetTranslucencyCache(BlockState state) {
   }

   @Nullable
   default VoxelShape moreculling$getCullingShape(BlockState state) {
      return null;
   }

   @Internal
   default void moreculling$setCullingShape(@Nullable VoxelShape cullingShape) {
   }

   default void moreculling$setHasAutoModelShape(boolean hasAutoModelShape) {
   }

   default boolean moreculling$getHasAutoModelShape() {
      return false;
   }

   @Internal
   default boolean moreculling$canSetCullingShape() {
      return false;
   }
}
