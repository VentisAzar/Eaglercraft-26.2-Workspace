package com.seibel.distanthorizons.common.render.blaze;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.buffers.GpuBufferSlice.MappedView;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureWrapper;
import com.seibel.distanthorizons.core.render.CameraZoom;
import com.seibel.distanthorizons.core.render.RenderParam;

public class BlazeDhCrosshairDepthReader {
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   public static final BlazeDhCrosshairDepthReader INSTANCE = new BlazeDhCrosshairDepthReader();
   private GpuBuffer depthBuffer;
   private GpuFence copyFence;

   private BlazeDhCrosshairDepthReader() {
   }

   public void tryRead(BlazeTextureWrapper depthTexture, DhApiRenderParam renderParams) {
      if (this.copyFence != null) {
         if (!this.copyFence.awaitCompletion(0L)) {
            return;
         }

         this.copyFence.close();
         this.copyFence = null;
         MappedView mappedView = this.depthBuffer.map(true, false);

         try {
            CameraZoom.INSTANCE.setCrosshairTarget(mappedView.data().getFloat(0), (RenderParam)renderParams);
         } catch (Throwable var7) {
            if (mappedView != null) {
               try {
                  mappedView.close();
               } catch (Throwable var6) {
                  var7.addSuppressed(var6);
               }
            }

            throw var7;
         }

         if (mappedView != null) {
            mappedView.close();
         }
      }

      if (!(CameraZoom.INSTANCE.magnification <= 1.0) && !depthTexture.isEmpty()) {
         if (this.depthBuffer == null) {
            int usage = 9;
            this.depthBuffer = GPU_DEVICE.createBuffer(() -> "distantHorizons:CrosshairDepth", usage, 4L);
         }

         int centerX = depthTexture.getWidth() / 2;
         int centerY = depthTexture.getHeight() / 2;
         COMMAND_ENCODER.copyTextureToBuffer(depthTexture.getTexture(), this.depthBuffer, 0L, () -> {}, 0, centerX, centerY, 1, 1);
         this.copyFence = COMMAND_ENCODER.createFence();
      }
   }
}
