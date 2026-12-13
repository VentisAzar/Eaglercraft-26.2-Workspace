package com.seibel.distanthorizons.common.render.blaze.util;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.seibel.distanthorizons.common.render.blaze.wrappers.BlazeVertexFormatBuilder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.function.Supplier;

public class BlazePostProcessUtil {
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   private static final float[] VERTICES = new float[]{-1.0F, -1.0F, 1.0F, -1.0F, 1.0F, 1.0F, -1.0F, 1.0F};

   public static GpuBuffer createAndUploadScreenVertexData(String name) {
      Supplier<String> labelSupplier = () -> "distantHorizons:" + name;
      int usage = 40;
      int size = VERTICES.length * 4;
      GpuBuffer vboGpuBuffer = GPU_DEVICE.createBuffer(labelSupplier, usage, size);
      int length = VERTICES.length * 4;
      GpuBufferSlice bufferSlice = new GpuBufferSlice(vboGpuBuffer, 0L, length);
      ByteBuffer byteBuffer = ByteBuffer.allocateDirect(VERTICES.length * 4);
      byteBuffer.order(ByteOrder.nativeOrder());
      byteBuffer.asFloatBuffer().put(VERTICES);
      byteBuffer.rewind();
      COMMAND_ENCODER.writeToBuffer(bufferSlice, byteBuffer);
      return vboGpuBuffer;
   }

   public static VertexFormat createVertexFormat() {
      return new BlazeVertexFormatBuilder().add("vPosition", BlazeDhVertexFormatUtil.SCREEN_POS).build();
   }
}
