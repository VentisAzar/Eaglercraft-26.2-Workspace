package com.seibel.distanthorizons.common.render.openGl.postProcessing.ssao;

import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.api.objects.math.DhApiMat4f;
import com.seibel.distanthorizons.common.render.openGl.GlDhMetaRenderer;
import com.seibel.distanthorizons.common.render.openGl.glObject.shader.GlShaderProgram;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.GlScreenQuad;
import com.seibel.distanthorizons.common.render.openGl.util.GlAbstractShaderRenderer;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.util.math.DhMat4f;

public class GlDhSSAOShader extends GlAbstractShaderRenderer {
   public static GlDhSSAOShader INSTANCE = new GlDhSSAOShader();
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   public int frameBuffer;
   private DhMat4f projection;
   private DhMat4f invertedProjection;
   public int uProj;
   public int uInvProj;
   public int uSampleCount;
   public int uRadius;
   public int uStrength;
   public int uMinLight;
   public int uBias;
   public int uDhDepthTexture;
   public int uFadeDistanceInBlocks;
   public int uIsReverseZDepth;
   public int uDepthIsZeroToPositiveOne;

   @Override
   public void onInit() {
      this.shader = new GlShaderProgram(
         "assets/distanthorizons/shaders/shared/gl/quad_apply.vert", "assets/distanthorizons/shaders/ssao/gl/ao.frag", "vPosition"
      );
      this.uProj = this.shader.getUniformLocation("uProj");
      this.uInvProj = this.shader.getUniformLocation("uInvProj");
      this.uSampleCount = this.shader.getUniformLocation("uSampleCount");
      this.uRadius = this.shader.getUniformLocation("uRadius");
      this.uStrength = this.shader.getUniformLocation("uStrength");
      this.uMinLight = this.shader.getUniformLocation("uMinLight");
      this.uBias = this.shader.getUniformLocation("uBias");
      this.uDhDepthTexture = this.shader.getUniformLocation("uDhDepthTexture");
      this.uFadeDistanceInBlocks = this.shader.getUniformLocation("uFadeDistanceInBlocks");
      this.uIsReverseZDepth = this.shader.getUniformLocation("uIsReverseZDepth");
      this.uDepthIsZeroToPositiveOne = this.shader.getUniformLocation("uDepthIsZeroToPositiveOne");
   }

   public void setProjectionMatrix(DhApiMat4f projectionMatrix) {
      this.projection = new DhMat4f(projectionMatrix);
      this.invertedProjection = new DhMat4f(projectionMatrix);
      this.invertedProjection.invert();
   }

   @Override
   protected void onApplyUniforms(RenderParam renderParams) {
      this.shader.setUniform(this.uProj, this.projection);
      this.shader.setUniform(this.uInvProj, this.invertedProjection);
      this.shader.setUniform(this.uSampleCount, 6);
      this.shader.setUniform(this.uRadius, 4.0F);
      this.shader.setUniform(this.uStrength, 0.2F);
      this.shader.setUniform(this.uMinLight, 0.25F);
      this.shader.setUniform(this.uBias, 0.02F);
      this.shader.setUniform(this.uFadeDistanceInBlocks, 1600.0F);
      this.shader.setUniform(this.uIsReverseZDepth, renderParams.renderDefinition.getDepthDirection() == EDhApiDepthDirection.REVERSE_Z ? 1 : 0);
      this.shader.setUniform(this.uDepthIsZeroToPositiveOne, renderParams.renderDefinition.getDepthRange() == EDhApiDepthRange.ZERO_TO_POS_ONE ? 1 : 0);
   }

   @Override
   protected void onRender(RenderParam renderParams) {
      GLMC.glBindFramebuffer(36160, this.frameBuffer);
      GLMC.disableScissorTest();
      GLMC.disableDepthTest();
      GLMC.disableBlend();
      GLMC.glActiveTexture(33984);
      GLMC.glBindTexture(GlDhMetaRenderer.INSTANCE.getActiveDepthTextureId());
      GlScreenQuad.INSTANCE.render();
   }
}
