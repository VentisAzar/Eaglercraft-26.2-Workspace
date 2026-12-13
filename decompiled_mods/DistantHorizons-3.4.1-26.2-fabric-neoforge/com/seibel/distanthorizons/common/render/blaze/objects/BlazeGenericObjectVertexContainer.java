package com.seibel.distanthorizons.common.render.blaze.objects;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiGenericObjectVertexBufferContainer;
import com.seibel.distanthorizons.api.objects.render.DhApiRenderableBox;
import com.seibel.distanthorizons.common.render.openGl.glObject.enums.GLEnums;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderThreadTaskHandler;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

public class BlazeGenericObjectVertexContainer implements IDhApiGenericObjectVertexBufferContainer {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   private static final int[] BOX_INDICES = new int[]{
      2, 1, 0, 0, 3, 2, 6, 5, 4, 4, 7, 6, 10, 9, 8, 8, 11, 10, 14, 13, 12, 12, 15, 14, 18, 17, 16, 16, 19, 18, 20, 21, 22, 22, 23, 20
   };
   public GpuBuffer vboGpuBuffer;
   public GpuBuffer indexGpuBuffer;
   private ByteBuffer vertexBuffer = ByteBuffer.allocateDirect(0);
   private ByteBuffer indexBuffer = ByteBuffer.allocateDirect(0);
   public int uploadedBoxCount = 0;
   private IDhApiGenericObjectVertexBufferContainer.EState state = IDhApiGenericObjectVertexBufferContainer.EState.NEW;

   @Override
   public IDhApiGenericObjectVertexBufferContainer.EState getState() {
      return this.state;
   }

   @Override
   public void setState(IDhApiGenericObjectVertexBufferContainer.EState state) {
      this.state = state;
   }

   @Override
   public void updateCpuSideVertexData(List<DhApiRenderableBox> uploadBoxList) {
      int boxCount = uploadBoxList.size();
      if (this.uploadedBoxCount != boxCount) {
         this.uploadedBoxCount = boxCount;
         int vertexBufferSize = this.vertexBufferSize();
         this.vertexBuffer = ByteBuffer.allocateDirect(vertexBufferSize);
         this.vertexBuffer.order(ByteOrder.nativeOrder());
         int indexBufferSize = this.indexBufferSize();
         this.indexBuffer = ByteBuffer.allocateDirect(indexBufferSize);
         this.indexBuffer.order(ByteOrder.nativeOrder());
      }

      this.vertexBuffer.position(0);
      this.indexBuffer.position(0);

      for (int boxIndex = 0; boxIndex < boxCount; boxIndex++) {
         int indexOffset = boxIndex * 24;

         for (int i = 0; i < BOX_INDICES.length; i++) {
            this.indexBuffer.putInt(BOX_INDICES[i] + indexOffset);
         }

         DhApiRenderableBox box = uploadBoxList.get(boxIndex);
         double[] boxVertices = new double[]{
            box.minPos.x,
            box.minPos.y,
            box.minPos.z,
            box.maxPos.x,
            box.minPos.y,
            box.minPos.z,
            box.maxPos.x,
            box.maxPos.y,
            box.minPos.z,
            box.minPos.x,
            box.maxPos.y,
            box.minPos.z,
            box.minPos.x,
            box.maxPos.y,
            box.maxPos.z,
            box.maxPos.x,
            box.maxPos.y,
            box.maxPos.z,
            box.maxPos.x,
            box.minPos.y,
            box.maxPos.z,
            box.minPos.x,
            box.minPos.y,
            box.maxPos.z,
            box.minPos.x,
            box.minPos.y,
            box.maxPos.z,
            box.minPos.x,
            box.minPos.y,
            box.minPos.z,
            box.minPos.x,
            box.maxPos.y,
            box.minPos.z,
            box.minPos.x,
            box.maxPos.y,
            box.maxPos.z,
            box.maxPos.x,
            box.minPos.y,
            box.maxPos.z,
            box.maxPos.x,
            box.maxPos.y,
            box.maxPos.z,
            box.maxPos.x,
            box.maxPos.y,
            box.minPos.z,
            box.maxPos.x,
            box.minPos.y,
            box.minPos.z,
            box.minPos.x,
            box.minPos.y,
            box.maxPos.z,
            box.maxPos.x,
            box.minPos.y,
            box.maxPos.z,
            box.maxPos.x,
            box.minPos.y,
            box.minPos.z,
            box.minPos.x,
            box.minPos.y,
            box.minPos.z,
            box.minPos.x,
            box.maxPos.y,
            box.maxPos.z,
            box.maxPos.x,
            box.maxPos.y,
            box.maxPos.z,
            box.maxPos.x,
            box.maxPos.y,
            box.minPos.z,
            box.minPos.x,
            box.maxPos.y,
            box.minPos.z
         };

         for (int vertexIndex = 0; vertexIndex < boxVertices.length; vertexIndex += 3) {
            this.vertexBuffer.putFloat((float)boxVertices[vertexIndex]);
            this.vertexBuffer.putFloat((float)boxVertices[vertexIndex + 1]);
            this.vertexBuffer.putFloat((float)boxVertices[vertexIndex + 2]);
            int color = ColorUtil.toColorInt(box.color);
            byte r = (byte)ColorUtil.getRed(color);
            byte g = (byte)ColorUtil.getGreen(color);
            byte b = (byte)ColorUtil.getBlue(color);
            byte a = (byte)ColorUtil.getAlpha(color);
            this.vertexBuffer.put(r);
            this.vertexBuffer.put(g);
            this.vertexBuffer.put(b);
            this.vertexBuffer.put(a);
            this.vertexBuffer.put(box.material);
            this.vertexBuffer.put((byte)0);
            this.vertexBuffer.put((byte)0);
            this.vertexBuffer.put((byte)0);
         }
      }

      this.vertexBuffer.flip();
      this.indexBuffer.flip();
   }

