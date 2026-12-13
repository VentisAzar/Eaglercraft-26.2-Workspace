package com.seibel.distanthorizons.common.render.blaze.postProcessing;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiFarFadeRenderer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.common.render.blaze.BlazeDhMetaRenderer;
import com.seibel.distanthorizons.common.render.blaze.apply.BlazeDhCopyRenderer;
import com.seibel.distanthorizons.common.render.blaze.util.BlazePostProcessUtil;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPassWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPipelineBuilderWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureViewWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.uniform.BlazeUniformBufferWrapper;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftRenderWrapper;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.util.RenderUtil;

public class BlazeDhFarFadeRenderer implements IDhApiFarFadeRenderer {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   public static final BlazeDhFarFadeRenderer INSTANCE = new BlazeDhFarFadeRenderer();
   private RenderPipeline pipeline;
   private boolean init = false;
   private final BlazeUniformBufferWrapper fragUniformBufferWrapper = new BlazeUniformBufferWrapper("fragUniformBlock");
   private GpuBuffer vboGpuBuffer;
   private final BlazeTextureWrapper dhFadeColorTextureWrapper = BlazeTextureWrapper.createColor("dh_far_fade_color_texture");
   private final BlazeTextureWrapper dhFadeDepthTextureWrapper = BlazeTextureWrapper.createDepth("dh_far_fade_depth_texture");
   private final BlazeTextureViewWrapper mcColorTextureViewWrapper = new BlazeTextureViewWrapper();

   private BlazeDhFarFadeRenderer() {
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
         pipelineBuilder.withPolygonMode(RenderPipelineBuilderWrapper.EDhPolygonMode.FILL);
         pipelineBuilder.withName("far_fade");
         pipelineBuilder.withVertexShader("fade/blaze/vert");
         pipelineBuilder.withFragmentShader("fade/blaze/dh_fade");
         pipelineBuilder.withSampler("uMcColorTexture");
         pipelineBuilder.withSampler("uDhDepthTexture");
         pipelineBuilder.withSampler("uDhColorTexture");
         pipelineBuilder.withUniformBuffer("fragUniformBlock");
         pipelineBuilder.withVertexFormat(BlazePostProcessUtil.createVertexFormat());
         pipelineBuilder.withVertexMode(RenderPipelineBuilderWrapper.EDhVertexMode.TRIANGLE_FAN);
         this.pipeline = pipelineBuilder.build();
         this.vboGpuBuffer = BlazePostProcessUtil.createAndUploadScreenVertexData("DhFarFadeRenderer");
      }
   }

   @Override
   public void render(DhApiRenderParam renderParams) {
      this.tryInit();
      if (!BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper.isEmpty() && !BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper.isEmpty()) {
         float dhFarClipDistance = RenderUtil.getFarClipPlaneDistanceInBlocks();
         float fadeStartDistance = dhFarClipDistance * 0.5F;
         float fadeEndDistance = dhFarClipDistance * 0.9F;
         this.dhFadeColorTextureWrapper.tryCreateOrResizeToScreenSize();
         this.mcColorTextureViewWrapper.tryWrap(MinecraftRenderWrapper.INSTANCE.getRenderTarget().getColorTexture());
         this.dhFadeDepthTextureWrapper.tryCreateOrResizeToScreenSize();
         this.fragUniformBufferWrapper
            .putFloat(fadeStartDistance)
            .putFloat(fadeEndDistance)
            .putMat4f(renderParams.dhInverseMvmProjectionMatrix)
            .putInt(renderParams.renderDefinition.getDepthRange() == EDhApiDepthRange.ZERO_TO_POS_ONE ? 1 : 0)
            .finishAndUpload();
         this.renderFadeToTexture();
         BlazeDhCopyRenderer.INSTANCE.render(this.dhFadeColorTextureWrapper, BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper);
      }
   }

   private void renderFadeToTexture() {
      try (RenderPassWrapper renderPassWrapper = new RenderPassWrapper(this::getRenderPassName, this.dhFadeColorTextureWrapper, this.dhFadeDepthTextureWrapper)) {
         renderPassWrapper.bindTexture("uMcColorTexture", this.mcColorTextureViewWrapper);
         renderPassWrapper.bindTexture("uDhDepthTexture", BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper);
         renderPassWrapper.bindTexture("uDhColorTexture", BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper);
         renderPassWrapper.setUniform("fragUniformBlock", this.fragUniformBufferWrapper);
         renderPassWrapper.setVertexBuffer(this.vboGpuBuffer);
         renderPassWrapper.setPipeline(this.pipeline);
         renderPassWrapper.draw(4);
      }
   }

   private String getRenderPassName() {
      return "distantHorizons:DhFarFadeRenderer";
   }
}
