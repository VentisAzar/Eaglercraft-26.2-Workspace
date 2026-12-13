package com.seibel.distanthorizons.common.render.openGl.util;

import com.seibel.distanthorizons.common.render.openGl.glObject.shader.GlShaderProgram;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;

public abstract class GlAbstractShaderRenderer {
   protected static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   protected GlShaderProgram shader;
   protected boolean init = false;

   protected GlAbstractShaderRenderer() {
   }

   public void init() {
      if (!this.init) {
         this.init = true;
         this.onInit();
      }
   }

   protected void onInit() {
   }

   protected void onApplyUniforms(RenderParam renderParams) {
   }

   protected void onRender(RenderParam renderParam) {
   }

   public void render(RenderParam renderParams) {
      this.init();
      this.shader.bind();
      this.onApplyUniforms(renderParams);
      int width = MC_RENDER.getTargetFramebufferViewportWidth();
      int height = MC_RENDER.getTargetFramebufferViewportHeight();
      GLMC.glViewport(0, 0, width, height);
      this.onRender(renderParams);
      this.shader.unbind();
   }

   public void free() {
      if (this.shader != null) {
         this.shader.free();
      }
   }
}
