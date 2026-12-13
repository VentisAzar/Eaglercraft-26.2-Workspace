package com.seibel.distanthorizons.common.render.openGl.postProcessing.antialiasing;

import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.common.render.openGl.GlDhMetaRenderer;
import com.seibel.distanthorizons.common.render.openGl.glObject.shader.GlShaderProgram;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.GlScreenQuad;
import com.seibel.distanthorizons.common.render.openGl.util.GlAbstractShaderRenderer;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.util.math.DhMat4f;
import com.seibel.distanthorizons.core.util.math.DhVec3d;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;

public class GlDhTaaShader extends GlAbstractShaderRenderer {
   public static final GlDhTaaShader INSTANCE = new GlDhTaaShader();
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   public int frameBuffer;
   public int outputColorTextureId;
   private int historyColorTextureId;
   private final DhMat4f previousDhProjMvmMatrix = new DhMat4f();
   private final DhVec3d previousCameraPos = new DhVec3d(0.0, 0.0, 0.0);
   public int uDhProjectionInverse;
   public int uDhModelViewInverse;
   public int uDhPrevProjMvm;
   public int uCameraOffsetX;
   public int uCameraOffsetY;
   public int uCameraOffsetZ;
   public int uViewWidth;
   public int uViewHeight;
   public int uDepthIsZeroToPositiveOne;
   public int uCurrentColorSampler;
   public int uCurrentDepthSampler;
   public int uHistoryColorSampler;

   @Override
   public void onInit() {
      this.shader = new GlShaderProgram(
         "assets/distanthorizons/shaders/shared/gl/quad_apply.vert", "assets/distanthorizons/shaders/antialias/gl/taa.frag", "vPosition"
      );
      this.uDhProjectionInverse = this.shader.getUniformLocation("uDhProjectionInverse");
      this.uDhModelViewInverse = this.shader.getUniformLocation("uDhModelViewInverse");
      this.uDhPrevProjMvm = this.shader.getUniformLocation("uDhPrevProjMvm");
      this.uCameraOffsetX = this.shader.getUniformLocation("uCameraOffsetX");
      this.uCameraOffsetY = this.shader.getUniformLocation("uCameraOffsetY");
      this.uCameraOffsetZ = this.shader.getUniformLocation("uCameraOffsetZ");
      this.uViewWidth = this.shader.getUniformLocation("uViewWidth");
      this.uViewHeight = this.shader.getUniformLocation("uViewHeight");
      this.uDepthIsZeroToPositiveOne = this.shader.getUniformLocation("uDepthIsZeroToPositiveOne");
      this.uCurrentColorSampler = this.shader.getUniformLocation("uCurrentColorSampler");
      this.uCurrentDepthSampler = this.shader.getUniformLocation("uCurrentDepthSampler");
      this.uHistoryColorSampler = this.shader.getUniformLocation("uHistoryColorSampler");
   }

   @Override
   protected void onApplyUniforms(RenderParam renderParams) {
      DhMat4f dhProjectionInverse = new DhMat4f(renderParams.dhProjectionMatrix);
      dhProjectionInverse.invert();
      DhMat4f dhModelViewInverse = new DhMat4f(renderParams.dhModelViewMatrix);
      dhModelViewInverse.invert();
      double cameraOffsetX = renderParams.exactCameraPosition.x - this.previousCameraPos.x;
      double cameraOffsetY = renderParams.exactCameraPosition.y - this.previousCameraPos.y;
      double cameraOffsetZ = renderParams.exactCameraPosition.z - this.previousCameraPos.z;
      this.shader.setUniform(this.uDhProjectionInverse, dhProjectionInverse);
      this.shader.setUniform(this.uDhModelViewInverse, dhModelViewInverse);
      this.shader.setUniform(this.uDhPrevProjMvm, this.previousDhProjMvmMatrix);
      this.shader.setUniform(this.uCameraOffsetX, (float)cameraOffsetX);
      this.shader.setUniform(this.uCameraOffsetY, (float)cameraOffsetY);
      this.shader.setUniform(this.uCameraOffsetZ, (float)cameraOffsetZ);
      int width = MC_RENDER.getTargetFramebufferViewportWidth();
      int height = MC_RENDER.getTargetFramebufferViewportHeight();
      this.shader.setUniform(this.uViewWidth, (float)width);
      this.shader.setUniform(this.uViewHeight, (float)height);
      this.shader.setUniform(this.uDepthIsZeroToPositiveOne, renderParams.renderDefinition.getDepthRange() == EDhApiDepthRange.ZERO_TO_POS_ONE ? 1 : 0);
   }

   public void savePostRenderUniformObjects(RenderParam renderParams) {
      this.previousDhProjMvmMatrix.set(renderParams.dhProjectionMatrix);
      this.previousDhProjMvmMatrix.multiply(renderParams.dhModelViewMatrix);
      this.previousCameraPos.set(renderParams.exactCameraPosition);
   }

   public void renderPrep(int frameBuffer, int historyColorTextureId, int outputColorTextureId) {
      this.frameBuffer = frameBuffer;
      this.historyColorTextureId = historyColorTextureId;
      this.outputColorTextureId = outputColorTextureId;
   }

   @Override
   protected void onRender(RenderParam renderParams) {
      GLMC.glBindFramebuffer(36160, this.frameBuffer);
      GLMC.disableScissorTest();
      GLMC.disableDepthTest();
      GLMC.disableBlend();
      GLMC.glActiveTexture(33984);
      GLMC.glBindTexture(GlDhMetaRenderer.INSTANCE.getActiveColorTextureId());
      LWJGLServiceProvider.LWJGL.glUniform1i(this.uCurrentColorSampler, 0);
      GLMC.glActiveTexture(33985);
      GLMC.glBindTexture(GlDhMetaRenderer.INSTANCE.getActiveDepthTextureId());
      LWJGLServiceProvider.LWJGL.glUniform1i(this.uCurrentDepthSampler, 1);
      GLMC.glActiveTexture(33986);
      GLMC.glBindTexture(this.historyColorTextureId);
      LWJGLServiceProvider.LWJGL.glUniform1i(this.uHistoryColorSampler, 2);
      int previousSampler = LWJGLServiceProvider.LWJGL.glGetInteger(35097);
      LWJGLServiceProvider.LWJGL.glBindSampler(2, 0);
      GlScreenQuad.INSTANCE.render();
      LWJGLServiceProvider.LWJGL.glBindSampler(2, previousSampler);
   }
}
