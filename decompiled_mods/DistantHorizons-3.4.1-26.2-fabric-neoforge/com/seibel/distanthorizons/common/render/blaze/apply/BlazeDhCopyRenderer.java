package com.seibel.distanthorizons.common.render.blaze.apply;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.seibel.distanthorizons.common.render.blaze.util.BlazePostProcessUtil;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPassWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPipelineBuilderWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.IDhBlazeTexture;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;

public class BlazeDhCopyRenderer {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   public static final BlazeDhCopyRenderer INSTANCE = new BlazeDhCopyRenderer();
   private RenderPipeline pipeline;
   private boolean init = false;
   private GpuBuffer vboGpuBuffer;
   private BlazeTextureWrapper dummyDepthTextureWrapper;

   private BlazeDhCopyRenderer() {
   }

   private void tryInit() {
      if (!this.init) {
         this.init = true;
         this.dummyDepthTextureWrapper = BlazeTextureWrapper.createDepth("dh_copy_depth_texture");
         RenderPipelineBuilderWrapper pipelineBuilder = new RenderPipelineBuilderWrapper();
         pipelineBuilder.withFaceCulling(false);
         pipelineBuilder.withDepthWrite(false);
         pipelineBuilder.withDepthTest(RenderPipelineBuilderWrapper.EDhDepthTest.NONE);
         pipelineBuilder.withColorWrite(true);
         pipelineBuilder.withoutBlend();
         pipelineBuilder.withPolygonMode(RenderPipelineBuilderWrapper.EDhPolygonMode.FILL);
         pipelineBuilder.withName("copy");
         pipelineBuilder.withVertexShader("copy/blaze/vert");
         pipelineBuilder.withFragmentShader("copy/blaze/frag");
         pipelineBuilder.withSampler("uCopyTexture");
         pipelineBuilder.withVertexFormat(BlazePostProcessUtil.createVertexFormat());
         pipelineBuilder.withVertexMode(RenderPipelineBuilderWrapper.EDhVertexMode.TRIANGLE_FAN);
         this.pipeline = pipelineBuilder.build();
         this.vboGpuBuffer = BlazePostProcessUtil.createAndUploadScreenVertexData("CopyRenderer");
      }
   }

   public void render(IDhBlazeTexture sourceColorTextureWrapper, IDhBlazeTexture destinationColorTextureWrapper) {
      this.tryInit();
      this.dummyDepthTextureWrapper.tryCreateOrResizeToScreenSize();

      try (RenderPassWrapper renderPassWrapper = new RenderPassWrapper(this::getRenderPassName, destinationColorTextureWrapper, this.dummyDepthTextureWrapper)) {
         renderPassWrapper.bindTexture("uCopyTexture", sourceColorTextureWrapper);
         renderPassWrapper.setVertexBuffer(this.vboGpuBuffer);
         renderPassWrapper.setPipeline(this.pipeline);
         renderPassWrapper.draw(4);
      }
   }

   private String getRenderPassName() {
      return "distantHorizons:CopyRenderer";
   }
}
