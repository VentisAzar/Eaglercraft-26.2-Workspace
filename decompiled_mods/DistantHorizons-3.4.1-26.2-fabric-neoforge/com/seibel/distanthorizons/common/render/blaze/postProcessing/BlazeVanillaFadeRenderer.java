package com.seibel.distanthorizons.common.render.blaze.postProcessing;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiVanillaFadeRenderer;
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
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.util.RenderUtil;
import com.seibel.distanthorizons.core.util.math.DhMat4f;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;

public class BlazeVanillaFadeRenderer implements IDhApiVanillaFadeRenderer {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   public static final BlazeVanillaFadeRenderer INSTANCE = new BlazeVanillaFadeRenderer();
   private RenderPipeline pipeline;
   private boolean init = false;
   private final BlazeUniformBufferWrapper fragUniformBufferWrapper = new BlazeUniformBufferWrapper("fragUniformBlock");
   private GpuBuffer vboGpuBuffer;
   public final BlazeTextureWrapper fadeColorTextureWrapper = BlazeTextureWrapper.createColor("DhVanillaFadeColorTexture");
   private final BlazeTextureWrapper fadeDepthTextureWrapper = BlazeTextureWrapper.createDepth("DhVanillaFadeDepthTexture");
   public final BlazeTextureViewWrapper mcDepthTextureWrapper = new BlazeTextureViewWrapper();
   public final BlazeTextureViewWrapper mcColorTextureWrapper = new BlazeTextureViewWrapper();

   private BlazeVanillaFadeRenderer() {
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
         pipelineBuilder.withName("vanilla_fade");
         pipelineBuilder.withVertexShader("fade/blaze/vert");
         pipelineBuilder.withFragmentShader("fade/blaze/vanilla_fade");
         pipelineBuilder.withSampler("uMcDepthTexture");
         pipelineBuilder.withSampler("uCombinedMcDhColorTexture");
         pipelineBuilder.withSampler("uDhDepthTexture");
         pipelineBuilder.withSampler("uDhColorTexture");
         pipelineBuilder.withUniformBuffer("fragUniformBlock");
         pipelineBuilder.withVertexFormat(BlazePostProcessUtil.createVertexFormat());
         pipelineBuilder.withVertexMode(RenderPipelineBuilderWrapper.EDhVertexMode.TRIANGLE_FAN);
         this.pipeline = pipelineBuilder.build();
         this.vboGpuBuffer = BlazePostProcessUtil.createAndUploadScreenVertexData("VanillaFadeRenderer");
      }
   }

   @Override
   public void render(DhApiRenderParam apiRenderParams) {
      RenderParam renderParams = (RenderParam)apiRenderParams;
      this.tryInit();
      if (!BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper.isEmpty() && !BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper.isEmpty()) {
         this.fadeColorTextureWrapper.tryCreateOrResizeToScreenSize();
         this.fadeDepthTextureWrapper.tryCreateOrResizeToScreenSize();
         this.mcDepthTextureWrapper.tryWrap(MinecraftRenderWrapper.INSTANCE.getRenderTarget().getDepthTexture());
         this.mcColorTextureWrapper.tryWrap(MinecraftRenderWrapper.INSTANCE.getRenderTarget().getColorTexture());
         float dhNearClipDistance = RenderUtil.getNearClipPlaneInBlocks();
         dhNearClipDistance += 16.0F;
         float fadeStartDistance = dhNearClipDistance * 1.5F;
         float fadeEndDistance = dhNearClipDistance * 1.9F;
         DhMat4f inverseMcModelViewProjectionMatrix = new DhMat4f(renderParams.mcProjectionMatrix);
         inverseMcModelViewProjectionMatrix.multiply(renderParams.mcModelViewMatrix);
         inverseMcModelViewProjectionMatrix.invert();
         DhMat4f inverseMcMvmProjMatrix = inverseMcModelViewProjectionMatrix;
         DhMat4f inverseDhModelViewProjectionMatrix = new DhMat4f(renderParams.dhProjectionMatrix);
         inverseDhModelViewProjectionMatrix.multiply(renderParams.dhModelViewMatrix);
         inverseDhModelViewProjectionMatrix.invert();
         DhMat4f inverseDhMvmProjMatrix = inverseDhModelViewProjectionMatrix;
         this.fragUniformBufferWrapper
            .putInt(Config.Client.Advanced.Debugging.lodOnlyMode.get() ? 1 : 0)
            .putFloat(fadeStartDistance)
            .putFloat(fadeEndDistance)
            .putFloat(renderParams.clientLevelWrapper.getMaxHeight())
            .putMat4f(inverseDhMvmProjMatrix)
            .putMat4f(inverseMcMvmProjMatrix)
            .putInt(MC_RENDER.getMcDepthDirection() == EDhApiDepthDirection.REVERSE_Z ? 1 : 0)
            .putInt(renderParams.renderDefinition.getDepthRange() == EDhApiDepthRange.ZERO_TO_POS_ONE ? 1 : 0)
            .finishAndUpload();
         this.renderFadeToTexture();
         BlazeDhCopyRenderer.INSTANCE.render(this.fadeColorTextureWrapper, this.mcColorTextureWrapper);
      }
   }

   private void renderFadeToTexture() {
      try (RenderPassWrapper renderPassWrapper = new RenderPassWrapper(this::getRenderPassName, this.fadeColorTextureWrapper, this.fadeDepthTextureWrapper)) {
         renderPassWrapper.bindTexture("uMcDepthTexture", this.mcDepthTextureWrapper);
         renderPassWrapper.bindTexture("uCombinedMcDhColorTexture", this.mcColorTextureWrapper);
         renderPassWrapper.bindTexture("uDhDepthTexture", BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper);
         renderPassWrapper.bindTexture("uDhColorTexture", BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper);
         renderPassWrapper.setUniform("fragUniformBlock", this.fragUniformBufferWrapper);
         renderPassWrapper.setVertexBuffer(this.vboGpuBuffer);
         renderPassWrapper.setPipeline(this.pipeline);
         renderPassWrapper.draw(4);
      }
   }

   private String getRenderPassName() {
      return "distantHorizons:VanillaFadeRenderer";
   }
}
