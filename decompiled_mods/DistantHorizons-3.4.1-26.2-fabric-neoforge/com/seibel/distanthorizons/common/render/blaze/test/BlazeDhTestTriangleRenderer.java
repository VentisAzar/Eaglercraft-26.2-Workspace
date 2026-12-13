package com.seibel.distanthorizons.common.render.blaze.test;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiTestTriangleRenderer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.common.render.blaze.util.BlazeDhVertexFormatUtil;
import com.seibel.distanthorizons.common.render.blaze.wrappers.BlazeVertexFormatBuilder;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPassWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPipelineBuilderWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureViewWrapper;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftRenderWrapper;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class BlazeDhTestTriangleRenderer implements IDhApiTestTriangleRenderer {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   public static final BlazeDhTestTriangleRenderer INSTANCE = new BlazeDhTestTriangleRenderer();
   private RenderPipeline pipeline;
   private boolean init = false;
   public final BlazeTextureViewWrapper mcColorTextureViewWrapper = new BlazeTextureViewWrapper();
   public final BlazeTextureViewWrapper mcDepthTextureViewWrapper = new BlazeTextureViewWrapper();
   private GpuBuffer vboGpuBuffer;

   private BlazeDhTestTriangleRenderer() {
   }

   private void tryInit() {
      if (!this.init) {
         this.init = true;
         RenderPipelineBuilderWrapper pipelineBuilder = new RenderPipelineBuilderWrapper();
         pipelineBuilder.withFaceCulling(false);
         pipelineBuilder.withDepthWrite(false);
         pipelineBuilder.withDepthTest(RenderPipelineBuilderWrapper.EDhDepthTest.NONE);
         pipelineBuilder.withColorWrite(true);
         pipelineBuilder.withoutBlend();
         pipelineBuilder.withName("triangle_test");
         pipelineBuilder.withVertexShader("test/blaze/vert");
         pipelineBuilder.withFragmentShader("test/blaze/frag");
         VertexFormat vertexFormat = new BlazeVertexFormatBuilder()
            .add("vPosition", BlazeDhVertexFormatUtil.SCREEN_POS)
            .add("vColor", BlazeDhVertexFormatUtil.RGBA_FLOAT_COLOR)
            .build();
         pipelineBuilder.withVertexFormat(vertexFormat);
         pipelineBuilder.withVertexMode(RenderPipelineBuilderWrapper.EDhVertexMode.TRIANGLES);
         this.pipeline = pipelineBuilder.build();
         this.uploadVertexData();
      }
   }

   private void uploadVertexData() {
      float[] vertices = new float[]{-0.5F, -0.5F, 1.0F, 0.0F, 0.0F, 1.0F, 0.5F, -0.5F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.5F, 0.0F, 0.0F, 1.0F, 1.0F};
      int usage = 40;
      int size = vertices.length * 4;
      this.vboGpuBuffer = GPU_DEVICE.createBuffer(this::getRenderPassName, usage, size);
      int offset = 0;
      int length = vertices.length * 4;
      GpuBufferSlice bufferSlice = new GpuBufferSlice(this.vboGpuBuffer, offset, length);
      ByteBuffer byteBuffer = ByteBuffer.allocateDirect(vertices.length * 4);
      byteBuffer.order(ByteOrder.nativeOrder());
      byteBuffer.asFloatBuffer().put(vertices);
      byteBuffer.rewind();
      COMMAND_ENCODER.writeToBuffer(bufferSlice, byteBuffer);
   }

   @Override
   public void render(DhApiRenderParam apiRenderParams) {
      this.tryInit();
      this.mcColorTextureViewWrapper.tryWrap(MinecraftRenderWrapper.INSTANCE.getRenderTarget().getColorTexture());
      this.mcDepthTextureViewWrapper.tryWrap(MinecraftRenderWrapper.INSTANCE.getRenderTarget().getDepthTexture());

      try (RenderPassWrapper renderPassWrapper = new RenderPassWrapper(this::getRenderPassName, this.mcColorTextureViewWrapper, this.mcDepthTextureViewWrapper)) {
         renderPassWrapper.setVertexBuffer(this.vboGpuBuffer);
         renderPassWrapper.setPipeline(this.pipeline);
         renderPassWrapper.draw(3);
      }
   }

   private String getRenderPassName() {
      return "distantHorizons:DhTestRenderer";
   }
}
