package com.seibel.distanthorizons.common.render.blaze;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainRenderPass;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiTerrainRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiTerrainBufferContainer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiVertexBufferWrapper;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeBufferRenderEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeRenderPassEvent;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.api.objects.math.DhApiVec3i;
import com.seibel.distanthorizons.api.objects.util.IDhApiReadOnlyList;
import com.seibel.distanthorizons.common.render.blaze.util.BlazeDhVertexFormatUtil;
import com.seibel.distanthorizons.common.render.blaze.wrappers.BlazeVertexFormatBuilder;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPassWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.RenderPipelineBuilderWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.buffer.BlazeVertexBufferWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeBlockTextureAtlas;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureViewWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.uniform.BlazeLodUniformBufferWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.uniform.BlazeUniformBufferWrapper;
import com.seibel.distanthorizons.common.wrappers.misc.LightMapWrapper;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.DhApiRenderProxy;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.util.RenderUtil;
import com.seibel.distanthorizons.core.util.math.DhVec3d;
import com.seibel.distanthorizons.core.util.math.DhVec3f;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IProfilerWrapper;
import com.seibel.distanthorizons.coreapi.DependencyInjection.ApiEventInjector;

public class BlazeDhTerrainRenderer implements IDhApiTerrainRenderer {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   public static final BlazeDhTerrainRenderer INSTANCE = new BlazeDhTerrainRenderer();
   private static final DhVec3f MODEL_POS = new DhVec3f();
   private static final DhApiBeforeBufferRenderEvent.EventParam BEFORE_BUFFER_RENDER_EVENT_PARAM = new DhApiBeforeBufferRenderEvent.EventParam();
   private RenderPipeline opaquePipeline;
   private RenderPipeline transparentPipeline;
   private AbstractDhApiRenderDefinition currentRenderDef = null;
   private final BlazeUniformBufferWrapper fragUniformBufferWrapper = new BlazeUniformBufferWrapper("fragUniformBlock");
   private final BlazeUniformBufferWrapper vertSharedUniformBufferWrapper = new BlazeUniformBufferWrapper("vertSharedUniformBlock");
   private int frameIndexMod8 = 0;

   private BlazeDhTerrainRenderer() {
   }

   private void tryInit(RenderParam renderEventParam) {
      if (this.currentRenderDef == null || !this.currentRenderDef.equals(renderEventParam.renderDefinition)) {
         this.currentRenderDef = renderEventParam.renderDefinition;
         RenderPipelineBuilderWrapper opaquePipelineBuilder = new RenderPipelineBuilderWrapper();
         RenderPipelineBuilderWrapper translucentPipelineBuilder = new RenderPipelineBuilderWrapper();

         for (int i = 0; i < 2; i++) {
            RenderPipelineBuilderWrapper pipelineBuilder = i == 0 ? opaquePipelineBuilder : translucentPipelineBuilder;
            pipelineBuilder.withFaceCulling(true);
            pipelineBuilder.withDepthWrite(true);
            if (this.currentRenderDef.getDepthDirection() == EDhApiDepthDirection.FORWARD_Z) {
               pipelineBuilder.withDepthTest(RenderPipelineBuilderWrapper.EDhDepthTest.LESS);
            } else {
               pipelineBuilder.withDepthTest(RenderPipelineBuilderWrapper.EDhDepthTest.GREATER);
            }

            pipelineBuilder.withColorWrite(true);
            pipelineBuilder.withPolygonMode(RenderPipelineBuilderWrapper.EDhPolygonMode.FILL);
            pipelineBuilder.withSampler("uLightMap");
            pipelineBuilder.withSampler("uBlockAtlas");
            pipelineBuilder.withVertexShader("terrain/blaze/vert");
            pipelineBuilder.withFragmentShader("terrain/blaze/frag");
            pipelineBuilder.withUniformBuffer("vertUniqueUniformBlock");
            pipelineBuilder.withUniformBuffer("vertSharedUniformBlock");
            pipelineBuilder.withUniformBuffer("fragUniformBlock");
            VertexFormat vertexFormat = new BlazeVertexFormatBuilder()
               .add("vPositionAndMeta", BlazeDhVertexFormatUtil.SHORT_XYZ_POS_AND_W_META)
               .add("vColor", BlazeDhVertexFormatUtil.RGBA_UBYTE_COLOR)
               .add("materialNormalTile", BlazeDhVertexFormatUtil.MATERIAL_NORMAL_TILE)
               .add("offsetData", BlazeDhVertexFormatUtil.OFFSET_DATA)
               .add("uvNormal", BlazeDhVertexFormatUtil.UV_NORMAL)
               .build();
            pipelineBuilder.withVertexFormat(vertexFormat);
            pipelineBuilder.withVertexMode(RenderPipelineBuilderWrapper.EDhVertexMode.TRIANGLES);
         }

         opaquePipelineBuilder.withName("opaque_terrain");
         opaquePipelineBuilder.withoutBlend();
         this.opaquePipeline = opaquePipelineBuilder.build();
         translucentPipelineBuilder.withName("transparent_terrain");
         translucentPipelineBuilder.withBlend(BlendFunction.TRANSLUCENT);
         this.transparentPipeline = translucentPipelineBuilder.build();
      }
   }

