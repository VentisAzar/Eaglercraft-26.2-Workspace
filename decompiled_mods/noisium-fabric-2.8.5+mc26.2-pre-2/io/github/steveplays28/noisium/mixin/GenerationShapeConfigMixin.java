package io.github.steveplays28.noisium.mixin;

import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.NoiseSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoiseSettings.class)
public abstract class GenerationShapeConfigMixin {
   @Unique
   private int noisium$cellWidth;
   @Unique
   private int noisium$cellHeight;

   @Inject(method = "<init>", at = @At("TAIL"))
   private void noisium$cacheCellDimensionsInject(int minimumY, int height, int horizontalSize, int verticalSize, CallbackInfo ci) {
      this.noisium$cellWidth = QuartPos.toBlock(horizontalSize);
      this.noisium$cellHeight = QuartPos.toBlock(verticalSize);
   }

   @Inject(method = "getCellWidth", at = @At("HEAD"), cancellable = true)
   private void noisium$getCellWidthFromCacheInject(CallbackInfoReturnable<Integer> cir) {
      cir.setReturnValue(this.noisium$cellWidth);
   }

   @Inject(method = "getCellHeight", at = @At("HEAD"), cancellable = true)
   private void noisium$getCellHeightFromCacheInject(CallbackInfoReturnable<Integer> cir) {
      cir.setReturnValue(this.noisium$cellHeight);
   }
}
