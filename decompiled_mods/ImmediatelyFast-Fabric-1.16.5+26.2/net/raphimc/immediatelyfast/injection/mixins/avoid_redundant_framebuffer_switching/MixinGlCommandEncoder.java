package net.raphimc.immediatelyfast.injection.mixins.avoid_redundant_framebuffer_switching;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.opengl.GlStateManager;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.mojang.blaze3d.opengl.GlCommandEncoder")
public abstract class MixinGlCommandEncoder {
   @WrapWithCondition(method = "submitRenderPass", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/opengl/GlStateManager;_glBindFramebuffer(II)V"))
   private boolean dontUnbindFramebuffer(int target, int framebuffer) {
      return !ImmediatelyFast.runtimeConfig.avoid_redundant_framebuffer_switching;
   }

   @Inject(method = "presentTexture", at = @At("HEAD"))
   private void unbindFramebufferBeforePresenting(CallbackInfo ci) {
      GlStateManager._glBindFramebuffer(36160, 0);
   }
}