   @Override
   public void render(
      DhApiRenderParam apiRenderEventParam, EDhApiTerrainRenderPass renderPass, IDhApiReadOnlyList<? extends IDhApiTerrainBufferContainer> bufferContainers
   ) {
      RenderParam renderEventParam = (RenderParam)apiRenderEventParam;
      IProfilerWrapper profiler = renderEventParam.profiler;
      boolean opaquePass = renderPass != EDhApiTerrainRenderPass.TRANSPARENT;
      this.tryInit(renderEventParam);
      if (Config.Client.Advanced.Graphics.enableAntiAliasing.get()) {
         if (renderPass == EDhApiTerrainRenderPass.OPAQUE) {
            this.frameIndexMod8++;
            this.frameIndexMod8 %= 8;
         }
      } else {
         this.frameIndexMod8 = -1;
      }

      try (IProfilerWrapper.IProfileBlock terrain_profile = renderEventParam.profiler.push("terrain render")) {
         profiler.popPush("vert unique uniforms");

         for (int lodIndex = 0; lodIndex < bufferContainers.size(); lodIndex++) {
            IDhApiTerrainBufferContainer bufferContainer = bufferContainers.get(lodIndex);
            bufferContainer.getUniformContainer().tryUpload(bufferContainer);
         }

         profiler.popPush("vert share uniforms");
         float earthCurveRatio = Config.Client.Advanced.Graphics.Experimental.earthCurveRatio.get().intValue();
         if (!(earthCurveRatio < -1.0F) && !(earthCurveRatio > 1.0F)) {
            earthCurveRatio = 0.0F;
         } else {
            earthCurveRatio = 6371000.0F / earthCurveRatio;
         }

         int i = Config.Client.Advanced.Debugging.enableWhiteWorld.get() ? 1 : 0;
         int camFloorX = (int)Math.floor(renderEventParam.exactCameraPosition.x);
         int camFloorY = (int)Math.floor(renderEventParam.exactCameraPosition.y);
         int camFloorZ = (int)Math.floor(renderEventParam.exactCameraPosition.z);
         this.vertSharedUniformBufferWrapper
            .putInt(i)
            .putFloat(renderEventParam.worldYOffset)
            .putFloat(0.01F)
            .putFloat(earthCurveRatio)
            .putFloat(this.frameIndexMod8)
            .putFloat(BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper.getWidth())
            .putFloat(BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper.getHeight())
            .putVec3i(camFloorX, camFloorY, camFloorZ)
            .putVec3f(
               (float)(renderEventParam.exactCameraPosition.x - camFloorX),
               (float)(renderEventParam.exactCameraPosition.y - camFloorY),
               (float)(renderEventParam.exactCameraPosition.z - camFloorZ)
            )
            .putMat4f(renderEventParam.dhMvmProjMatrix)
            .finishAndUpload();
         profiler.popPush("set frag uniforms");
         earthCurveRatio = RenderUtil.getNearClipPlaneInBlocks();
         if (!Config.Client.Advanced.Debugging.lodOnlyMode.get()) {
            earthCurveRatio += 16.0F;
         }

         this.fragUniformBufferWrapper
            .putFloat(earthCurveRatio)
            .putFloat(Config.Client.Advanced.Graphics.NoiseTexture.noiseIntensity.get())
            .putInt(Config.Client.Advanced.Graphics.NoiseTexture.noiseSteps.get())
            .putInt(Config.Client.Advanced.Graphics.NoiseTexture.noiseDropoff.get())
            .putInt(Config.Client.Advanced.Graphics.Quality.ditherDhFade.get() ? 1 : 0)
            .putInt(Config.Client.Advanced.Graphics.NoiseTexture.enableNoiseTexture.get() ? 1 : 0)
            .finishAndUpload();
         profiler.popPush("rendering");
         ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeRenderPassEvent.class, renderEventParam.apiCopy);

         try (RenderPassWrapper renderPassWrapper = new RenderPassWrapper(
               this::getRenderPassName, BlazeDhMetaRenderer.INSTANCE.dhColorTextureWrapper, BlazeDhMetaRenderer.INSTANCE.dhDepthTextureWrapper
            )) {
            LightMapWrapper lightMapWrapper = (LightMapWrapper)renderEventParam.lightmap;
            BlazeTextureViewWrapper lightmapTextureViewWrapper = lightMapWrapper.getTextureViewWrapper();
            renderPassWrapper.bindTexture("uLightMap", lightmapTextureViewWrapper);
            BlazeTextureWrapper blockTextureAtlas = BlazeBlockTextureAtlas.INSTANCE.getTextureWrapper();
            renderPassWrapper.bindTexture("uBlockAtlas", blockTextureAtlas);
            DhApiRenderProxy.activeBlazeDhBlockRatioAtlasTextureWrapper = blockTextureAtlas;
            renderPassWrapper.setPipeline(opaquePass ? this.opaquePipeline : this.transparentPipeline);
            renderPassWrapper.setUniform("fragUniformBlock", this.fragUniformBufferWrapper);
            renderPassWrapper.setUniform("vertSharedUniformBlock", this.vertSharedUniformBufferWrapper);

            for (int lodIndex = 0; lodIndex < bufferContainers.size(); lodIndex++) {
               int containerIndex = opaquePass ? lodIndex : bufferContainers.size() - 1 - lodIndex;
               IDhApiTerrainBufferContainer apiBufferContainer = bufferContainers.get(containerIndex);
               BlazeLodUniformBufferWrapper uniformWrapper = (BlazeLodUniformBufferWrapper)apiBufferContainer.getUniformContainer();
               boolean columnBuilderDebugEnabled = Config.Client.Advanced.Debugging.ColumnBuilderDebugging.columnBuilderDebugEnable.get();
               if (columnBuilderDebugEnabled) {
                  if (apiBufferContainer.getDetailLevel() != Config.Client.Advanced.Debugging.ColumnBuilderDebugging.columnBuilderDebugDetailLevel.get()
                     || apiBufferContainer.getLodPosX() != Config.Client.Advanced.Debugging.ColumnBuilderDebugging.columnBuilderDebugXPos.get()
                     || apiBufferContainer.getLodPosZ() != Config.Client.Advanced.Debugging.ColumnBuilderDebugging.columnBuilderDebugZPos.get()) {
                     continue;
                  }

                  boolean bufferWrapperList = false;
               }

               renderPassWrapper.setUniform("vertUniqueUniformBlock", uniformWrapper);
               IDhApiVertexBufferWrapper[] bufferWrapperList;
               if (!opaquePass) {
                  bufferWrapperList = apiBufferContainer.getVboTransparentWrappers();
               } else {
                  bufferWrapperList = renderPass == EDhApiTerrainRenderPass.OPAQUE_WITHOUT_SSAO
                     ? apiBufferContainer.getVboWithoutSsaoWrappers()
                     : apiBufferContainer.getVboOpaqueWrappers();
               }

               for (int ix = 0; ix < bufferWrapperList.length; ix++) {
                  BlazeVertexBufferWrapper bufferWrapper = (BlazeVertexBufferWrapper)bufferWrapperList[ix];
                  if (bufferWrapper != null && bufferWrapper.uploaded && bufferWrapper.vertexCount != 0) {
                     DhApiVec3i minCornerBlockPos = apiBufferContainer.getMinCornerBlockPos();
                     DhVec3d camPos = renderEventParam.exactCameraPosition;
                     MODEL_POS.set((float)(minCornerBlockPos.x - camPos.x), (float)(minCornerBlockPos.y - camPos.y), (float)(minCornerBlockPos.z - camPos.z));
                     BEFORE_BUFFER_RENDER_EVENT_PARAM.update(renderEventParam, MODEL_POS);
                     ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeBufferRenderEvent.class, BEFORE_BUFFER_RENDER_EVENT_PARAM);
                     BEFORE_BUFFER_RENDER_EVENT_PARAM.clearLevelReferences();
                     renderPassWrapper.setIndexBuffer(bufferWrapper.getIndexGpuBuffer());
                     renderPassWrapper.setVertexBuffer(bufferWrapper.vertexGpuBuffer);
                     if (!bufferWrapper.vertexGpuBuffer.isClosed()) {
                        renderPassWrapper.drawIndexed(bufferWrapper.indexCount);
                     }
                  }
               }
            }
         }
      }
   }

   private String getIndexBufferName() {
      return "distantHorizons:LodIndexBuffer";
   }

   private String getRenderPassName() {
      return "distantHorizons:TerrainRenderer";
   }
}
