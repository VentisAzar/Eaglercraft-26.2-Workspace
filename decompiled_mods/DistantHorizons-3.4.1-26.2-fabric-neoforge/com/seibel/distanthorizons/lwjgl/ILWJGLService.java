package com.seibel.distanthorizons.lwjgl;

import java.io.PrintStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

public interface ILWJGLService {
   boolean isOpenGLVersionSupported(int var1, int var2);

   boolean isExtensionSupported(EGLExtension var1);

   boolean isFeatureSupported(EGLFeature var1);

   int getPointerSize();

   int glGenBuffers();

   void glDeleteBuffers(int var1);

   void glBindBuffer(int var1, int var2);

   void glBufferData(int var1, long var2, int var4);

   void glBufferData(int var1, ByteBuffer var2, int var3);

   void glBufferData(int var1, long var2, long var4, int var6);

   void glBufferData(int var1, int[] var2, int var3);

   void glBufferData(int var1, float[] var2, int var3);

   void glBufferStorage(int var1, ByteBuffer var2, int var3);

   void glBufferStorage(int var1, long var2, int var4);

   void glBufferSubData(int var1, long var2, ByteBuffer var4);

   ByteBuffer glMapBufferRange(int var1, long var2, long var4, int var6);

   long nglMapBuffer(int var1, int var2);

   ByteBuffer glMapBuffer(int var1, int var2);

   void glUnmapBuffer(int var1);

   void glFlushMappedBufferRange(int var1, long var2, long var4);

   void glCopyBufferSubData(int var1, int var2, long var3, long var5, long var7);

   void glBindBufferBase(int var1, int var2, int var3);

   void glBindVertexBuffer(int var1, int var2, int var3, int var4);

   int glGenVertexArrays();

   void glDeleteVertexArrays(int var1);

   void glBindVertexArray(int var1);

   void glVertexAttribPointer(int var1, int var2, int var3, boolean var4, int var5, long var6);

   void glVertexAttribIPointer(int var1, int var2, int var3, int var4, long var5);

   void glEnableVertexAttribArray(int var1);

   void glDisableVertexAttribArray(int var1);

   void glVertexAttribDivisor(int var1, int var2);

   void glVertexAttribFormat(int var1, int var2, int var3, boolean var4, int var5);

   void glVertexAttribIFormat(int var1, int var2, int var3, int var4);

   void glVertexAttribBinding(int var1, int var2);

   int glCreateShader(int var1);

   void glShaderSource(int var1, CharSequence var2);

   void glShaderSourceSafe(int var1, CharSequence var2);

   void glCompileShader(int var1);

   String glGetShaderInfoLog(int var1, int var2);

   int glGetShaderi(int var1, int var2);

   void glDeleteShader(int var1);

   int glCreateProgram();

   void glAttachShader(int var1, int var2);

   void glLinkProgram(int var1);

   String glGetProgramInfoLog(int var1, int var2);

   int glGetProgrami(int var1, int var2);

   void glUseProgram(int var1);

   void glDeleteProgram(int var1);

   void glBindAttribLocation(int var1, int var2, CharSequence var3);

   void glBindFragDataLocation(int var1, int var2, CharSequence var3);

   int glGetUniformLocation(int var1, CharSequence var2);

   int glGetUniformBlockIndex(int var1, CharSequence var2);

   void glUniformBlockBinding(int var1, int var2, int var3);

   void glUniform1f(int var1, float var2);

   void glUniform1i(int var1, int var2);

   void glUniform1fv(int var1, FloatBuffer var2);

   void glUniform2i(int var1, int var2, int var3);

   void glUniform2f(int var1, int var2, int var3);

   void glUniform3f(int var1, float var2, float var3, float var4);

   void glUniform3i(int var1, int var2, int var3, int var4);

   void glUniform3fv(int var1, FloatBuffer var2);

   void glUniform3fv(int var1, float[] var2);

   void glUniform4f(int var1, float var2, float var3, float var4, float var5);

   void glUniform4fv(int var1, FloatBuffer var2);

   void glUniform4fv(int var1, float[] var2);

   void glUniformMatrix3fv(int var1, boolean var2, FloatBuffer var3);

   void glUniformMatrix4fv(int var1, boolean var2, FloatBuffer var3);

   void glDrawArrays(int var1, int var2, int var3);

   void glDrawElements(int var1, int var2, int var3, int var4);

   void glDrawElementsBaseVertex(int var1, int var2, int var3, long var4, int var6);

   void glDrawElementsInstanced(int var1, int var2, int var3, int var4, int var5);

   void glMultiDrawElementsBaseVertex(int var1, long var2, int var4, long var5, int var7, long var8);

   void glMultiDrawElementsIndirect(int var1, int var2, long var3, int var5, int var6);

   long glFenceSync(int var1, int var2);

   int glClientWaitSync(long var1, int var3, long var4);

