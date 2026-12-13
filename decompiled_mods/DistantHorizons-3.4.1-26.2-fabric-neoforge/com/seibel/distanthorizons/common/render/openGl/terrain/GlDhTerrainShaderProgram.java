package com.seibel.distanthorizons.common.render.openGl.terrain;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainRenderPass;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainVertexFormat;
import com.seibel.distanthorizons.api.interfaces.override.rendering.IDhApiShaderProgram;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiTerrainBufferContainer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiVertexBufferWrapper;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeBufferRenderEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeRenderPassEvent;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.api.objects.math.DhApiVec3f;
import com.seibel.distanthorizons.api.objects.math.DhApiVec3i;
import com.seibel.distanthorizons.api.objects.util.IDhApiReadOnlyList;
import com.seibel.distanthorizons.common.render.openGl.GlDhMetaRenderer;
import com.seibel.distanthorizons.common.render.openGl.glObject.GLProxy;
import com.seibel.distanthorizons.common.render.openGl.glObject.buffer.GLVertexBuffer;
import com.seibel.distanthorizons.common.render.openGl.glObject.shader.GlShaderProgram;
import com.seibel.distanthorizons.common.render.openGl.glObject.vertexAttribute.GlAbstractVertexAttribute;
import com.seibel.distanthorizons.common.render.openGl.glObject.vertexAttribute.GlVertexAttributePostGL43;
import com.seibel.distanthorizons.common.render.openGl.glObject.vertexAttribute.GlVertexAttributePreGL43;
import com.seibel.distanthorizons.common.render.openGl.glObject.vertexAttribute.GlVertexPointer;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.util.RenderUtil;
import com.seibel.distanthorizons.core.util.math.DhMat4f;
import com.seibel.distanthorizons.core.util.math.DhVec3d;
import com.seibel.distanthorizons.core.util.math.DhVec3f;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IIrisAccessor;
import com.seibel.distanthorizons.coreapi.DependencyInjection.ApiEventInjector;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;

public class GlDhTerrainShaderProgram extends GlShaderProgram implements IDhApiShaderProgram {
   public static final DhLogger LOGGER = new DhLoggerBuilder().fileLevelConfig(Config.Common.Logging.logRendererEventToFile).build();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   private static final IIrisAccessor IRIS_ACCESSOR = ModAccessorInjector.INSTANCE.get(IIrisAccessor.class);
   private static final DhVec3f MODEL_POS = new DhVec3f();
   private static final DhApiBeforeBufferRenderEvent.EventParam BEFORE_BUFFER_RENDER_EVENT_PARAM = new DhApiBeforeBufferRenderEvent.EventParam();
   private boolean init = false;
   private GlAbstractVertexAttribute noOffsetVao;
   private GlAbstractVertexAttribute offsetVao;
   private EDhApiTerrainVertexFormat vertexFormat = EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE;
   private int frameIndexMod8 = 0;
   public int uCombinedMatrix = -1;
   public int uModelOffset = -1;
   public int uWorldYOffset = -1;
   public int uMircoOffset = -1;
   public int uEarthRadius = -1;
   public int uFrameMod8 = -1;
   public int uViewWidth = -1;
   public int uViewHeight = -1;
   public int uLightMap = -1;
   public int uBlockAtlas = -1;
   public int uClipDistance = -1;
   public int uDitherDhRendering = -1;
   public int uNoiseEnabled = -1;
   public int uNoiseSteps = -1;
   public int uNoiseIntensity = -1;
   public int uNoiseDropoff = -1;
   public int uIsWhiteWorld = -1;
   public int uHasOffsetData = -1;

   public GlDhTerrainShaderProgram() {
      super(
         "assets/distanthorizons/shaders/terrain/gl/vert.vert",
         "assets/distanthorizons/shaders/terrain/gl/frag.frag",
         new String[]{"vPosition", "color", "irisData", "offsetData", "uvNormal"}
      );
   }

   public void tryInit() {
      if (!this.init) {
         this.uCombinedMatrix = this.getUniformLocation("uCombinedMatrix");
         this.uModelOffset = this.getUniformLocation("uModelOffset");
         this.uWorldYOffset = this.getUniformLocation("uWorldYOffset");
         this.uDitherDhRendering = this.getUniformLocation("uDitherDhRendering");
         this.uMircoOffset = this.getUniformLocation("uMircoOffset");
         this.uEarthRadius = this.getUniformLocation("uEarthRadius");
         this.uFrameMod8 = this.getUniformLocation("uFrameMod8");
         this.uViewWidth = this.getUniformLocation("uViewWidth");
         this.uViewHeight = this.getUniformLocation("uViewHeight");
         this.uLightMap = this.getUniformLocation("uLightMap");
         this.uBlockAtlas = this.getUniformLocation("uBlockAtlas");
         this.uClipDistance = this.getUniformLocation("uClipDistance");
         this.uNoiseEnabled = this.getUniformLocation("uNoiseEnabled");
         this.uNoiseSteps = this.getUniformLocation("uNoiseSteps");
         this.uNoiseIntensity = this.getUniformLocation("uNoiseIntensity");
         this.uNoiseDropoff = this.getUniformLocation("uNoiseDropoff");
         this.uIsWhiteWorld = this.getUniformLocation("uIsWhiteWorld");
         this.uHasOffsetData = this.getUniformLocation("uHasOffsetData");
         this.noOffsetVao = createVao(EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE);
         this.offsetVao = createVao(EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE_OFFSET);
         this.init = true;
      }
   }

