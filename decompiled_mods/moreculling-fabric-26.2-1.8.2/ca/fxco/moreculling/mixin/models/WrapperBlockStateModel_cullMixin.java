package ca.fxco.moreculling.mixin.models;

import ca.fxco.moreculling.api.model.BakedOpacity;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Restriction(require = @Condition("fabric-model-loading-api-v1"))
@Mixin(WrapperBlockStateModel.class)
public class WrapperBlockStateModel_cullMixin implements BakedOpacity {
   @Shadow
   protected BlockStateModel wrapped;

   @Override
   public void moreculling$resetTranslucencyCache(BlockState state) {
      ((BakedOpacity)this.wrapped).moreculling$resetTranslucencyCache(state);
   }

   @Nullable
   @Override
   public VoxelShape moreculling$getCullingShape(BlockState state) {
      return ((BakedOpacity)this.wrapped).moreculling$getCullingShape(state);
   }

   @Override
   public void moreculling$setCullingShape(VoxelShape cullingShape) {
      ((BakedOpacity)this.wrapped).moreculling$setCullingShape(cullingShape);
   }

   @Override
   public boolean moreculling$getHasAutoModelShape() {
      return ((BakedOpacity)this.wrapped).moreculling$getHasAutoModelShape();
   }

   @Override
   public void moreculling$setHasAutoModelShape(boolean hasAutoModelShape) {
      ((BakedOpacity)this.wrapped).moreculling$setHasAutoModelShape(hasAutoModelShape);
   }

   @Override
   public boolean moreculling$canSetCullingShape() {
      return ((BakedOpacity)this.wrapped).moreculling$canSetCullingShape();
   }
}
