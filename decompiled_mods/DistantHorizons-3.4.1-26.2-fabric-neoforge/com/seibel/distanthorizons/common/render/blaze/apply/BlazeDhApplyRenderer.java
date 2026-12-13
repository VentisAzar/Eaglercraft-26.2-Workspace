package com.seibel.distanthorizons.common.render.blaze.apply;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.common.render.blaze.util.BlazeDhVertexFormatUtil;
import com.seibel.distanthorizons.common.render.blaze.util.BlazePostProcessUtil;
import com.seibel.distanthorizons.common.render.blaze.wrappers.BlazeVertexFormatBuilder;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPassWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPipelineBuilderWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureViewWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.uniform.BlazeUniformBufferWrapper;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.coreapi.ModInfo;
import java.util.Arrays;
import org.jetbrains.annotations.Nullable;

public class BlazeDhApplyRenderer {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   private RenderPipeline pipeline;
   private final BlazeUniformBufferWrapper fragUniformBufferWrapper = new BlazeUniformBufferWrapper("baseFragUniformBlock");
   protected GpuBuffer vboGpuBuffer;
   protected final String name;
   protected final String identifierName;
   @Nullable
   private final BlendFunction blendFunction;
   private final String vertexShaderPath;
   private final String fragmentShaderPath;
   private final BlazeTextureViewWrapper sourceColorTextureViewWrapper = new BlazeTextureViewWrapper();
   private final BlazeTextureViewWrapper sourceDepthTextureViewWrapper = new BlazeTextureViewWrapper();
   private final BlazeTextureViewWrapper destinationColorTextureViewWrapper = new BlazeTextureViewWrapper();
   private final BlazeTextureWrapper dummyDepthTextureWrapper = BlazeTextureWrapper.createDepth("apply_dummy_depth");
   private final String[] uniformNames;
   private final BlazeUniformBufferWrapper[] uniformBufferWrappers;

   public String getIdentifierName() {
      return this.identifierName;
   }

   public BlazeDhApplyRenderer(String name, @Nullable BlendFunction blendFunction, String vertexShaderPath, String fragmentShaderPath) {
      this(name, blendFunction, vertexShaderPath, fragmentShaderPath, new String[0]);
   }

   public BlazeDhApplyRenderer(String name, @Nullable BlendFunction blendFunction, String vertexShaderPath, String fragmentShaderPath, String[] uniformNames) {
      this.name = name;
      this.identifierName = "distanthorizons:" + this.name;
      this.blendFunction = blendFunction;
      this.vertexShaderPath = vertexShaderPath;
      this.fragmentShaderPath = fragmentShaderPath;
      this.uniformNames = uniformNames;
      this.uniformBufferWrappers = new BlazeUniformBufferWrapper[this.uniformNames.length];
   }

   private void tryInit(GpuTexture sourceColorTexture, GpuTexture sourceDepthTexture, GpuTexture destinationColorTexture) {
      if (this.pipeline == null) {
         this.createPipeline();
         this.vboGpuBuffer = BlazePostProcessUtil.createAndUploadScreenVertexData(this.name);
      }

      this.sourceColorTextureViewWrapper.tryWrap(sourceColorTexture);
      this.sourceDepthTextureViewWrapper.tryWrap(sourceDepthTexture);
      this.destinationColorTextureViewWrapper.tryWrap(destinationColorTexture);
   }

   private void createPipeline() {
      RenderPipelineBuilderWrapper pipelineBuilder = new RenderPipelineBuilderWrapper();
      pipelineBuilder.withFaceCulling(false);
      pipelineBuilder.withDepthWrite(false);
      pipelineBuilder.withDepthTest(RenderPipelineBuilderWrapper.EDhDepthTest.NONE);
      pipelineBuilder.withColorWrite(true);
      if (this.blendFunction != null) {
         pipelineBuilder.withBlend(this.blendFunction);
      } else {
         pipelineBuilder.withoutBlend();
      }

      pipelineBuilder.withPolygonMode(RenderPipelineBuilderWrapper.EDhPolygonMode.FILL);
      pipelineBuilder.withName(this.name);
      pipelineBuilder.withVertexShader(this.vertexShaderPath);
      pipelineBuilder.withFragmentShader(this.fragmentShaderPath);

      for (int i = 0; i < this.uniformNames.length; i++) {
         String uniformName = this.uniformNames[i];
         pipelineBuilder.withUniformBuffer(uniformName);
      }

      pipelineBuilder.withUniformBuffer("baseFragUniformBlock");
      pipelineBuilder.withSampler("uSourceColorTexture");
      pipelineBuilder.withSampler("uSourceDepthTexture");
      VertexFormat vertexFormat = new BlazeVertexFormatBuilder().add("vPosition", BlazeDhVertexFormatUtil.SCREEN_POS).build();
      pipelineBuilder.withVertexFormat(vertexFormat);
      pipelineBuilder.withVertexMode(RenderPipelineBuilderWrapper.EDhVertexMode.TRIANGLE_FAN);
      this.pipeline = pipelineBuilder.build();
   }

   public void setUniform(String uniformName, BlazeUniformBufferWrapper uniformBufferWrapper) {
      for (int i = 0; i < this.uniformNames.length; i++) {
         String nameAtIndex = this.uniformNames[i];
         if (nameAtIndex.equals(uniformName)) {
            this.uniformBufferWrappers[i] = uniformBufferWrapper;
            break;
         }
      }
   }

   public void render(RenderParam renderParams, GpuTexture sourceColorTexture, GpuTexture sourceDepthTexture, GpuTexture destinationColorTexture) {
      this.tryInit(sourceColorTexture, sourceDepthTexture, destinationColorTexture);
      this.dummyDepthTextureWrapper.tryCreateOrResizeToScreenSize();
      this.fragUniformBufferWrapper.putInt(renderParams.renderDefinition.getDepthDirection() == EDhApiDepthDirection.REVERSE_Z ? 1 : 0).finishAndUpload();
      RenderPassWrapper renderPassWrapper = new RenderPassWrapper(
         this::getIdentifierName, this.destinationColorTextureViewWrapper, this.dummyDepthTextureWrapper
      );

      try {
         renderPassWrapper.bindTexture("uSourceColorTexture", this.sourceColorTextureViewWrapper);
         renderPassWrapper.bindTexture("uSourceDepthTexture", this.sourceDepthTextureViewWrapper);

         for (int i = 0; i < this.uniformNames.length; i++) {
            String uniformName = this.uniformNames[i];
            BlazeUniformBufferWrapper uniformBuffer = this.uniformBufferWrappers[i];
            if (uniformBuffer == null) {
               throw new IllegalStateException("Missing uniform [" + uniformName + "], please set the uniform before rendering.");
            }

            renderPassWrapper.setUniform(uniformName, uniformBuffer);
         }

         renderPassWrapper.setUniform("baseFragUniformBlock", this.fragUniformBufferWrapper);
         renderPassWrapper.setVertexBuffer(this.vboGpuBuffer);
         renderPassWrapper.setPipeline(this.pipeline);
         renderPassWrapper.draw(4);
      } catch (Throwable var10) {
         try {
            renderPassWrapper.close();
         } catch (Throwable var9) {
            var10.addSuppressed(var9);
         }

         throw var10;
      }

      renderPassWrapper.close();
      if (ModInfo.IS_DEV_BUILD) {
         Arrays.fill(this.uniformBufferWrappers, null);
      }
   }
}
