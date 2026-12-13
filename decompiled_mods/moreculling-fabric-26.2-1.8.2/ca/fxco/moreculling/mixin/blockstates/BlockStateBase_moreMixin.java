package ca.fxco.moreculling.mixin.blockstates;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.api.block.MoreBlockCulling;
import ca.fxco.moreculling.api.blockstate.MoreStateCulling;
import ca.fxco.moreculling.api.model.BakedOpacity;
import ca.fxco.moreculling.utils.BitUtils;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockStateBase.class)
public abstract class BlockStateBase_moreMixin implements MoreStateCulling {
   @Unique
   private byte moreculling$emptyFaces = -1;
   @Unique
   private boolean moreculling$hasTextureTranslucency = true;
   @Shadow
   @Final
   private boolean canOcclude;

   @Shadow
   public abstract Block getBlock();

   @Shadow
   protected abstract BlockState asState();

   @Override
   public boolean moreculling$hasQuadsOnSide(@Nullable Direction direction) {
      if (this.moreculling$emptyFaces == -1) {
         this.moreculling$emptyFaces = 0;
         if (!this.canOcclude && MoreCulling.bakedModelManager != null) {
            ((BakedOpacity)MoreCulling.bakedModelManager.getBlockStateModelSet().get(this.asState())).moreculling$resetTranslucencyCache(this.asState());
         }
      }

      return direction == null ? this.moreculling$emptyFaces != 63 : !BitUtils.get(this.moreculling$emptyFaces, direction.ordinal());
   }

   @Override
   public void moreculling$setHasQuadsOnSide(byte value) {
      this.moreculling$emptyFaces = value;
   }

   @Override
   public boolean moreculling$hasTextureTranslucency(@Nullable Direction direction) {
      return this.moreculling$hasTextureTranslucency;
   }

   @Override
   public void moreculling$setHasTextureTranslucency(boolean value) {
      this.moreculling$hasTextureTranslucency = value;
   }

   @Override
   public final boolean moreculling$usesCustomShouldDrawFace() {
      return ((MoreBlockCulling)this.getBlock()).moreculling$usesCustomShouldDrawFace(this.asState());
   }

   @Override
   public final Optional<Boolean> moreculling$customShouldDrawFace(BlockGetter view, BlockState sideState, BlockPos thisPos, BlockPos sidePos, Direction side) {
      return ((MoreBlockCulling)this.getBlock()).moreculling$customShouldDrawFace(view, this.asState(), sideState, thisPos, sidePos, side);
   }

   @Override
   public boolean moreculling$shouldAttemptToCull(Direction side, BlockGetter level, BlockPos pos) {
      return ((MoreBlockCulling)this.getBlock()).moreculling$shouldAttemptToCull(this.asState(), side, level, pos);
   }

   @Override
   public boolean moreculling$shouldAttemptToCullAgainst(Direction side, BlockGetter level, BlockPos pos) {
      return ((MoreBlockCulling)this.getBlock()).moreculling$shouldAttemptToCullAgainst(this.asState(), side, level, pos);
   }

   @Override
   public final boolean moreculling$cantCullAgainst(Direction side) {
      return ((MoreBlockCulling)this.getBlock()).moreculling$cantCullAgainst(this.asState(), side);
   }

   @Override
   public final boolean moreculling$canCull() {
      return ((MoreBlockCulling)this.getBlock()).moreculling$canCull();
   }
}
