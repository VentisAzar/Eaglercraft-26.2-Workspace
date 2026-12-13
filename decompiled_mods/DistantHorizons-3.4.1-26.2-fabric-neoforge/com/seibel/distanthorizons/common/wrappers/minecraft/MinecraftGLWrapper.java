package com.seibel.distanthorizons.common.wrappers.minecraft;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IIrisAccessor;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;

public class MinecraftGLWrapper {
   public static final MinecraftGLWrapper INSTANCE = new MinecraftGLWrapper();
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IIrisAccessor IRIS_ACCESSOR = ModAccessorInjector.INSTANCE.get(IIrisAccessor.class);

   private static boolean runDirectGlCall() {
      return IRIS_ACCESSOR == null ? true : !IRIS_ACCESSOR.isShaderPackInUse();
   }

   public void enableScissorTest() {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glEnable(3089);
      }

      GlStateManager._enableScissorTest();
   }

   public void disableScissorTest() {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glDisable(3089);
      }

      GlStateManager._disableScissorTest();
   }

   public void enableDepthTest() {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glEnable(2929);
      }

      GlStateManager._enableDepthTest();
   }

   public void disableDepthTest() {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glDisable(2929);
      }

      GlStateManager._disableDepthTest();
   }

   public void glDepthFunc(int func) {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glDepthFunc(func);
      }

      GlStateManager._depthFunc(func);
   }

   public int getActiveDepthFunc() {
      return LWJGLServiceProvider.LWJGL.glGetInteger(2932);
   }

   public void enableDepthMask() {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glDepthMask(true);
      }

      GlStateManager._depthMask(true);
   }

   public void disableDepthMask() {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glDepthMask(false);
      }

      GlStateManager._depthMask(false);
   }

   public void enableBlend() {
      for (int i = 0; i < 8; i++) {
         GlStateManager._enableBlend(i);
      }

      if (runDirectGlCall()) {
         for (int i = 0; i < 8; i++) {
            LWJGLServiceProvider.LWJGL.glEnablei(3042, i);
         }
      }
   }

   public void disableBlend() {
      for (int i = 0; i < 8; i++) {
         GlStateManager._disableBlend(i);
      }

      if (runDirectGlCall()) {
         for (int i = 0; i < 8; i++) {
            LWJGLServiceProvider.LWJGL.glDisablei(3042, i);
         }
      }
   }

   public void glBlendFunc(int sfactor, int dfactor) {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glBlendFunc(sfactor, dfactor);
      }
   }

   public void glBlendFuncSeparate(int sfactorRGB, int dfactorRGB, int sfactorAlpha, int dfactorAlpha) {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glBlendFuncSeparate(sfactorRGB, dfactorRGB, sfactorAlpha, dfactorAlpha);
      }

      GlStateManager._blendFuncSeparate(sfactorRGB, dfactorRGB, sfactorAlpha, dfactorAlpha);
   }

   public void glBindFramebuffer(int target, int framebuffer) {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glBindFramebuffer(target, framebuffer);
      }

      GlStateManager._glBindFramebuffer(target, framebuffer);
   }

   public int glGenBuffers() {
      return LWJGLServiceProvider.LWJGL.glGenBuffers();
   }

   public void glDeleteBuffers(int buffer) {
      LWJGLServiceProvider.LWJGL.glDeleteBuffers(buffer);
   }

   public void enableFaceCulling() {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glEnable(2884);
      }

      GlStateManager._enableCull();
   }

   public void disableFaceCulling() {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glDisable(2884);
      }

      GlStateManager._disableCull();
   }

   public int glGenTextures() {
      return GlStateManager._genTexture();
   }

   public void glDeleteTextures(int texture) {
      GlStateManager._deleteTexture(texture);
   }

   public void glActiveTexture(int textureId) {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glActiveTexture(textureId);
      }

      GlStateManager._activeTexture(textureId);
   }

   public int getActiveTexture() {
      return LWJGLServiceProvider.LWJGL.glGetInteger(32873);
   }

   public void glBindTexture(int texture) {
      if (runDirectGlCall()) {
         LWJGLServiceProvider.LWJGL.glBindTexture(3553, texture);
      }

      GlStateManager._bindTexture(texture);
   }

   public void glViewport(int x, int y, int viewportWidth, int viewportHeight) {
      GlStateManager._viewport(x, y, viewportWidth, viewportHeight);
   }
}
