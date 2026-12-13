package com.seibel.distanthorizons.common.render.openGl.postProcessing.antialiasing;

import com.seibel.distanthorizons.common.render.openGl.GlDhMetaRenderer;
import com.seibel.distanthorizons.common.render.openGl.glObject.shader.GlShaderProgram;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.GlScreenQuad;
import com.seibel.distanthorizons.common.render.openGl.util.GlAbstractShaderRenderer;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;

public class GlDhTaaSharpenShader extends GlAbstractShaderRenderer {
   public static GlDhTaaSharpenShader INSTANCE = new GlDhTaaSharpenShader();
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   public int uViewWidth;
   public int uViewHeight;
   public int uCasAmount;
   public int uCurrentColorSampler;

   @Override
   public void onInit() {
      this.shader = new GlShaderProgram(
         "assets/distanthorizons/shaders/shared/gl/quad_apply.vert", "assets/distanthorizons/shaders/antialias/gl/sharpen.frag", "vPosition"
      );
      this.uViewWidth = this.shader.getUniformLocation("uViewWidth");
      this.uViewHeight = this.shader.getUniformLocation("uViewHeight");
      this.uCasAmount = this.shader.getUniformLocation("uCasAmount");
      this.uCurrentColorSampler = this.shader.getUniformLocation("uCurrentColorSampler");
   }

   @Override
   protected void onApplyUniforms(RenderParam renderParams) {
      int height = MC_RENDER.getTargetFramebufferViewportHeight();
      int width = MC_RENDER.getTargetFramebufferViewportWidth();
      this.shader.setUniform(this.uViewWidth, (float)width);
      this.shader.setUniform(this.uViewHeight, (float)height);
      this.shader.setUniform(this.uCasAmount, 0.3F);
      GLMC.glActiveTexture(33984);
      GLMC.glBindTexture(GlDhTaaShader.INSTANCE.outputColorTextureId);
      LWJGLServiceProvider.LWJGL.glUniform1i(this.uCurrentColorSampler, 0);
   }

   @Override
   protected void onRender(RenderParam renderParams) {
      GLMC.enableBlend();
      LWJGLServiceProvider.LWJGL.glBlendEquation(32774);
      GLMC.glBlendFuncSeparate(770, 771, 1, 771);
      GLMC.disableDepthTest();
      GLMC.glBindFramebuffer(36008, GlDhTaaShader.INSTANCE.frameBuffer);
      GLMC.glBindFramebuffer(36009, GlDhMetaRenderer.INSTANCE.getActiveFramebufferId());
      GlScreenQuad.INSTANCE.render();
      GLMC.glBindFramebuffer(36008, 0);
   }
}
