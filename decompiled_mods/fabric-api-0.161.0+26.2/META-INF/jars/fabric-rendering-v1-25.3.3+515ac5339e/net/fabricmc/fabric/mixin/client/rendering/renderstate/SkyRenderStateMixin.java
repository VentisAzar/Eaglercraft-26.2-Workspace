package net.fabricmc.fabric.mixin.client.rendering.renderstate;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderState.class)
abstract class SkyRenderStateMixin {
   @Inject(method = "reset", at = @At("TAIL"))
   private void clearExtraRenderData(CallbackInfo ci) {
      ((FabricRenderState)this).clearExtraData();
   }
}
