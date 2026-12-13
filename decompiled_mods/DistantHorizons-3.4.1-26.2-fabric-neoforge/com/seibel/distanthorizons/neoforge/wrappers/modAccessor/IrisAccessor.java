package com.seibel.distanthorizons.neoforge.wrappers.modAccessor;

import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IIrisAccessor;
import net.irisshaders.iris.api.v0.IrisApi;

public class IrisAccessor implements IIrisAccessor {
   @Override
   public String getModName() {
      return "iris";
   }

   @Override
   public boolean isShaderPackInUse() {
      return IrisApi.getInstance().isShaderPackInUse();
   }

   @Override
   public boolean isRenderingShadowPass() {
      return IrisApi.getInstance().isRenderingShadowPass();
   }

   @Override
   public boolean isReverseZDuringShaders() {
      return IrisApi.getInstance().isReverseZDuringShaders();
   }

   @Override
   public int getFramebufferDepthTextureId(Object framebuffer) {
      return -1;
   }

   @Override
   public boolean supportsMultiBackend() {
      return false;
   }
}
