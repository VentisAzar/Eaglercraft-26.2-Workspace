package com.seibel.distanthorizons.common.render.openGl;

import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.render.CameraZoom;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class GlDhCrosshairDepthReader {
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   public static final GlDhCrosshairDepthReader INSTANCE = new GlDhCrosshairDepthReader();
   private int depthBufferId = 0;
   private long readFence = 0L;

   private GlDhCrosshairDepthReader() {
   }

   public void tryRead(int framebufferId, int width, int height, DhApiRenderParam renderParams) {
      if (this.readFence != 0L) {
         if (LWJGLServiceProvider.LWJGL.glClientWaitSync(this.readFence, 0, 0L) == 37147) {
            return;
         }

         LWJGLServiceProvider.LWJGL.glDeleteSync(this.readFence);
         this.readFence = 0L;
         LWJGLServiceProvider.LWJGL.glBindBuffer(35051, this.depthBufferId);
         ByteBuffer depthData = LWJGLServiceProvider.LWJGL.glMapBufferRange(35051, 0L, 4L, 1);
         CameraZoom.INSTANCE.setCrosshairTarget(depthData.order(ByteOrder.nativeOrder()).getFloat(0), (RenderParam)renderParams);
         LWJGLServiceProvider.LWJGL.glUnmapBuffer(35051);
         LWJGLServiceProvider.LWJGL.glBindBuffer(35051, 0);
      }

      if (!(CameraZoom.INSTANCE.magnification <= 1.0)) {
         if (this.depthBufferId == 0) {
            this.depthBufferId = LWJGLServiceProvider.LWJGL.glGenBuffers();
            LWJGLServiceProvider.LWJGL.glBindBuffer(35051, this.depthBufferId);
            LWJGLServiceProvider.LWJGL.glBufferData(35051, 4L, 35041);
         }

         GLMC.glBindFramebuffer(36008, framebufferId);
         LWJGLServiceProvider.LWJGL.glBindBuffer(35051, this.depthBufferId);
         LWJGLServiceProvider.LWJGL.glReadPixels(width / 2, height / 2, 1, 1, 6402, 5126, 0L);
         LWJGLServiceProvider.LWJGL.glBindBuffer(35051, 0);
         this.readFence = LWJGLServiceProvider.LWJGL.glFenceSync(37143, 0);
      }
   }
}
