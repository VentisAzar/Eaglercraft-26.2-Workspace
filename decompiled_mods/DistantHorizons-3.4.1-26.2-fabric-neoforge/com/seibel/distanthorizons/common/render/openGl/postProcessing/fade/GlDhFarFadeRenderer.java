package com.seibel.distanthorizons.common.render.openGl.postProcessing.fade;

import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiFarFadeRenderer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.common.render.openGl.GlDhMetaRenderer;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;
import java.nio.ByteBuffer;

public class GlDhFarFadeRenderer implements IDhApiFarFadeRenderer {
   public static GlDhFarFadeRenderer INSTANCE = new GlDhFarFadeRenderer();
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   private boolean init = false;
   private int width = -1;
   private int height = -1;
   private int fadeFramebuffer = -1;
   private int fadeTexture = -1;

   private GlDhFarFadeRenderer() {
   }

   public void init() {
      if (!this.init) {
         this.init = true;
         GlDhFarFadeShader.INSTANCE.init();
         GlDhFarFadeApplyShader.INSTANCE.init();
      }
   }

   private void createFramebuffer(int width, int height) {
      if (this.fadeFramebuffer != -1) {
         LWJGLServiceProvider.LWJGL.glDeleteFramebuffers(this.fadeFramebuffer);
         this.fadeFramebuffer = -1;
      }

      this.fadeFramebuffer = LWJGLServiceProvider.LWJGL.glGenFramebuffers();
      GLMC.glBindFramebuffer(36160, this.fadeFramebuffer);
      if (this.fadeTexture != -1) {
         GLMC.glDeleteTextures(this.fadeTexture);
         this.fadeTexture = -1;
      }

      this.fadeTexture = LWJGLServiceProvider.LWJGL.glGenTextures();
      GLMC.glBindTexture(this.fadeTexture);
      LWJGLServiceProvider.LWJGL.glTexImage2D(3553, 0, 32859, width, height, 0, 6408, 32819, (ByteBuffer)null);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 10241, 9729);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 10240, 9729);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 33084, 0);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 33085, 0);
      LWJGLServiceProvider.LWJGL.glFramebufferTexture2D(36160, 36064, 3553, this.fadeTexture, 0);
   }

   @Override
   public void render(DhApiRenderParam apiRenderParams) {
      RenderParam renderParams = (RenderParam)apiRenderParams;

      try {
         this.init();
         int width = MC_RENDER.getTargetFramebufferViewportWidth();
         int height = MC_RENDER.getTargetFramebufferViewportHeight();
         if (this.width != width || this.height != height) {
            this.width = width;
            this.height = height;
            this.createFramebuffer(width, height);
         }

         GlDhFarFadeShader.INSTANCE.frameBuffer = this.fadeFramebuffer;
         GlDhFarFadeShader.INSTANCE.setProjectionMatrix(renderParams);
         GlDhFarFadeShader.INSTANCE.render(renderParams);
         GlDhFarFadeApplyShader.INSTANCE.fadeTexture = this.fadeTexture;
         GlDhFarFadeApplyShader.INSTANCE.readFramebuffer = GlDhFarFadeShader.INSTANCE.frameBuffer;
         GlDhFarFadeApplyShader.INSTANCE.drawFramebuffer = GlDhMetaRenderer.INSTANCE.getActiveFramebufferId();
         GlDhFarFadeApplyShader.INSTANCE.render(renderParams);
      } catch (Exception e) {
         LOGGER.error("Unexpected error during fade render, error: [" + e.getMessage() + "].", e);
      }
   }
}
