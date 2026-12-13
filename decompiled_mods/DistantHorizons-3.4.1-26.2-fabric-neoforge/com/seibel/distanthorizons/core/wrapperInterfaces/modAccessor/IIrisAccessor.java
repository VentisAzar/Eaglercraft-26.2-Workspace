package com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor;

public interface IIrisAccessor extends IModAccessor {
   String FRAMEBUFFER_MIXIN_CLASS = "net.irisshaders.iris.gl.framebuffer.GlFramebuffer";
   String READABLE_NAME = "Iris";

   boolean isShaderPackInUse();

   boolean isRenderingShadowPass();

   boolean isReverseZDuringShaders();

   boolean supportsMultiBackend();

   int getFramebufferDepthTextureId(Object var1);
}
