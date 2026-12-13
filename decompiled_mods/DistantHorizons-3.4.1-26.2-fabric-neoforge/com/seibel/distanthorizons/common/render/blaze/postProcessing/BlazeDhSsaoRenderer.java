package com.seibel.distanthorizons.common.render.blaze.postProcessing;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiSsaoRenderer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.common.render.blaze.BlazeDhMetaRenderer;
import com.seibel.distanthorizons.common.render.blaze.apply.BlazeDhApplyRenderer;
import com.seibel.distanthorizons.common.render.blaze.util.BlazePostProcessUtil;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPassWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPipelineBuilderWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.uniform.BlazeUniformBufferWrapper;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.util.RenderUtil;
import com.seibel.distanthorizons.core.util.math.DhMat4f;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;

public class BlazeDhSsaoRenderer implements IDhApiSsaoRenderer {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   public static final BlazeDhSsaoRenderer INSTANCE = new BlazeDhSsaoRenderer();
   private BlazeDhApplyRenderer applyRenderer;
   private RenderPipeline pipeline;
   private boolean init = false;
   private final BlazeUniformBufferWrapper fragUniformBufferWrapper = new BlazeUniformBufferWrapper("fragUniformBlock");
   private final BlazeUniformBufferWrapper applyFragUniformBufferWrapper = new BlazeUniformBufferWrapper("applyFragUniformBlock");
   private GpuBuffer vboGpuBuffer;
   private final BlazeTextureWrapper ssaoColorTextureWrapper = BlazeTextureWrapper.createColor("dh_ssao_color_texture");
   private final BlazeTextureWrapper ssaoDepthTextureWrapper = BlazeTextureWrapper.createDepth("dh_ssao_depth_texture");

   private BlazeDhSsaoRenderer() {
   }

   private void tryInit() {
      if (!this.init) {
         this.init = true;
         BlendFunction blendFunc = new BlendFunction(BlendFactor.ZERO, BlendFactor.SRC_ALPHA, BlendFactor.ZERO, BlendFactor.ONE);
         this.applyRenderer = new BlazeDhApplyRenderer(
            "ssao_apply_to_dh", blendFunc, "apply/blaze/vert", "ssao/blaze/apply", new String[]{"applyFragUniformBlock"}
         );
         RenderPipelineBuilderWrapper pipelineBuilder = new RenderPipelineBuilderWrapper();
         pipelineBuilder.withFaceCulling(false);
         pipelineBuilder.withDepthWrite(false);
         pipelineBuilder.withDepthTest(RenderPipelineBuilderWrapper.EDhDepthTest.NONE);
         pipelineBuilder.withColorWrite(true);
         pipelineBuilder.withoutBlend();
         pipelineBuilder.withPolygonMode(RenderPipelineBuilderWrapper.EDhPolygonMode.FILL);
         pipelineBuilder.withName("ssao_render");
         pipelineBuilder.withVertexShader("ssao/blaze/vert");
         pipelineBuilder.withFragmentShader("ssao/blaze/frag");
         pipelineBuilder.withSampler("uDhDepthTexture");
         pipelineBuilder.withUniformBuffer("fragUniformBlock");
         pipelineBuilder.withVertexFormat(BlazePostProcessUtil.createVertexFormat());
         pipelineBuilder.withVertexMode(RenderPipelineBuilderWrapper.EDhVertexMode.TRIANGLE_FAN);
         this.pipeline = pipelineBuilder.build();
         this.vboGpuBuffer = BlazePostProcessUtil.createAndUploadScreenVertexData("DhSsao");
      }
   }

   @Override
   public void render(DhApiRenderParam apiRenderParams) {
      RenderParam renderParams = (RenderParam)apiRenderParams;
      this.tryInit();
      if (!BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper.isEmpty() && !BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper.isEmpty()) {
         this.ssaoColorTextureWrapper.tryCreateOrResizeToScreenSize();
         this.ssaoDepthTextureWrapper.tryCreateOrResizeToScreenSize();
         DhMat4f projMatrix = new DhMat4f(renderParams.dhProjectionMatrix);
         DhMat4f invertedProjMatrix = new DhMat4f(renderParams.dhProjectionMatrix);
         invertedProjMatrix.invert();
         this.fragUniformBufferWrapper
            .putInt(6)
            .putFloat(4.0F)
            .putFloat(0.2F)
            .putFloat(0.25F)
            .putFloat(0.02F)
            .putFloat(1600.0F)
            .putMat4f(invertedProjMatrix)
            .putMat4f(projMatrix)
            .putInt(renderParams.renderDefinition.getDepthDirection() == EDhApiDepthDirection.REVERSE_Z ? 1 : 0)
            .putInt(renderParams.renderDefinition.getDepthRange() == EDhApiDepthRange.ZERO_TO_POS_ONE ? 1 : 0)
            .finishAndUpload();
         float viewWidth = MC_RENDER.getTargetFramebufferViewportWidth();
         float viewHeight = MC_RENDER.getTargetFramebufferViewportHeight();
         float nearClipPlane = RenderUtil.getNearClipPlaneInBlocks();
         float farClipPlane = RenderUtil.getFarClipPlaneDistanceInBlocks();
         this.applyFragUniformBufferWrapper
            .putVec2f(viewWidth, viewHeight)
            .putInt(2)
            .putFloat(nearClipPlane)
            .putFloat(farClipPlane)
            .putInt(renderParams.renderDefinition.getDepthDirection() == EDhApiDepthDirection.REVERSE_Z ? 1 : 0)
            .finishAndUpload();
         this.renderSsaoToTexture();
         this.applyRenderer.setUniform("applyFragUniformBlock", this.applyFragUniformBufferWrapper);
         this.applyRenderer
            .render(
               renderParams,
               this.ssaoColorTextureWrapper.getTexture(),
               BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper.getTexture(),
               BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper.getTexture()
            );
      }
   }

   private void renderSsaoToTexture() {
      try (RenderPassWrapper renderPassWrapper = new RenderPassWrapper(this::getRenderPassName, this.ssaoColorTextureWrapper, this.ssaoDepthTextureWrapper)) {
         renderPassWrapper.bindTexture("uDhDepthTexture", BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper);
         renderPassWrapper.setUniform("fragUniformBlock", this.fragUniformBufferWrapper);
         renderPassWrapper.setVertexBuffer(this.vboGpuBuffer);
         renderPassWrapper.setPipeline(this.pipeline);
         renderPassWrapper.draw(4);
      }
   }

   private String getRenderPassName() {
      return "distantHorizons:SsaoRenderer";
   }
}