   private static GlAbstractVertexAttribute createVao(EDhApiTerrainVertexFormat vertexFormat) {
      GlAbstractVertexAttribute vao = GLProxy.getInstance().vertexAttributeBufferBindingSupported
         ? new GlVertexAttributePostGL43()
         : new GlVertexAttributePreGL43();
      vao.bind();
      vao.setVertexAttribute(0, 0, GlVertexPointer.addUnsignedShortsPointer(4, false, true));
      vao.setVertexAttribute(0, 1, GlVertexPointer.addUnsignedBytesPointer(4, true, false));
      vao.setVertexAttribute(0, 2, GlVertexPointer.addUnsignedBytesPointer(4, true, true));
      if (vertexFormat == EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE_OFFSET) {
         vao.setVertexAttribute(0, 3, GlVertexPointer.addUnsignedBytesPointer(4, false, true));
         vao.setVertexAttribute(0, 4, GlVertexPointer.addUnsignedBytesPointer(4, false, true));
      }

      try {
         vao.completeAndCheck(vertexFormat.bytesPerVertex);
      } catch (RuntimeException e) {
         System.out.println(vertexFormat);
         throw e;
      }

      vao.unbind();
      return vao;
   }

   private GlAbstractVertexAttribute getVao() {
      return this.vertexFormat == EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE_OFFSET ? this.offsetVao : this.noOffsetVao;
   }

   @Override
   public void bind() {
      this.tryInit();
      super.bind();
      this.getVao().bind();
   }

   @Override
   public void unbind() {
      super.unbind();
      this.getVao().unbind();
   }

   @Override
   public void free() {
      this.noOffsetVao.free();
      this.offsetVao.free();
      super.free();
   }

   @Override
   public void bindVertexBuffer(int vbo) {
      this.getVao().bindBufferToAllBindingPoints(vbo);
   }

   @Override
   public void fillUniformData(DhApiRenderParam renderParameters) {
      this.vertexFormat = renderParameters.renderDefinition.getTerrainVertexFormat();
      DhMat4f combinedMatrix = new DhMat4f(renderParameters.dhProjectionMatrix);
      combinedMatrix.multiply(renderParameters.dhModelViewMatrix);
      super.bind();
      this.setUniform(this.uCombinedMatrix, combinedMatrix);
      this.setUniform(this.uMircoOffset, (float)0.01F);
      this.setUniform(this.uLightMap, 0);
      boolean texturedLodsEnabled = Config.Client.Advanced.Graphics.Texture.enableTexturedLods.get();
      if (texturedLodsEnabled) {
         this.setUniform(this.uBlockAtlas, 1);
      }

      this.setUniform(this.uWorldYOffset, (float)renderParameters.worldYOffset);
      this.setUniform(this.uDitherDhRendering, Config.Client.Advanced.Graphics.Quality.ditherDhFade.get());
      float curveRatio = Config.Client.Advanced.Graphics.Experimental.earthCurveRatio.get().intValue();
      if (!(curveRatio < -1.0F) && !(curveRatio > 1.0F)) {
         curveRatio = 0.0F;
      } else {
         curveRatio = 6371000.0F / curveRatio;
      }

      this.setUniform(this.uEarthRadius, (float)curveRatio);
      if (!Config.Client.Advanced.Graphics.enableAntiAliasing.get() || IRIS_ACCESSOR != null && IRIS_ACCESSOR.isShaderPackInUse()) {
         this.frameIndexMod8 = -1;
      } else {
         this.frameIndexMod8++;
         this.frameIndexMod8 %= 8;
      }

      this.setUniform(this.uFrameMod8, (float)this.frameIndexMod8);
      int width = MC_RENDER.getTargetFramebufferViewportWidth();
      int height = MC_RENDER.getTargetFramebufferViewportHeight();
      this.setUniform(this.uViewWidth, (float)width);
      this.setUniform(this.uViewHeight, (float)height);
      this.setUniform(this.uNoiseEnabled, Config.Client.Advanced.Graphics.NoiseTexture.enableNoiseTexture.get());
      this.setUniform(this.uNoiseSteps, Config.Client.Advanced.Graphics.NoiseTexture.noiseSteps.get());
      this.setUniform(this.uNoiseIntensity, (float)Config.Client.Advanced.Graphics.NoiseTexture.noiseIntensity.get());
      this.setUniform(this.uNoiseDropoff, Config.Client.Advanced.Graphics.NoiseTexture.noiseDropoff.get());
      this.setUniform(this.uIsWhiteWorld, Config.Client.Advanced.Debugging.enableWhiteWorld.get());
      this.setUniform(this.uHasOffsetData, this.vertexFormat == EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE_OFFSET);
      float dhNearClipDistance = RenderUtil.getNearClipPlaneInBlocks();
      if (!Config.Client.Advanced.Debugging.lodOnlyMode.get()) {
         dhNearClipDistance += 16.0F;
      }

      this.setUniform(this.uClipDistance, (float)dhNearClipDistance);
   }