   int glGetSynci(long var1, int var3, IntBuffer var4);

   void glWaitSync(long var1, int var3, long var4);

   void glDeleteSync(long var1);

   void glFlush();

   int glGenQueries();

   void glDeleteQueries(int var1);

   void glQueryCounter(int var1, int var2);

   long glGetQueryObjectui64(int var1, int var2);

   default PrintStream getDebugStream() {
      return System.err;
   }

   int setupDebugCallback(IDebugMessageHandler var1);

   void disableDebugCallback();

   void glObjectLabel(int var1, int var2, CharSequence var3);

   void glPushDebugGroup(int var1, int var2, CharSequence var3);

   void glPopDebugGroup();

   int glGenTextures();

   void glGenTextures(int[] var1);

   void glDeleteTextures(int var1);

   void glDeleteTextures(int[] var1);

   void glBindTexture(int var1, int var2);

   void glActiveTexture(int var1);

   int glGetTexLevelParameteri(int var1, int var2, int var3);

   void glCopyTexSubImage2D(int var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8);

   void glPixelStorei(int var1, int var2);

   void glTexParameteri(int var1, int var2, int var3);

   void glTexImage2D(int var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, ByteBuffer var9);

   void glTexSubImage2D(int var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, ByteBuffer var9);

   void glGenerateMipmap(int var1);

   boolean glIsTexture(int var1);

   void glBindSampler(int var1, int var2);

   int glGenFramebuffers();

   void glDeleteFramebuffers(int var1);

   void glBindFramebuffer(int var1, int var2);

   int glCheckFramebufferStatus(int var1);

   void glFramebufferTexture2D(int var1, int var2, int var3, int var4, int var5);

   void glFramebufferTexture(int var1, int var2, int var3, int var4);

   int glGetFramebufferAttachmentParameteri(int var1, int var2, int var3);

   void glReadPixels(int var1, int var2, int var3, int var4, int var5, int var6, long var7);

   void glEnable(int var1);

   void glDisable(int var1);

   void glEnablei(int var1, int var2);

   void glDisablei(int var1, int var2);

   boolean glIsEnabled(int var1);

   void glBlendFunc(int var1, int var2);

   void glBlendFuncSeparate(int var1, int var2, int var3, int var4);

   void glBlendEquation(int var1);

   void glBlendEquationSeparate(int var1, int var2);

   void glDepthFunc(int var1);

   void glDepthMask(boolean var1);

   void glColorMask(boolean var1, boolean var2, boolean var3, boolean var4);

   void glViewport(int var1, int var2, int var3, int var4);

   void glClear(int var1);

   void glClearColor(float var1, float var2, float var3, float var4);

   void glClearDepth(double var1);

   void glCullFace(int var1);

   void glPolygonMode(int var1, int var2);

   void glStencilFunc(int var1, int var2, int var3);

   int glGetError();

   void glColor4f(float var1, float var2, float var3, float var4);

   void glMatrixMode(int var1);

   void glLoadMatrixf(FloatBuffer var1);

   void glFogf(int var1, float var2);

   int glGetInteger(int var1);

   void glGetIntegerv(int var1, int[] var2);

   void glGetFloatv(int var1, float[] var2);

   boolean glGetBoolean(int var1);

   String glGetString(int var1);

   int glGetAttribLocation(int var1, CharSequence var2);

   AbstractMemoryStack stackPush();

   long nmemAlloc(long var1);

   long nmemCalloc(long var1, long var3);

   long nmemAlignedAlloc(long var1, long var3);

   long nmemRealloc(long var1, long var3);

   void nmemFree(long var1);

   void nmemAlignedFree(long var1);

   ByteBuffer memAlloc(int var1);

   ByteBuffer memCalloc(int var1);

   ByteBuffer memRealloc(ByteBuffer var1, int var2);

   void memFree(Buffer var1);

   ByteBuffer memByteBuffer(long var1, int var3);

   long memAddress(Buffer var1);

   long memAddress(Buffer var1, int var2);

   void memSet(long var1, int var3, long var4);

   void memCopy(long var1, long var3, long var5);

   default void memCopy(ByteBuffer src, ByteBuffer dst) {
      this.memCopy(this.memAddress(src), this.memAddress(dst), src.remaining());
   }

   void memPutByte(long var1, byte var3);

   void memPutShort(long var1, short var3);

   void memPutInt(long var1, int var3);

   void memPutFloat(long var1, float var3);

   void memPutLong(long var1, long var3);

   void memPutAddress(long var1, long var3);

   byte memGetByte(long var1);

   short memGetShort(long var1);

   int memGetInt(long var1);

   float memGetFloat(long var1);

   long memGetLong(long var1);

   long memGetAddress(long var1);

   ByteBuffer memSlice(ByteBuffer var1, int var2, int var3);

   boolean isRunningOnRenderThread();
}
