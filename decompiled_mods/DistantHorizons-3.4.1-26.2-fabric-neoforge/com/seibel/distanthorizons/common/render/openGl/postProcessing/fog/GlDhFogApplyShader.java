package com.seibel.distanthorizons.common.render.openGl.postProcessing.fog;

import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.common.render.openGl.GlDhMetaRenderer;
import com.seibel.distanthorizons.common.render.openGl.glObject.shader.GlShaderProgram;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.GlScreenQuad;
import com.seibel.distanthorizons.common.render.openGl.util.GlAbstractShaderRenderer;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;

public class GlDhFogApplyShader extends GlAbstractShaderRenderer {
   public static GlDhFogApplyShader INSTANCE = new GlDhFogApplyShader();
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   public int fogTexture;
   public int colorTextureUniform;
   public int depthTextureUniform;
   public int uIsReverseZDepth;

   @Override
   public void onInit() {
      this.shader = new GlShaderProgram(
         "assets/distanthorizons/shaders/shared/gl/quad_apply.vert", "assets/distanthorizons/shaders/fog/gl/apply.frag", "vPosition"
      );
      this.colorTextureUniform = this.shader.getUniformLocation("uColorTexture");
      this.depthTextureUniform = this.shader.getUniformLocation("uDepthTexture");
      this.uIsReverseZDepth = this.shader.getUniformLocation("uIsReverseZDepth");
   }

   @Override
   protected void onApplyUniforms(RenderParam renderParams) {
      GLMC.glActiveTexture(33984);
      GLMC.glBindTexture(this.fogTexture);
      LWJGLServiceProvider.LWJGL.glUniform1i(this.colorTextureUniform, 0);
      GLMC.glActiveTexture(33985);
      GLMC.glBindTexture(GlDhMetaRenderer.INSTANCE.getActiveDepthTextureId());
      LWJGLServiceProvider.LWJGL.glUniform1i(this.depthTextureUniform, 1);
      LWJGLServiceProvider.LWJGL
         .glUniform1i(this.uIsReverseZDepth, renderParams.renderDefinition.getDepthDirection() == EDhApiDepthDirection.REVERSE_Z ? 1 : 0);
   }

   @Override
   protected void onRender(RenderParam renderParams) {
      GLMC.enableBlend();
      LWJGLServiceProvider.LWJGL.glBlendEquation(32774);
      GLMC.glBlendFuncSeparate(770, 771, 1, 771);
      GLMC.disableDepthTest();
      GLMC.glBindFramebuffer(36008, GlDhFogShader.INSTANCE.frameBuffer);
      GLMC.glBindFramebuffer(36009, GlDhMetaRenderer.INSTANCE.getActiveFramebufferId());
      GlScreenQuad.INSTANCE.render();
      GLMC.glBindFramebuffer(36008, 0);
   }
}