   @Override
   public void setModelOffsetPos(DhApiVec3f modelOffsetPos) {
      this.setUniform(this.uModelOffset, new DhVec3f(modelOffsetPos));
   }

   @Override
   public int getId() {
      return this.id;
   }

   @Override
   public boolean overrideThisFrame() {
      return true;
   }

   public void render(
      RenderParam renderEventParam, EDhApiTerrainRenderPass renderPass, IDhApiReadOnlyList<? extends IDhApiTerrainBufferContainer> bufferContainers
   ) {
      boolean opaquePass = renderPass != EDhApiTerrainRenderPass.TRANSPARENT;
      boolean renderWireframe = Config.Client.Advanced.Debugging.renderWireframe.get();
      if (renderWireframe) {
         LWJGLServiceProvider.LWJGL.glPolygonMode(1032, 6913);
         GLMC.disableFaceCulling();
      } else {
         LWJGLServiceProvider.LWJGL.glPolygonMode(1032, 6914);
         GLMC.enableFaceCulling();
      }

      if (!opaquePass) {
         GLMC.enableBlend();
         GLMC.enableDepthTest();
         LWJGLServiceProvider.LWJGL.glBlendEquation(32774);
         GLMC.glBlendFuncSeparate(770, 771, 1, 771);
      } else {
         GLMC.disableBlend();
      }

      LWJGLServiceProvider.LWJGL.glColorMask(true, true, true, true);
      ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeRenderPassEvent.class, renderEventParam.apiCopy);
      if (IRIS_ACCESSOR != null) {
         GLMC.enableFaceCulling();
      }

      if (bufferContainers != null) {
         for (int lodIndex = 0; lodIndex < bufferContainers.size(); lodIndex++) {
            int containerIndex = opaquePass ? lodIndex : bufferContainers.size() - 1 - lodIndex;
            IDhApiTerrainBufferContainer apiBufferContainer = bufferContainers.get(containerIndex);
            DhApiVec3i minCornerBlockPos = apiBufferContainer.getMinCornerBlockPos();
            DhVec3d camPos = renderEventParam.exactCameraPosition;
            MODEL_POS.set((float)(minCornerBlockPos.x - camPos.x), (float)(minCornerBlockPos.y - camPos.y), (float)(minCornerBlockPos.z - camPos.z));
            BEFORE_BUFFER_RENDER_EVENT_PARAM.update(renderEventParam, MODEL_POS);
            GlDhMetaRenderer.INSTANCE.shaderProgramForThisFrame.bind();
            GlDhMetaRenderer.INSTANCE.shaderProgramForThisFrame.setModelOffsetPos(MODEL_POS);
            ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeBufferRenderEvent.class, BEFORE_BUFFER_RENDER_EVENT_PARAM);
            BEFORE_BUFFER_RENDER_EVENT_PARAM.clearLevelReferences();
            IDhApiVertexBufferWrapper[] vertexBuffers;
            if (!opaquePass) {
               vertexBuffers = apiBufferContainer.getVboTransparentWrappers();
            } else {
               vertexBuffers = renderPass == EDhApiTerrainRenderPass.OPAQUE_WITHOUT_SSAO
                  ? apiBufferContainer.getVboWithoutSsaoWrappers()
                  : apiBufferContainer.getVboOpaqueWrappers();
            }

            for (int vboIndex = 0; vboIndex < vertexBuffers.length; vboIndex++) {
               GLVertexBuffer vbo = (GLVertexBuffer)vertexBuffers[vboIndex];
               if (vbo != null) {
                  long vboReadStamp = vbo.renderStampLock.readLock();
                  long iboReadStamp = vbo.getQuadIBO().renderStampLock.readLock();

                  try {
                     if (vbo.getVertexCount() != 0 && vbo.getId() != 0 && vbo.getQuadIBO().getId() != 0) {
                        int indexCount = (int)(vbo.getVertexCount() * 1.5);
                        vbo.bind();
                        vbo.getQuadIBO().bind();
                        GlDhMetaRenderer.INSTANCE.shaderProgramForThisFrame.bindVertexBuffer(vbo.getId());
                        LWJGLServiceProvider.LWJGL.glDrawElements(4, indexCount, vbo.getQuadIBO().getGlType(), 0);
                        vbo.unbind();
                        vbo.getQuadIBO().unbind();
                     }
                  } finally {
                     vbo.renderStampLock.unlock(vboReadStamp);
                     vbo.getQuadIBO().renderStampLock.unlock(iboReadStamp);
                  }
               }
            }
         }
      }

      if (renderWireframe) {
         LWJGLServiceProvider.LWJGL.glPolygonMode(1032, 6914);
         GLMC.enableFaceCulling();
      }
   }
}
