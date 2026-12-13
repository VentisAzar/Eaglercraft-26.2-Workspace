package com.seibel.distanthorizons.common.render.openGl.postProcessing.apply;

import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.common.render.openGl.GlDhMetaRenderer;
import com.seibel.distanthorizons.common.render.openGl.glObject.GLState;
import com.seibel.distanthorizons.common.render.openGl.glObject.shader.GlShaderProgram;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.GlScreenQuad;
import com.seibel.distanthorizons.common.render.openGl.util.GlAbstractShaderRenderer;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;

public class GlDhApplyShader extends GlAbstractShaderRenderer {
   public static GlDhApplyShader INSTANCE = new GlDhApplyShader();
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   public int uSourceColorTexture;
   public int uSourceDepthTexture;
   public int uIsReverseZDepth;

   private GlDhApplyShader() {
   }

   @Override
   public void onInit() {
      this.shader = new GlShaderProgram(
         "assets/distanthorizons/shaders/shared/gl/quad_apply.vert", "assets/distanthorizons/shaders/apply/gl/apply.frag", "vPosition"
      );
      this.uSourceColorTexture = this.shader.getUniformLocation("uSourceColorTexture");
      this.uSourceDepthTexture = this.shader.getUniformLocation("uSourceDepthTexture");
      this.uIsReverseZDepth = this.shader.getUniformLocation("uIsReverseZDepth");
   }

   @Override
   protected void onRender(RenderParam renderParam) {
      if (MC_RENDER.mcRendersToFrameBuffer()) {
         this.renderToFrameBuffer(renderParam);
      } else {
         this.renderToMcTexture(renderParam);
      }
   }

   private void renderToFrameBuffer(RenderParam renderParam) {
      int targetFrameBuffer = MC_RENDER.getTargetFramebuffer();
      if (targetFrameBuffer != -1) {
         try (GLState state = new GLState()) {
            GLMC.disableDepthTest();
            GLMC.disableBlend();
            GLMC.glActiveTexture(33984);
            GLMC.glBindTexture(GlDhMetaRenderer.INSTANCE.getActiveColorTextureId());
            LWJGLServiceProvider.LWJGL.glUniform1i(this.uSourceColorTexture, 0);
            GLMC.glActiveTexture(33985);
            GLMC.glBindTexture(GlDhMetaRenderer.INSTANCE.getActiveDepthTextureId());
            LWJGLServiceProvider.LWJGL.glUniform1i(this.uSourceDepthTexture, 1);
            LWJGLServiceProvider.LWJGL
               .glUniform1i(this.uIsReverseZDepth, renderParam.renderDefinition.getDepthDirection() == EDhApiDepthDirection.REVERSE_Z ? 1 : 0);
            GLMC.glBindFramebuffer(36160, targetFrameBuffer);
            GlScreenQuad.INSTANCE.render();
         }

         GLMC.glBindFramebuffer(36160, targetFrameBuffer);
      }
   }

   private void renderToMcTexture(RenderParam renderParam) {
      int targetColorTextureId = MC_RENDER.getGlColorTextureId();
      if (targetColorTextureId != -1) {
         int dhFrameBufferId = GlDhMetaRenderer.INSTANCE.getActiveFramebufferId();
         if (dhFrameBufferId != -1) {
            int mcFrameBufferId = MC_RENDER.getTargetFramebuffer();
            if (mcFrameBufferId != -1) {
               try (GLState state = new GLState()) {
                  GLMC.disableDepthTest();
                  GLMC.disableBlend();
                  GLMC.glActiveTexture(33984);
                  GLMC.glBindTexture(GlDhMetaRenderer.INSTANCE.getActiveColorTextureId());
                  LWJGLServiceProvider.LWJGL.glUniform1i(this.uSourceColorTexture, 0);
                  GLMC.glActiveTexture(33985);
                  GLMC.glBindTexture(GlDhMetaRenderer.INSTANCE.getActiveDepthTextureId());
                  LWJGLServiceProvider.LWJGL.glUniform1i(this.uSourceDepthTexture, 1);
                  LWJGLServiceProvider.LWJGL
                     .glUniform1i(this.uIsReverseZDepth, renderParam.renderDefinition.getDepthDirection() == EDhApiDepthDirection.REVERSE_Z ? 1 : 0);
                  LWJGLServiceProvider.LWJGL.glFramebufferTexture(36009, 36064, targetColorTextureId, 0);
                  GLMC.glBindFramebuffer(36160, dhFrameBufferId);
                  GlScreenQuad.INSTANCE.render();
               }

               GLMC.glBindFramebuffer(36160, mcFrameBufferId);
            }
         }
      }
   }
}
