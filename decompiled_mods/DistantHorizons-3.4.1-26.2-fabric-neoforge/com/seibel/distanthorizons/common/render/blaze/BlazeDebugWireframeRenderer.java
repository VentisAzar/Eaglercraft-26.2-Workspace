package com.seibel.distanthorizons.common.render.blaze;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.api.objects.math.DhApiVec3f;
import com.seibel.distanthorizons.api.objects.render.IDebugBox;
import com.seibel.distanthorizons.common.render.blaze.util.BlazeDhVertexFormatUtil;
import com.seibel.distanthorizons.common.render.blaze.wrappers.BlazeVertexFormatBuilder;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPassWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPipelineBuilderWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.uniform.BlazeUniformBufferWrapper;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.render.renderer.AbstractDebugWireframeRenderer;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class BlazeDebugWireframeRenderer extends AbstractDebugWireframeRenderer {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   public static BlazeDebugWireframeRenderer INSTANCE = new BlazeDebugWireframeRenderer();
   private static final int MAX_BATCH_SIZE = 1000;
   private static final int FLOATS_PER_VERTEX = 7;
   private static final int BYTES_PER_VERTEX = 28;
   private boolean init = false;
   private RenderPipeline pipeline;
   private GpuBuffer batchIndexBuffer;
   private GpuBuffer batchVertexBuffer;
   private final BlazeUniformBufferWrapper uniformBufferWrapper = new BlazeUniformBufferWrapper("debugWireframeUniformBlock");
   private final ByteBuffer batchVertexStagingBuffer = ByteBuffer.allocateDirect(224000).order(ByteOrder.nativeOrder());
   private int batchedBoxCount = 0;

   public void init(RenderParam renderParams) {
      if (!this.init) {
         this.init = true;
         this.createPipelines(renderParams);
         this.createBuffers();
      }
   }

   private void createPipelines(RenderParam renderParams) {
      RenderPipelineBuilderWrapper pipelineBuilder = new RenderPipelineBuilderWrapper();
      pipelineBuilder.withFaceCulling(false);
      pipelineBuilder.withDepthWrite(true);
      if (renderParams.renderDefinition.getDepthDirection() == EDhApiDepthDirection.FORWARD_Z) {
         pipelineBuilder.withDepthTest(RenderPipelineBuilderWrapper.EDhDepthTest.LESS);
      } else {
         pipelineBuilder.withDepthTest(RenderPipelineBuilderWrapper.EDhDepthTest.GREATER);
      }

      pipelineBuilder.withColorWrite(true);
      pipelineBuilder.withoutBlend();
      pipelineBuilder.withPolygonMode(RenderPipelineBuilderWrapper.EDhPolygonMode.WIREFRAME);
      pipelineBuilder.withName("debug_wireframe_renderer");
      pipelineBuilder.withVertexShader("debug/blaze/vert");
      pipelineBuilder.withFragmentShader("debug/blaze/frag");
      pipelineBuilder.withUniformBuffer("uniformBlock");
      VertexFormat vertexFormat = new BlazeVertexFormatBuilder()
         .add("vPosition", BlazeDhVertexFormatUtil.FLOAT_XYZ_POS)
         .add("vColor", BlazeDhVertexFormatUtil.RGBA_FLOAT_COLOR)
         .build();
      pipelineBuilder.withVertexFormat(vertexFormat);
      pipelineBuilder.withVertexMode(RenderPipelineBuilderWrapper.EDhVertexMode.LINES);
      this.pipeline = pipelineBuilder.build();
   }

   private void createBuffers() {
      int usage = 40;
      int capacityBytes = 224000;
      this.batchVertexBuffer = GPU_DEVICE.createBuffer(() -> "distantHorizons:DebugWireframeVbo", usage, capacityBytes);
      usage = 1000 * INDICES_PER_BOX;
      int[] indices = new int[usage];

      for (int box = 0; box < 1000; box++) {
         int vertexOffset = box * 8;
         int indexOffset = box * INDICES_PER_BOX;

         for (int i = 0; i < INDICES_PER_BOX; i++) {
            indices[indexOffset + i] = BOX_OUTLINE_INDICES[i] + vertexOffset;
         }
      }

      ByteBuffer buffer = ByteBuffer.allocateDirect(indices.length * 4);
      buffer.order(ByteOrder.nativeOrder());
      buffer.asIntBuffer().put(indices);
      buffer.rewind();
      int usagex = 72;
      this.batchIndexBuffer = GPU_DEVICE.createBuffer(() -> "distantHorizons:DebugWireframeIbo", usagex, buffer.capacity());
      GpuBufferSlice bufferSlice = new GpuBufferSlice(this.batchIndexBuffer, 0L, buffer.capacity());
      COMMAND_ENCODER.writeToBuffer(bufferSlice, buffer);
   }

   @Override
   public void beginRenderBatch(DhApiRenderParam apiRenderParams) {
      RenderParam renderParams = (RenderParam)apiRenderParams;
      super.beginRenderBatch(renderParams);
      this.init(renderParams);
      this.batchVertexStagingBuffer.clear();
      this.batchedBoxCount = 0;
   }

   @Override
   public void renderBox(IDebugBox box) {
      if (box != null) {
         if (this.batchedBoxCount >= 1000) {
            this.flushBatchAndRender();
         }

         this.addBoxToBatch(box);
      }
   }

   private void addBoxToBatch(IDebugBox box) {
      DhApiVec3f minPos = box.getMinPos();
      DhApiVec3f maxPos = box.getMaxPos();
      Color color = box.getColor();
      float minX = minPos.x - this.camPosFloatThisFrame.x;
      float minY = minPos.y - this.camPosFloatThisFrame.y;
      float minZ = minPos.z - this.camPosFloatThisFrame.z;
      float sizeX = maxPos.x - minPos.x;
      float sizeY = maxPos.y - minPos.y;
      float sizeZ = maxPos.z - minPos.z;
      float r = color.getRed() / 255.0F;
      float g = color.getGreen() / 255.0F;
      float b = color.getBlue() / 255.0F;
      float a = color.getAlpha() / 255.0F;

      for (int i = 0; i < 8; i++) {
         float vertX = BOX_VERTICES[i * 3];
         float vertY = BOX_VERTICES[i * 3 + 1];
         float vertZ = BOX_VERTICES[i * 3 + 2];
         this.batchVertexStagingBuffer.putFloat(minX + vertX * sizeX);
         this.batchVertexStagingBuffer.putFloat(minY + vertY * sizeY);
         this.batchVertexStagingBuffer.putFloat(minZ + vertZ * sizeZ);
         this.batchVertexStagingBuffer.putFloat(r);
         this.batchVertexStagingBuffer.putFloat(g);
         this.batchVertexStagingBuffer.putFloat(b);
         this.batchVertexStagingBuffer.putFloat(a);
      }

      this.batchedBoxCount++;
   }

   private void flushBatchAndRender() {
      if (this.batchedBoxCount != 0) {
         this.batchVertexStagingBuffer.flip();
         int usedBytes = this.batchVertexStagingBuffer.remaining();
         GpuBufferSlice vertexSlice = new GpuBufferSlice(this.batchVertexBuffer, 0L, usedBytes);
         COMMAND_ENCODER.writeToBuffer(vertexSlice, this.batchVertexStagingBuffer);
         this.uniformBufferWrapper.putMat4f(this.dhMvmProjMatrixThisFrame).finishAndUpload();

         try (RenderPassWrapper renderPassWrapper = new RenderPassWrapper(
               this::getRenderPassName, BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper, BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper
            )) {
            renderPassWrapper.setUniform("uniformBlock", this.uniformBufferWrapper);
            renderPassWrapper.setPipeline(this.pipeline);
            renderPassWrapper.setIndexBuffer(this.batchIndexBuffer);
            renderPassWrapper.setVertexBuffer(this.batchVertexBuffer);
            renderPassWrapper.drawIndexed(this.batchedBoxCount * INDICES_PER_BOX);
         }

         this.batchVertexStagingBuffer.clear();
         this.batchedBoxCount = 0;
      }
   }

   private String getRenderPassName() {
      return "distantHorizons:DebugRenderer";
   }

   @Override
   public void endRenderBatch(DhApiRenderParam apiRenderParams) {
      this.flushBatchAndRender();
   }
}
