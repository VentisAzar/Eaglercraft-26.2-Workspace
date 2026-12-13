package com.seibel.distanthorizons.common.render.openGl.postProcessing.ssao;

import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiSsaoRenderer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.common.render.openGl.glObject.GLState;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;
import java.nio.ByteBuffer;

public class GlDhSSAORenderer implements IDhApiSsaoRenderer {
   public static GlDhSSAORenderer INSTANCE = new GlDhSSAORenderer();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   private boolean init = false;
   private int width = -1;
   private int height = -1;
   private int ssaoFramebuffer = -1;
   private int ssaoTexture = -1;

   private GlDhSSAORenderer() {
   }

   public void init() {
      if (!this.init) {
         this.init = true;
         GlDhSSAOShader.INSTANCE.init();
         GlDhSSAOApplyShader.INSTANCE.init();
      }
   }

   private void createFramebuffer(int width, int height) {
      if (this.ssaoFramebuffer != -1) {
         LWJGLServiceProvider.LWJGL.glDeleteFramebuffers(this.ssaoFramebuffer);
         this.ssaoFramebuffer = -1;
      }

      if (this.ssaoTexture != -1) {
         GLMC.glDeleteTextures(this.ssaoTexture);
         this.ssaoTexture = -1;
      }

      this.ssaoFramebuffer = LWJGLServiceProvider.LWJGL.glGenFramebuffers();
      GLMC.glBindFramebuffer(36160, this.ssaoFramebuffer);
      this.ssaoTexture = GLMC.glGenTextures();
      GLMC.glBindTexture(this.ssaoTexture);
      LWJGLServiceProvider.LWJGL.glTexImage2D(3553, 0, 33325, width, height, 0, 6403, 5131, (ByteBuffer)null);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 10241, 9729);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 10240, 9729);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 33084, 0);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 33085, 0);
      LWJGLServiceProvider.LWJGL.glFramebufferTexture2D(36160, 36064, 3553, this.ssaoTexture, 0);
   }

   @Override
   public void render(DhApiRenderParam apiRenderParams) {
      RenderParam renderParams = (RenderParam)apiRenderParams;

      try (GLState state = new GLState()) {
         this.init();
         int width = MC_RENDER.getTargetFramebufferViewportWidth();
         int height = MC_RENDER.getTargetFramebufferViewportHeight();
         if (this.width != width || this.height != height) {
            this.width = width;
            this.height = height;
            this.createFramebuffer(width, height);
         }

         GlDhSSAOShader.INSTANCE.frameBuffer = this.ssaoFramebuffer;
         GlDhSSAOShader.INSTANCE.setProjectionMatrix(renderParams.dhProjectionMatrix);
         GlDhSSAOShader.INSTANCE.render(renderParams);
         GlDhSSAOApplyShader.INSTANCE.ssaoTexture = this.ssaoTexture;
         GlDhSSAOApplyShader.INSTANCE.render(renderParams);
      }
   }

   public void free() {
      GlDhSSAOShader.INSTANCE.free();
      GlDhSSAOApplyShader.INSTANCE.free();
   }
}
