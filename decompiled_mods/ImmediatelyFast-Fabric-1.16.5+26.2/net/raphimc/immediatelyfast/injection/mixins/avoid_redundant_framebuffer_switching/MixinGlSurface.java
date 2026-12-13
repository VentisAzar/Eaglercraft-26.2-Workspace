package net.raphimc.immediatelyfast.injection.mixins.avoid_redundant_framebuffer_switching;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlSurface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GlSurface.class)
public abstract class MixinGlSurface {
   @Inject(method = "present", at = @At("HEAD"))
   private static void unbindFramebufferBeforeSwappingBuffers(CallbackInfo ci) {
      GlStateManager._glBindFramebuffer(36160, 0);
   }
}
