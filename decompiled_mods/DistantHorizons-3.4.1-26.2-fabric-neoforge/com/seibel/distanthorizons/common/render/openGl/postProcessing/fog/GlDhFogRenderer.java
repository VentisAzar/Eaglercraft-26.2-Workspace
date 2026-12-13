package com.seibel.distanthorizons.common.render.openGl.postProcessing.fog;

import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiFogRenderer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiFogRenderParam;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.common.render.openGl.glObject.GLState;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;
import java.nio.ByteBuffer;

public class GlDhFogRenderer implements IDhApiFogRenderer {
   public static GlDhFogRenderer INSTANCE = new GlDhFogRenderer();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   private boolean init = false;
   private int width = -1;
   private int height = -1;
   private int fogFramebuffer = -1;
   private int fogTexture = -1;

   private GlDhFogRenderer() {
   }

   public void init() {
      if (!this.init) {
         this.init = true;
         GlDhFogShader.INSTANCE.init();
         GlDhFogApplyShader.INSTANCE.init();
      }
   }

   private void createFramebuffer(int width, int height) {
      if (this.fogFramebuffer != -1) {
         LWJGLServiceProvider.LWJGL.glDeleteFramebuffers(this.fogFramebuffer);
         this.fogFramebuffer = -1;
      }

      if (this.fogTexture != -1) {
         GLMC.glDeleteTextures(this.fogTexture);
         this.fogTexture = -1;
      }

      this.fogFramebuffer = LWJGLServiceProvider.LWJGL.glGenFramebuffers();
      GLMC.glBindFramebuffer(36160, this.fogFramebuffer);
      this.fogTexture = GLMC.glGenTextures();
      GLMC.glBindTexture(this.fogTexture);
      LWJGLServiceProvider.LWJGL.glTexImage2D(3553, 0, 32859, width, height, 0, 6408, 32819, (ByteBuffer)null);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 10241, 9729);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 10240, 9729);
      LWJGLServiceProvider.LWJGL.glFramebufferTexture2D(36160, 36064, 3553, this.fogTexture, 0);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 33084, 0);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 33085, 0);
   }

   @Override
   public void render(DhApiRenderParam apiRenderParams, DhApiFogRenderParam fogRenderParams) {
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

         GlDhFogShader.INSTANCE.frameBuffer = this.fogFramebuffer;
         GlDhFogShader.INSTANCE.prepUniformObjects(renderParams.dhMvmProjMatrix, fogRenderParams);
         GlDhFogShader.INSTANCE.render(renderParams);
         GlDhFogApplyShader.INSTANCE.fogTexture = this.fogTexture;
         GlDhFogApplyShader.INSTANCE.render(renderParams);
      }
   }

   public void free() {
      GlDhFogShader.INSTANCE.free();
      GlDhFogApplyShader.INSTANCE.free();
   }
}
