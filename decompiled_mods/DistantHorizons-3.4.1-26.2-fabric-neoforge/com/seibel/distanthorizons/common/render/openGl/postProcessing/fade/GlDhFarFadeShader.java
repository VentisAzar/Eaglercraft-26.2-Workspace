package com.seibel.distanthorizons.common.render.openGl.postProcessing.fade;

import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.api.objects.math.DhApiMat4f;
import com.seibel.distanthorizons.common.render.openGl.GlDhMetaRenderer;
import com.seibel.distanthorizons.common.render.openGl.glObject.shader.GlShaderProgram;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.GlScreenQuad;
import com.seibel.distanthorizons.common.render.openGl.util.GlAbstractShaderRenderer;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.util.RenderUtil;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;

public class GlDhFarFadeShader extends GlAbstractShaderRenderer {
   public static GlDhFarFadeShader INSTANCE = new GlDhFarFadeShader();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   public int frameBuffer = -1;
   private DhApiMat4f inverseDhMvmProjMatrix;
   public int uDhInvMvmProj = -1;
   public int uDhDepthTexture = -1;
   public int uMcColorTexture = -1;
   public int uDhColorTexture = -1;
   public int uStartFadeBlockDistance = -1;
   public int uEndFadeBlockDistance = -1;
   public int uDepthIsZeroToPositiveOne = -1;

   @Override
   public void onInit() {
      this.shader = new GlShaderProgram(
         "assets/distanthorizons/shaders/shared/gl/quad_apply.vert", "assets/distanthorizons/shaders/fade/gl/dh_fade.frag", "vPosition"
      );
      this.uDhInvMvmProj = this.shader.tryGetUniformLocation("uDhInvMvmProj");
      this.uDhDepthTexture = this.shader.tryGetUniformLocation("uDhDepthTexture");
      this.uMcColorTexture = this.shader.tryGetUniformLocation("uMcColorTexture");
      this.uDhColorTexture = this.shader.tryGetUniformLocation("uDhColorTexture");
      this.uStartFadeBlockDistance = this.shader.tryGetUniformLocation("uStartFadeBlockDistance");
      this.uEndFadeBlockDistance = this.shader.tryGetUniformLocation("uEndFadeBlockDistance");
      this.uDepthIsZeroToPositiveOne = this.shader.tryGetUniformLocation("uDepthIsZeroToPositiveOne");
   }

   @Override
   protected void onApplyUniforms(RenderParam renderParams) {
      this.shader.setUniform(this.uDhInvMvmProj, this.inverseDhMvmProjMatrix);
      float dhFarClipDistance = RenderUtil.getFarClipPlaneDistanceInBlocks();
      float fadeStartDistance = dhFarClipDistance * 0.5F;
      float fadeEndDistance = dhFarClipDistance * 0.9F;
      this.shader.setUniform(this.uStartFadeBlockDistance, fadeStartDistance);
      this.shader.setUniform(this.uEndFadeBlockDistance, fadeEndDistance);
      this.shader.setUniform(this.uDepthIsZeroToPositiveOne, renderParams.renderDefinition.getDepthRange() == EDhApiDepthRange.ZERO_TO_POS_ONE ? 1 : 0);
   }

   public void setProjectionMatrix(RenderParam renderParams) {
      this.inverseDhMvmProjMatrix = renderParams.dhInverseMvmProjectionMatrix;
   }

   @Override
   protected void onRender(RenderParam renderParams) {
      int depthTextureId = GlDhMetaRenderer.INSTANCE.getActiveDepthTextureId();
      int colorTextureId = GlDhMetaRenderer.INSTANCE.getActiveColorTextureId();
      if (depthTextureId != -1 && colorTextureId != -1) {
         GLMC.glBindFramebuffer(36160, this.frameBuffer);
         GLMC.disableScissorTest();
         GLMC.disableDepthTest();
         GLMC.disableBlend();
         int prevActiveTexture = LWJGLServiceProvider.LWJGL.glGetInteger(34016);
         GLMC.glActiveTexture(33984);
         int prevTexture0 = LWJGLServiceProvider.LWJGL.glGetInteger(32873);
         GLMC.glActiveTexture(33985);
         int prevTexture1 = LWJGLServiceProvider.LWJGL.glGetInteger(32873);
         GLMC.glActiveTexture(33986);
         int prevTexture2 = LWJGLServiceProvider.LWJGL.glGetInteger(32873);
         GLMC.glActiveTexture(33984);
         GLMC.glBindTexture(depthTextureId);
         LWJGLServiceProvider.LWJGL.glUniform1i(this.uDhDepthTexture, 0);
         GLMC.glActiveTexture(33985);
         GLMC.glBindTexture(MC_RENDER.getGlColorTextureId());
         LWJGLServiceProvider.LWJGL.glUniform1i(this.uMcColorTexture, 1);
         GLMC.glActiveTexture(33986);
         GLMC.glBindTexture(colorTextureId);
         LWJGLServiceProvider.LWJGL.glUniform1i(this.uDhColorTexture, 2);
         GlScreenQuad.INSTANCE.render();
         GLMC.glActiveTexture(33984);
         GLMC.glBindTexture(prevTexture0);
         GLMC.glActiveTexture(33985);
         GLMC.glBindTexture(prevTexture1);
         GLMC.glActiveTexture(33986);
         GLMC.glBindTexture(prevTexture2);
         GLMC.glActiveTexture(prevActiveTexture);
      }
   }
}
