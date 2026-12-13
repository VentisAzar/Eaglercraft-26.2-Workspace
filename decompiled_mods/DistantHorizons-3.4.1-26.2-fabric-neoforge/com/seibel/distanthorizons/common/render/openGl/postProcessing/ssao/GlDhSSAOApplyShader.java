package com.seibel.distanthorizons.common.render.openGl.postProcessing.ssao;

import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.common.render.openGl.GlDhMetaRenderer;
import com.seibel.distanthorizons.common.render.openGl.glObject.shader.GlShaderProgram;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.GlScreenQuad;
import com.seibel.distanthorizons.common.render.openGl.util.GlAbstractShaderRenderer;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.util.RenderUtil;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;

public class GlDhSSAOApplyShader extends GlAbstractShaderRenderer {
   public static GlDhSSAOApplyShader INSTANCE = new GlDhSSAOApplyShader();
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   public int ssaoTexture;
   public int uSourceColorTexture;
   public int uSourceDepthTexture;
   public int uViewSize;
   public int uBlurRadius;
   public int uNearClipPlane;
   public int uFarClipPlane;
   public int uIsReverseZDepth;

   @Override
   public void onInit() {
      this.shader = new GlShaderProgram(
         "assets/distanthorizons/shaders/shared/gl/quad_apply.vert", "assets/distanthorizons/shaders/ssao/gl/apply.frag", "vPosition"
      );
      this.uSourceColorTexture = this.shader.getUniformLocation("uSourceColorTexture");
      this.uSourceDepthTexture = this.shader.getUniformLocation("uSourceDepthTexture");
      this.uViewSize = this.shader.getUniformLocation("uViewSize");
      this.uBlurRadius = this.shader.getUniformLocation("uBlurRadius");
      this.uNearClipPlane = this.shader.getUniformLocation("uNearClipPlane");
      this.uFarClipPlane = this.shader.getUniformLocation("uFarClipPlane");
      this.uIsReverseZDepth = this.shader.getUniformLocation("uIsReverseZDepth");
   }

   @Override
   protected void onApplyUniforms(RenderParam renderParams) {
      GLMC.glActiveTexture(33984);
      GLMC.glBindTexture(GlDhMetaRenderer.INSTANCE.getActiveDepthTextureId());
      LWJGLServiceProvider.LWJGL.glUniform1i(this.uSourceDepthTexture, 0);
      GLMC.glActiveTexture(33985);
      GLMC.glBindTexture(this.ssaoTexture);
      LWJGLServiceProvider.LWJGL.glUniform1i(this.uSourceColorTexture, 1);
      LWJGLServiceProvider.LWJGL.glUniform1i(this.uBlurRadius, 2);
      if (this.uViewSize >= 0) {
         LWJGLServiceProvider.LWJGL.glUniform2f(this.uViewSize, MC_RENDER.getTargetFramebufferViewportWidth(), MC_RENDER.getTargetFramebufferViewportHeight());
      }

      if (this.uNearClipPlane >= 0) {
         LWJGLServiceProvider.LWJGL.glUniform1f(this.uNearClipPlane, RenderUtil.getNearClipPlaneInBlocks());
      }

      if (this.uFarClipPlane >= 0) {
         float farClipPlane = RenderUtil.getFarClipPlaneDistanceInBlocks();
         LWJGLServiceProvider.LWJGL.glUniform1f(this.uFarClipPlane, farClipPlane);
      }

      LWJGLServiceProvider.LWJGL
         .glUniform1i(this.uIsReverseZDepth, renderParams.renderDefinition.getDepthDirection() == EDhApiDepthDirection.REVERSE_Z ? 1 : 0);
   }

   @Override
   protected void onRender(RenderParam renderParams) {
      GLMC.enableBlend();
      LWJGLServiceProvider.LWJGL.glBlendEquation(32774);
      GLMC.glBlendFuncSeparate(0, 770, 0, 1);
      GLMC.disableDepthTest();
      GLMC.glBindFramebuffer(36008, GlDhSSAOShader.INSTANCE.frameBuffer);
      GLMC.glBindFramebuffer(36009, GlDhMetaRenderer.INSTANCE.getActiveFramebufferId());
      GlScreenQuad.INSTANCE.render();
   }
}
