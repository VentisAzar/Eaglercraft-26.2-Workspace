package com.seibel.distanthorizons.common.render.openGl.terrain;

import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiBlockTextureAtlas;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.coreapi.util.TextureUtil;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;
import java.nio.ByteBuffer;

public class GlBlockTextureAtlas implements IDhApiBlockTextureAtlas {
   public static final GlBlockTextureAtlas INSTANCE = new GlBlockTextureAtlas();
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   public static final int GL_BOUND_INDEX = 1;
   private final GlBlockTextureAtlas.PixelUploadGlState uploadGlState = new GlBlockTextureAtlas.PixelUploadGlState();
   private int textureId = 0;

   private GlBlockTextureAtlas() {
   }

   @Override
   public void tryCreateOrResize(int width, int height) {
      if (this.textureId != 0) {
         LWJGLServiceProvider.LWJGL.glDeleteTextures(this.textureId);
      }

      this.textureId = LWJGLServiceProvider.LWJGL.glGenTextures();
      LWJGLServiceProvider.LWJGL.glBindTexture(3553, this.textureId);
      LWJGLServiceProvider.LWJGL.glTexImage2D(3553, 0, 32856, width, height, 0, 6408, 5121, (ByteBuffer)null);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 10241, 9986);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 10240, 9728);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 10242, 10497);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 10243, 10497);
      int mipLevels = (int)Math.sqrt(TextureUtil.TEXTURE_WIDTH_AND_HEIGHT);
      LWJGLServiceProvider.LWJGL.glTexParameteri(3553, 33085, mipLevels);
   }

   public int getTextureId() {
      return this.textureId;
   }

   public void bind() {
      LWJGLServiceProvider.LWJGL.glActiveTexture(33985);
      LWJGLServiceProvider.LWJGL.glBindSampler(1, 0);
      LWJGLServiceProvider.LWJGL.glBindTexture(3553, this.textureId);
      LWJGLServiceProvider.LWJGL.glActiveTexture(33984);
   }

   public void unbind() {
      LWJGLServiceProvider.LWJGL.glActiveTexture(33985);
      LWJGLServiceProvider.LWJGL.glBindTexture(3553, 0);
      LWJGLServiceProvider.LWJGL.glActiveTexture(33984);
   }

   @Override
   public void beforeWriteToTexture() {
      this.uploadGlState.saveState();
      LWJGLServiceProvider.LWJGL.glBindTexture(3553, this.textureId);
      LWJGLServiceProvider.LWJGL.glPixelStorei(3314, TextureUtil.TEXTURE_WIDTH_AND_HEIGHT);
      LWJGLServiceProvider.LWJGL.glPixelStorei(3316, 0);
      LWJGLServiceProvider.LWJGL.glPixelStorei(3315, 0);
      LWJGLServiceProvider.LWJGL.glPixelStorei(3317, 1);
   }

   @Override
   public void writeToTexture(ByteBuffer pixelBuffer, int destinationX, int destinationY, int tileWidth, int tileHeight) {
      LWJGLServiceProvider.LWJGL.glTexSubImage2D(3553, 0, destinationX, destinationY, tileWidth, tileHeight, 6408, 5121, pixelBuffer);
   }

   @Override
   public void afterWriteToTexture() {
      LWJGLServiceProvider.LWJGL.glGenerateMipmap(3553);
      this.uploadGlState.close();
   }

   private static class PixelUploadGlState implements AutoCloseable {
      private int unpackRowLength = 0;
      private int unpackSkipPixels = 0;
      private int unpackSkipRows = 0;
      private int unpackAlignment = 0;
      private int textureBinding = 0;

      public void saveState() {
         this.unpackRowLength = LWJGLServiceProvider.LWJGL.glGetInteger(3314);
         this.unpackSkipPixels = LWJGLServiceProvider.LWJGL.glGetInteger(3316);
         this.unpackSkipRows = LWJGLServiceProvider.LWJGL.glGetInteger(3315);
         this.unpackAlignment = LWJGLServiceProvider.LWJGL.glGetInteger(3317);
         GlBlockTextureAtlas.GLMC.glActiveTexture(33984);
         this.textureBinding = LWJGLServiceProvider.LWJGL.glGetInteger(32873);
      }

      @Override
      public void close() {
         LWJGLServiceProvider.LWJGL.glBindTexture(3553, this.textureBinding);
         LWJGLServiceProvider.LWJGL.glPixelStorei(3314, this.unpackRowLength);
         LWJGLServiceProvider.LWJGL.glPixelStorei(3316, this.unpackSkipPixels);
         LWJGLServiceProvider.LWJGL.glPixelStorei(3315, this.unpackSkipRows);
         LWJGLServiceProvider.LWJGL.glPixelStorei(3317, this.unpackAlignment);
      }
   }
}
