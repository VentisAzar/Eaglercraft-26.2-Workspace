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
import com.seibel.distanthorizons.api.enums.rendering.EDhApiHeightFogMixMode;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiFogRenderer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiFogRenderParam;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.common.render.blaze.BlazeDhMetaRenderer;
import com.seibel.distanthorizons.common.render.blaze.apply.BlazeDhApplyRenderer;
import com.seibel.distanthorizons.common.render.blaze.util.BlazePostProcessUtil;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPassWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPipelineBuilderWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.uniform.BlazeUniformBufferWrapper;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.util.math.DhMat4f;
import java.awt.Color;

public class BlazeDhFogRenderer implements IDhApiFogRenderer {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   public static final BlazeDhFogRenderer INSTANCE = new BlazeDhFogRenderer();
   private BlazeDhApplyRenderer applyRenderer;
   private RenderPipeline pipeline;
   private boolean init = false;
   private final BlazeUniformBufferWrapper fragUniformBufferWrapper = new BlazeUniformBufferWrapper("dh_fog_frag_uniform");
   private GpuBuffer vboGpuBuffer;
   private final BlazeTextureWrapper fogColorTextureWrapper = BlazeTextureWrapper.createColor("dh_fog_color_texture");
   private final BlazeTextureWrapper fogDepthTextureWrapper = BlazeTextureWrapper.createDepth("dh_fog_depth_texture");

   private BlazeDhFogRenderer() {
   }

   private void tryInit() {
      if (!this.init) {
         this.init = true;
         BlendFunction blendFunc = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA, BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_ALPHA);
         this.applyRenderer = new BlazeDhApplyRenderer("fog_apply_to_dh", blendFunc, "apply/blaze/vert", "apply/blaze/frag");
         RenderPipelineBuilderWrapper pipelineBuilder = new RenderPipelineBuilderWrapper();
         pipelineBuilder.withFaceCulling(false);
         pipelineBuilder.withDepthWrite(false);
         pipelineBuilder.withDepthTest(RenderPipelineBuilderWrapper.EDhDepthTest.NONE);
         pipelineBuilder.withColorWrite(true);
         pipelineBuilder.withoutBlend();
         pipelineBuilder.withPolygonMode(RenderPipelineBuilderWrapper.EDhPolygonMode.FILL);
         pipelineBuilder.withName("fog_render");
         pipelineBuilder.withVertexShader("fog/blaze/vert");
         pipelineBuilder.withFragmentShader("fog/blaze/frag");
         pipelineBuilder.withSampler("uDhDepthTexture");
         pipelineBuilder.withUniformBuffer("fragUniformBlock");
         pipelineBuilder.withVertexFormat(BlazePostProcessUtil.createVertexFormat());
         pipelineBuilder.withVertexMode(RenderPipelineBuilderWrapper.EDhVertexMode.TRIANGLE_FAN);
         this.pipeline = pipelineBuilder.build();
         this.vboGpuBuffer = BlazePostProcessUtil.createAndUploadScreenVertexData("FogRenderer");
      }
   }

   @Override
   public void render(DhApiRenderParam apiRenderParams, DhApiFogRenderParam fogRenderParams) {
      RenderParam renderParams = (RenderParam)apiRenderParams;
      this.tryInit();
      if (!BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper.isEmpty() && !BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper.isEmpty()) {
         this.fogColorTextureWrapper.tryCreateOrResizeToScreenSize();
         this.fogDepthTextureWrapper.tryCreateOrResizeToScreenSize();
         int lodDrawDistance = Config.Client.Advanced.Graphics.Quality.lodChunkRenderDistanceRadius.get() * 16;
         DhMat4f inverseMvmProjMatrix = new DhMat4f(renderParams.dhMvmProjMatrix);
         inverseMvmProjMatrix.invert();
         EDhApiHeightFogMixMode heightFogMixingMode = fogRenderParams.getHeightFogMixingMode();
         boolean heightFogEnabled = heightFogMixingMode != EDhApiHeightFogMixMode.SPHERICAL && heightFogMixingMode != EDhApiHeightFogMixMode.CYLINDRICAL;
         boolean useSphericalFog = heightFogMixingMode == EDhApiHeightFogMixMode.SPHERICAL;
         Color fogColor = fogRenderParams.getFogColor();
         this.fragUniformBufferWrapper
            .putVec4f(fogColor.getRed() / 255.0F, fogColor.getGreen() / 255.0F, fogColor.getBlue() / 255.0F, fogColor.getAlpha() / 255.0F)
            .putFloat(1.0F / lodDrawDistance)
            .putFloat(1.0F / renderParams.clientLevelWrapper.getMaxHeight())
            .putInt(0)
            .putInt(fogRenderParams.getFarFogFalloff().value)
            .putFloat(fogRenderParams.getFarFogStartPercent())
            .putFloat(fogRenderParams.getFarFogEndPercent() - fogRenderParams.getFarFogStartPercent())
            .putFloat(fogRenderParams.getFarFogMinThickness())
            .putFloat(fogRenderParams.getFarFogMaxThickness() - fogRenderParams.getFarFogMinThickness())
            .putFloat(fogRenderParams.getFarFogDensity())
            .putFloat(fogRenderParams.getHeightFogStartPercent())
            .putFloat(fogRenderParams.getHeightFogEndPercent() - fogRenderParams.getHeightFogStartPercent())
            .putFloat(fogRenderParams.getHeightFogMinThickness())
            .putFloat(fogRenderParams.getHeightFogMaxThickness() - fogRenderParams.getHeightFogMinThickness())
            .putFloat(fogRenderParams.getHeightFogDensity())
            .putInt(heightFogEnabled ? 1 : 0)
            .putInt(fogRenderParams.getHeightFogFalloff().value)
            .putInt(fogRenderParams.getHeightFogDirection().basedOnCamera ? 1 : 0)
            .putFloat(fogRenderParams.getHeightFogBaseHeight())
            .putInt(fogRenderParams.getHeightFogDirection().fogAppliesUp ? 1 : 0)
            .putInt(fogRenderParams.getHeightFogDirection().fogAppliesDown ? 1 : 0)
            .putInt(useSphericalFog ? 1 : 0)
            .putInt(heightFogMixingMode.value)
            .putFloat((float)renderParams.exactCameraPosition.y)
            .putMat4f(inverseMvmProjMatrix)
            .putInt(renderParams.renderDefinition.getDepthDirection() == EDhApiDepthDirection.REVERSE_Z ? 1 : 0)
            .putInt(renderParams.renderDefinition.getDepthRange() == EDhApiDepthRange.ZERO_TO_POS_ONE ? 1 : 0)
            .finishAndUpload();
         this.renderFogToTexture();
         this.applyRenderer
            .render(
               renderParams,
               this.fogColorTextureWrapper.getTexture(),
               BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper.getTexture(),
               BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper.getTexture()
            );
      }
   }

   private void renderFogToTexture() {
      try (RenderPassWrapper renderPassWrapper = new RenderPassWrapper(this::getRenderPassName, this.fogColorTextureWrapper, this.fogDepthTextureWrapper)) {
         renderPassWrapper.bindTexture("uDhDepthTexture", BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper);
         renderPassWrapper.setUniform("fragUniformBlock", this.fragUniformBufferWrapper);
         renderPassWrapper.setVertexBuffer(this.vboGpuBuffer);
         renderPassWrapper.setPipeline(this.pipeline);
         renderPassWrapper.draw(4);
      }
   }

   private String getRenderPassName() {
      return "distantHorizons:FogRenderer";
   }
}