   private int vertexBufferSize() {
      int boxCount = Math.max(this.uploadedBoxCount, 1);
      int faceCount = boxCount * 6;
      int vertexCount = faceCount * 6;
      int byteSize = vertexCount * 3 * 4;
      byteSize += vertexCount * 4;
      return byteSize + 1;
   }

   private int indexBufferSize() {
      int boxCount = Math.max(this.uploadedBoxCount, 1);
      int quadCount = boxCount * 6 * 6;
      return quadCount * GLEnums.getTypeSize(5125);
   }

   @Override
   public void uploadDataToGpu() {
      int totalVertexByteSize = this.vertexBufferSize();
      if (this.vboGpuBuffer == null || this.vboGpuBuffer.size() != totalVertexByteSize) {
         if (this.vboGpuBuffer != null) {
            this.vboGpuBuffer.close();
         }

         int usage = 40;
         this.vboGpuBuffer = GPU_DEVICE.createBuffer(this::getVertexBufferName, usage, totalVertexByteSize);
      }

      GpuBufferSlice bufferSlice = new GpuBufferSlice(this.vboGpuBuffer, 0L, totalVertexByteSize);
      COMMAND_ENCODER.writeToBuffer(bufferSlice, this.vertexBuffer);
      totalVertexByteSize = this.indexBufferSize();
      if (this.indexGpuBuffer == null || this.indexGpuBuffer.size() != totalVertexByteSize) {
         if (this.indexGpuBuffer != null) {
            this.indexGpuBuffer.close();
         }

         int usage = 72;
         this.indexGpuBuffer = GPU_DEVICE.createBuffer(this::getIndexBufferName, usage, totalVertexByteSize);
      }

      int offset = 0;
      GpuBufferSlice bufferSlicex = new GpuBufferSlice(this.indexGpuBuffer, offset, totalVertexByteSize);
      COMMAND_ENCODER.writeToBuffer(bufferSlicex, this.indexBuffer);
   }

   private String getVertexBufferName() {
      return "distantHorizons:GenericVertexBuffer";
   }

   private String getIndexBufferName() {
      return "distantHorizons:GenericIndexBuffer";
   }

   @Override
   public void close() {
      RenderThreadTaskHandler.INSTANCE.queueRunningOnRenderThread("BlazeGenericObjectVertexContainer close", () -> {
         if (this.vboGpuBuffer != null) {
            this.vboGpuBuffer.close();
         }

         if (this.indexGpuBuffer != null) {
            this.indexGpuBuffer.close();
         }
      });
   }
}
