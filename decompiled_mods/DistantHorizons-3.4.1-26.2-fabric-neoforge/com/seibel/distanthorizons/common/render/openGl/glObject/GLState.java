package com.seibel.distanthorizons.common.render.openGl.glObject;

import com.seibel.distanthorizons.common.render.openGl.glObject.enums.GLEnums;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public class GLState implements AutoCloseable {
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   public int program;
   public int vao;
   public int vbo;
   public int ebo;
   public int fbo;
   public int texture2D;
   public int activeTextureNumber;
   public int texture0;
   public int texture1;
   public int texture2;
   public int texture3;
   public int frameBufferTexture0;
   public int frameBufferTexture1;
   public int frameBufferDepthTexture;
   public boolean blend;
   public boolean scissor;
   public int blendEqRGB;
   public int blendEqAlpha;
   public int blendSrcColor;
   public int blendSrcAlpha;
   public int blendDstColor;
   public int blendDstAlpha;
   public boolean depth;
   public boolean writeToDepthBuffer;
   public int depthFunc;
   public boolean stencil;
   public int stencilFunc;
   public int stencilRef;
   public int stencilMask;
   public int[] view;
   public boolean cull;
   public int cullMode;
   public int polyMode;

   public GLState() {
      this.saveState();
   }

   public void saveState() {
      this.program = LWJGLServiceProvider.LWJGL.glGetInteger(35725);
      this.vao = LWJGLServiceProvider.LWJGL.glGetInteger(34229);
      this.vbo = LWJGLServiceProvider.LWJGL.glGetInteger(34964);
      this.ebo = LWJGLServiceProvider.LWJGL.glGetInteger(34965);
      this.fbo = LWJGLServiceProvider.LWJGL.glGetInteger(36006);
      this.texture2D = LWJGLServiceProvider.LWJGL.glGetInteger(32873);
      this.activeTextureNumber = LWJGLServiceProvider.LWJGL.glGetInteger(34016);
      GLMC.glActiveTexture(33984);
      this.texture0 = LWJGLServiceProvider.LWJGL.glGetInteger(32873);
      GLMC.glActiveTexture(33985);
      this.texture1 = LWJGLServiceProvider.LWJGL.glGetInteger(32873);
      GLMC.glActiveTexture(33986);
      this.texture2 = LWJGLServiceProvider.LWJGL.glGetInteger(32873);
      GLMC.glActiveTexture(33987);
      this.texture3 = LWJGLServiceProvider.LWJGL.glGetInteger(32873);
      GLMC.glActiveTexture(this.activeTextureNumber);
      if (this.fbo != 0) {
         this.frameBufferTexture0 = LWJGLServiceProvider.LWJGL.glGetFramebufferAttachmentParameteri(36160, 36064, 36049);
         this.frameBufferTexture1 = LWJGLServiceProvider.LWJGL.glGetFramebufferAttachmentParameteri(36160, 36065, 36049);
         int depthType = LWJGLServiceProvider.LWJGL.glGetFramebufferAttachmentParameteri(36160, 36096, 36048);
         this.frameBufferDepthTexture = depthType == 5890 ? LWJGLServiceProvider.LWJGL.glGetFramebufferAttachmentParameteri(36160, 36096, 36049) : 0;
      } else {
         this.frameBufferTexture0 = 0;
         this.frameBufferTexture1 = 0;
         this.frameBufferDepthTexture = 0;
      }

      this.blend = LWJGLServiceProvider.LWJGL.glIsEnabled(3042);
      this.scissor = LWJGLServiceProvider.LWJGL.glIsEnabled(3089);
      this.blendEqRGB = LWJGLServiceProvider.LWJGL.glGetInteger(32777);
      this.blendEqAlpha = LWJGLServiceProvider.LWJGL.glGetInteger(34877);
      this.blendSrcColor = LWJGLServiceProvider.LWJGL.glGetInteger(32969);
      this.blendSrcAlpha = LWJGLServiceProvider.LWJGL.glGetInteger(32971);
      this.blendDstColor = LWJGLServiceProvider.LWJGL.glGetInteger(32968);
      this.blendDstAlpha = LWJGLServiceProvider.LWJGL.glGetInteger(32970);
      this.depth = LWJGLServiceProvider.LWJGL.glIsEnabled(2929);
      this.writeToDepthBuffer = LWJGLServiceProvider.LWJGL.glGetInteger(2930) == 1;
      this.depthFunc = LWJGLServiceProvider.LWJGL.glGetInteger(2932);
      this.stencil = LWJGLServiceProvider.LWJGL.glIsEnabled(2960);
      this.stencilFunc = LWJGLServiceProvider.LWJGL.glGetInteger(2962);
      this.stencilRef = LWJGLServiceProvider.LWJGL.glGetInteger(2967);
      this.stencilMask = LWJGLServiceProvider.LWJGL.glGetInteger(2963);
      this.view = new int[4];
      LWJGLServiceProvider.LWJGL.glGetIntegerv(2978, this.view);
      this.cull = LWJGLServiceProvider.LWJGL.glIsEnabled(2884);
      this.cullMode = LWJGLServiceProvider.LWJGL.glGetInteger(2885);
      int[] polyModes = new int[2];
      LWJGLServiceProvider.LWJGL.glGetIntegerv(2880, polyModes);
      this.polyMode = polyModes[0];
   }

   @Override
   public void close() {
      GLMC.glBindFramebuffer(36160, 0);
      boolean frameBufferSet = false;
      if (this.fbo != 0 && GL30.glIsFramebuffer(this.fbo)) {
         GLMC.glBindFramebuffer(36160, this.fbo);
         frameBufferSet = true;
      }

      if (this.blend) {
         GLMC.enableBlend();
      } else {
         GLMC.disableBlend();
      }

      if (this.scissor) {
         GLMC.enableScissorTest();
      } else {
         GLMC.disableScissorTest();
      }

      GLMC.glActiveTexture(33984);
      GLMC.glBindTexture(LWJGLServiceProvider.LWJGL.glIsTexture(this.texture0) ? this.texture0 : 0);
      GLMC.glActiveTexture(33985);
      GLMC.glBindTexture(LWJGLServiceProvider.LWJGL.glIsTexture(this.texture1) ? this.texture1 : 0);
      GLMC.glActiveTexture(33986);
      GLMC.glBindTexture(LWJGLServiceProvider.LWJGL.glIsTexture(this.texture2) ? this.texture2 : 0);
      GLMC.glActiveTexture(33987);
      GLMC.glBindTexture(LWJGLServiceProvider.LWJGL.glIsTexture(this.texture3) ? this.texture3 : 0);
      GLMC.glActiveTexture(this.activeTextureNumber);
      GLMC.glBindTexture(LWJGLServiceProvider.LWJGL.glIsTexture(this.texture2D) ? this.texture2D : 0);
      if (frameBufferSet) {
         if (LWJGLServiceProvider.LWJGL.glIsTexture(this.frameBufferTexture0)) {
            LWJGLServiceProvider.LWJGL.glFramebufferTexture2D(36160, 36064, 3553, this.frameBufferTexture0, 0);
         }

         if (this.frameBufferTexture1 != 0 && LWJGLServiceProvider.LWJGL.glIsTexture(this.frameBufferTexture1)) {
            LWJGLServiceProvider.LWJGL.glFramebufferTexture2D(36160, 36065, 3553, this.frameBufferTexture1, 0);
         }

         if (LWJGLServiceProvider.LWJGL.glIsTexture(this.frameBufferDepthTexture)) {
            LWJGLServiceProvider.LWJGL.glFramebufferTexture2D(36160, 36096, 3553, this.frameBufferDepthTexture, 0);
         }
      }

      LWJGLServiceProvider.LWJGL.glBindVertexArray(GL30.glIsVertexArray(this.vao) ? this.vao : 0);
      LWJGLServiceProvider.LWJGL.glBindBuffer(34962, GL15.glIsBuffer(this.vbo) ? this.vbo : 0);
      LWJGLServiceProvider.LWJGL.glBindBuffer(34963, GL15.glIsBuffer(this.ebo) ? this.ebo : 0);
      LWJGLServiceProvider.LWJGL.glUseProgram(GL20.glIsProgram(this.program) ? this.program : 0);
      if (this.writeToDepthBuffer) {
         GLMC.enableDepthMask();
      } else {
         GLMC.disableDepthMask();
      }

      GLMC.glBlendFunc(this.blendSrcColor, this.blendDstColor);
      LWJGLServiceProvider.LWJGL.glBlendEquationSeparate(this.blendEqRGB, this.blendEqAlpha);
      GLMC.glBlendFuncSeparate(this.blendSrcColor, this.blendDstColor, this.blendSrcAlpha, this.blendDstAlpha);
      if (this.depth) {
         GLMC.enableDepthTest();
      } else {
         GLMC.disableDepthTest();
      }

      GLMC.glDepthFunc(this.depthFunc);
      if (this.stencil) {
         LWJGLServiceProvider.LWJGL.glEnable(2960);
      } else {
         LWJGLServiceProvider.LWJGL.glDisable(2960);
      }

      LWJGLServiceProvider.LWJGL.glStencilFunc(this.stencilFunc, this.stencilRef, this.stencilMask);
      GLMC.glViewport(this.view[0], this.view[1], this.view[2], this.view[3]);
      if (this.cull) {
         GLMC.enableFaceCulling();
      } else {
         GLMC.disableFaceCulling();
      }

      LWJGLServiceProvider.LWJGL.glCullFace(this.cullMode);
      LWJGLServiceProvider.LWJGL.glPolygonMode(1032, this.polyMode);
   }

   @Override
   public String toString() {
      return "GLState{program="
         + this.program
         + ", vao="
         + this.vao
         + ", vbo="
         + this.vbo
         + ", ebo="
         + this.ebo
         + ", fbo="
         + this.fbo
         + ", text="
         + GLEnums.getString(this.texture2D)
         + "@"
         + this.activeTextureNumber
         + ", text0="
         + GLEnums.getString(this.texture0)
         + ", FB text0="
         + this.frameBufferTexture0
         + ", FB text1="
         + this.frameBufferTexture1
         + ", FB depth="
         + this.frameBufferDepthTexture
         + ", blend="
         + this.blend
         + ", scissor="
         + this.scissor
         + ", blendMode="
         + GLEnums.getString(this.blendSrcColor)
         + ","
         + GLEnums.getString(this.blendDstColor)
         + ", depth="
         + this.depth
         + ", depthFunc="
         + GLEnums.getString(this.depthFunc)
         + ", stencil="
         + this.stencil
         + ", stencilFunc="
         + GLEnums.getString(this.stencilFunc)
         + ", stencilRef="
         + this.stencilRef
         + ", stencilMask="
         + this.stencilMask
         + ", view={x:"
         + this.view[0]
         + ", y:"
         + this.view[1]
         + ", w:"
         + this.view[2]
         + ", h:"
         + this.view[3]
         + "}, cull="
         + this.cull
         + ", cullMode="
         + GLEnums.getString(this.cullMode)
         + ", polyMode="
         + GLEnums.getString(this.polyMode)
         + "}";
   }
}
