package com.seibel.distanthorizons.common.render.blaze.postProcessing;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiAntiAliasRenderer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.common.render.blaze.BlazeDhMetaRenderer;
import com.seibel.distanthorizons.common.render.blaze.util.BlazePostProcessUtil;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPassWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPipelineBuilderWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.uniform.BlazeUniformBufferWrapper;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.util.math.DhMat4f;
import com.seibel.distanthorizons.core.util.math.DhVec3d;

public class BlazeDhTaaRenderer implements IDhApiAntiAliasRenderer {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   public static final BlazeDhTaaRenderer INSTANCE = new BlazeDhTaaRenderer();
   private RenderPipeline pipeline;
   private boolean init = false;
   private final BlazeUniformBufferWrapper fragUniformBufferWrapper = new BlazeUniformBufferWrapper("dh_taa_frag_uniform");
   private GpuBuffer vboGpuBuffer;
   private final BlazeTextureWrapper colorTextureA = BlazeTextureWrapper.createColor("dh_taa_color_a");
   private final BlazeTextureWrapper colorTextureB = BlazeTextureWrapper.createColor("dh_taa_color_b");
   private boolean textureAIsHistory = true;
   private final BlazeTextureWrapper taaDepthTextureWrapper = BlazeTextureWrapper.createDepth("dh_taa_depth_texture");
   private final DhMat4f previousDhProjMvmMatrix = new DhMat4f();
   private final DhVec3d previousCameraPos = new DhVec3d(0.0, 0.0, 0.0);

   private BlazeDhTaaRenderer() {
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
         pipelineBuilder.withName("taa_render");
         pipelineBuilder.withVertexShader("antialias/blaze/vert");
         pipelineBuilder.withFragmentShader("antialias/blaze/taa");
         pipelineBuilder.withSampler("uCurrentColorSampler");
         pipelineBuilder.withSampler("uCurrentDepthSampler");
         pipelineBuilder.withSampler("uHistoryColorSampler");
         pipelineBuilder.withUniformBuffer("fragUniformBlock");
         pipelineBuilder.withVertexFormat(BlazePostProcessUtil.createVertexFormat());
         pipelineBuilder.withVertexMode(RenderPipelineBuilderWrapper.EDhVertexMode.TRIANGLE_FAN);
         this.pipeline = pipelineBuilder.build();
         this.vboGpuBuffer = BlazePostProcessUtil.createAndUploadScreenVertexData("DhTaa");
      }
   }

   @Override
   public void render(DhApiRenderParam apiRenderParams) {
      RenderParam renderParams = (RenderParam)apiRenderParams;
      this.tryInit();
      if (!BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper.isEmpty() && !BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper.isEmpty()) {
         this.colorTextureA.tryCreateOrResizeToScreenSize();
         this.colorTextureB.tryCreateOrResizeToScreenSize();
         this.taaDepthTextureWrapper.tryCreateOrResizeToScreenSize();
         BlazeTextureWrapper historyTexture;
         BlazeTextureWrapper outputTexture;
         if (this.textureAIsHistory) {
            historyTexture = this.colorTextureA;
            outputTexture = this.colorTextureB;
         } else {
            historyTexture = this.colorTextureB;
            outputTexture = this.colorTextureA;
         }

         DhMat4f dhProjectionInverse = new DhMat4f(renderParams.dhProjectionMatrix);
         dhProjectionInverse.invert();
         DhMat4f dhModelViewInverse = new DhMat4f(renderParams.dhModelViewMatrix);
         dhModelViewInverse.invert();
         double cameraOffsetX = renderParams.exactCameraPosition.x - this.previousCameraPos.x;
         double cameraOffsetY = renderParams.exactCameraPosition.y - this.previousCameraPos.y;
         double cameraOffsetZ = renderParams.exactCameraPosition.z - this.previousCameraPos.z;
         int outputCoverage = 0;
         this.fragUniformBufferWrapper
            .putMat4f(dhProjectionInverse)
            .putMat4f(dhModelViewInverse)
            .putMat4f(renderParams.dhInverseMvmProjectionMatrix)
            .putMat4f(this.previousDhProjMvmMatrix)
            .putFloat((float)cameraOffsetX)
            .putFloat((float)cameraOffsetY)
            .putFloat((float)cameraOffsetZ)
            .putFloat(BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper.getWidth())
            .putFloat(BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper.getHeight())
            .putInt(renderParams.renderDefinition.getDepthRange() == EDhApiDepthRange.ZERO_TO_POS_ONE ? 1 : 0)
            .putInt(renderParams.renderDefinition.getDepthDirection() == EDhApiDepthDirection.REVERSE_Z ? 1 : 0)
            .putInt(outputCoverage)
            .finishAndUpload();

         try (RenderPassWrapper renderPassWrapper = new RenderPassWrapper(this::getRenderPassName, outputTexture, this.taaDepthTextureWrapper)) {
            renderPassWrapper.bindTexture("uCurrentColorSampler", BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper);
            renderPassWrapper.bindTexture("uCurrentDepthSampler", BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper);
            renderPassWrapper.bindTexture("uHistoryColorSampler", historyTexture);
            renderPassWrapper.setUniform("fragUniformBlock", this.fragUniformBufferWrapper);
            renderPassWrapper.setVertexBuffer(this.vboGpuBuffer);
            renderPassWrapper.setPipeline(this.pipeline);
            renderPassWrapper.draw(4);
         }

         this.textureAIsHistory = !this.textureAIsHistory;
         this.previousDhProjMvmMatrix.set(renderParams.dhProjectionMatrix);
         this.previousDhProjMvmMatrix.multiply(renderParams.dhModelViewMatrix);
         this.previousCameraPos.set(renderParams.exactCameraPosition);
         BlazeDhSharpenRenderer.INSTANCE.render(outputTexture, renderParams);
      }
   }

   private String getRenderPassName() {
      return "distantHorizons:TaaRenderer";
   }
}
