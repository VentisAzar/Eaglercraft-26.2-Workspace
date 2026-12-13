package com.seibel.distanthorizons.neoforge.mixins.client;

import net.irisshaders.iris.gl.IrisRenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.irisshaders.iris.gl.framebuffer.GlFramebuffer", remap = false)
public abstract class MixinIrisFrameBuffer {
   @Redirect(method = "addDepthAttachment", at = @At(value = "INVOKE", target = "Lnet/irisshaders/iris/gl/IrisRenderSystem;framebufferTexture2D(IIIIII)V"))
   private void releaseStaleDepthPoints(int framebuffer, int framebufferTarget, int attachment, int textureTarget, int texture, int levels) {
      IrisRenderSystem.framebufferTexture2D(framebuffer, framebufferTarget, 36096, textureTarget, 0, 0);
      IrisRenderSystem.framebufferTexture2D(framebuffer, framebufferTarget, 36128, textureTarget, 0, 0);
      IrisRenderSystem.framebufferTexture2D(framebuffer, framebufferTarget, attachment, textureTarget, texture, levels);
   }
}
