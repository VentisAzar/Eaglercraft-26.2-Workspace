package com.seibel.distanthorizons.common.render.openGl.postProcessing.antialiasing;

import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiAntiAliasRenderer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.common.render.openGl.glObject.GLState;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;
import java.nio.ByteBuffer;

public class GlDhTaaRenderer implements IDhApiAntiAliasRenderer {
   public static GlDhTaaRenderer INSTANCE = new GlDhTaaRenderer();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   private boolean init = false;
   private int width = -1;
   private int height = -1;
   private int framebufferA = -1;
   private int framebufferB = -1;
   private int colorTextureA = -1;
   private int colorTextureB = -1;
   private boolean textureAIsHistory = true;

   private GlDhTaaRenderer() {
   }

   public void init() {
      if (!this.init) {
         this.init = true;
         GlDhTaaShader.INSTANCE.init();
         GlDhTaaSharpenShader.INSTANCE.init();
      }
   }

   private void createFramebuffer(int width, int height) {
      if (this.framebufferA != -1) {
         LWJGLServiceProvider.LWJGL.glDeleteFramebuffers(this.framebufferA);
         LWJGLServiceProvider.LWJGL.glDeleteFramebuffers(this.framebufferB);
         this.framebufferA = -1;
         this.framebufferB = -1;
      }

      if (this.colorTextureA != -1) {
         GLMC.glDeleteTextures(this.colorTextureA);
         GLMC.glDeleteTextures(this.colorTextureB);
         this.colorTextureA = -1;
         this.colorTextureB = -1;
      }

      this.framebufferA = LWJGLServiceProvider.LWJGL.glGenFramebuffers();
      GLMC.glBindFramebuffer(36160, this.framebufferA);
      this.colorTextureA = genTexture(width, height);
      this.framebufferB = LWJGLServiceProvider.LWJGL.glGenFramebuffers();
      GLMC.glBindFramebuffer(36160, this.framebufferB);
      this.colorTextureB = genTexture(width, height);
   }

   private static int genTexture(int width, int height) {
      int id = GLMC.glGenTextures();
      GLMC.glBindTexture(id);
      LWJGLServiceProvider.LWJGL.glTexImage2D(3553, 0, 32859, width, height, 0, 6408, 32819, (ByteBuffer)null);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 10241, 9729);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 10240, 9729);
      LWJGLServiceProvider.LWJGL.glFramebufferTexture2D(36160, 36064, 3553, id, 0);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 33084, 0);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 33085, 0);
      return id;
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

         int historyTextureId;
         int outputTextureId;
         int framebufferId;
         if (this.textureAIsHistory) {
            historyTextureId = this.colorTextureA;
            outputTextureId = this.colorTextureB;
            framebufferId = this.framebufferB;
         } else {
            historyTextureId = this.colorTextureB;
            outputTextureId = this.colorTextureA;
            framebufferId = this.framebufferA;
         }

         GlDhTaaShader.INSTANCE.renderPrep(framebufferId, historyTextureId, outputTextureId);
         GlDhTaaShader.INSTANCE.render(renderParams);
         GlDhTaaSharpenShader.INSTANCE.render(renderParams);
         GlDhTaaShader.INSTANCE.savePostRenderUniformObjects(renderParams);
         this.textureAIsHistory = !this.textureAIsHistory;
      }
   }

   public void free() {
      GlDhTaaShader.INSTANCE.free();
      GlDhTaaSharpenShader.INSTANCE.free();
   }
}
