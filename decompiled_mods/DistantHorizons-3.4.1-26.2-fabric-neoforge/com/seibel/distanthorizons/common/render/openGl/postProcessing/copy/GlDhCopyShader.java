package com.seibel.distanthorizons.common.render.openGl.postProcessing.copy;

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

public class GlDhCopyShader extends GlAbstractShaderRenderer {
   public static GlDhCopyShader INSTANCE = new GlDhCopyShader();
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   public int uCopyTexture;

   private GlDhCopyShader() {
   }

   @Override
   public void onInit() {
      this.shader = new GlShaderProgram(
         "assets/distanthorizons/shaders/shared/gl/quad_apply.vert", "assets/distanthorizons/shaders/copy/gl/apply.frag", "vPosition"
      );
      this.uCopyTexture = this.shader.getUniformLocation("uCopyTexture");
   }

   @Override
   protected void onRender(RenderParam renderParams) {
      if (MC_RENDER.mcRendersToFrameBuffer()) {
         this.renderToFrameBuffer();
      } else {
         this.renderToMcTexture();
      }
   }

   private void renderToFrameBuffer() {
      int targetFrameBuffer = MC_RENDER.getTargetFramebuffer();
      if (targetFrameBuffer != -1) {
         try (GLState state = new GLState()) {
            GLMC.disableDepthTest();
            GLMC.disableBlend();
            GLMC.glActiveTexture(33984);
            GLMC.glBindTexture(GlDhMetaRenderer.INSTANCE.getActiveColorTextureId());
            LWJGLServiceProvider.LWJGL.glUniform1i(this.uCopyTexture, 0);
            GLMC.glBindFramebuffer(36160, targetFrameBuffer);
            GlScreenQuad.INSTANCE.render();
         }

         GLMC.glBindFramebuffer(36160, targetFrameBuffer);
      }
   }

   private void renderToMcTexture() {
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
                  LWJGLServiceProvider.LWJGL.glUniform1i(this.uCopyTexture, 0);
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
