package net.fabricmc.fabric.mixin.client.rendering.renderstate;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderState.class)
abstract class LevelRenderStateMixin {
   @Shadow
   public CameraRenderState cameraRenderState;

   @Inject(method = "reset", at = @At("TAIL"))
   private void clearExtraRenderData(CallbackInfo ci) {
      ((FabricRenderState)this).clearExtraData();
      this.cameraRenderState.clearExtraData();
   }
}
