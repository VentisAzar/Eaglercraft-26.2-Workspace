package com.seibel.distanthorizons.common.render.blaze.util;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;

public class BlazeUniformUtil {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();

   public static GpuBuffer createBuffer(String uniformName, int size, GpuBuffer vboGpuBuffer) {
      if (vboGpuBuffer == null || vboGpuBuffer.size() < size) {
         if (vboGpuBuffer != null) {
            vboGpuBuffer.close();
         }

         int usage = 168;
         vboGpuBuffer = GPU_DEVICE.createBuffer(() -> uniformName, usage, size);
      }

      return vboGpuBuffer;
   }
}
