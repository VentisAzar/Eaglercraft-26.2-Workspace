package com.seibel.distanthorizons.common.render.openGl.generic;

import com.seibel.distanthorizons.api.enums.config.EDhApiGpuUploadMethod;
import com.seibel.distanthorizons.api.interfaces.override.rendering.IDhApiGenericObjectShaderProgram;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiRenderableBoxGroup;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiGenericRenderer;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeGenericObjectRenderEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeGenericRenderCleanupEvent;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.api.objects.render.DhApiRenderableBox;
import com.seibel.distanthorizons.api.objects.render.DhApiRenderableBoxGroupShading;
import com.seibel.distanthorizons.common.render.openGl.glObject.GLProxy;
import com.seibel.distanthorizons.common.render.openGl.glObject.buffer.GLIndexBuffer;
import com.seibel.distanthorizons.common.render.openGl.glObject.buffer.GLVertexBuffer;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.jar.EPlatform;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.util.math.DhVec3d;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IProfilerWrapper;
import com.seibel.distanthorizons.coreapi.DependencyInjection.ApiEventInjector;
import com.seibel.distanthorizons.coreapi.DependencyInjection.OverrideInjector;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.lwjgl.opengl.ARBInstancedArrays;

public class GlGenericObjectRenderer implements IDhApiGenericRenderer {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   public static final GlGenericObjectRenderer INSTANCE = new GlGenericObjectRenderer();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   private static final DhApiRenderableBoxGroupShading DEFAULT_SHADING = DhApiRenderableBoxGroupShading.getUnshaded();
   private static final DhApiBeforeGenericObjectRenderEvent.EventParam EVENT_PARAM = new DhApiBeforeGenericObjectRenderEvent.EventParam();
   private boolean init = false;
   private IDhApiGenericObjectShaderProgram instancedShaderProgram;
   private IDhApiGenericObjectShaderProgram directShaderProgram;
   private IDhApiGenericObjectShaderProgram currentShaderProgram;
   private GLVertexBuffer boxVertexBuffer;
   private GLIndexBuffer boxIndexBuffer;
   private boolean instancedRenderingAvailable;
   private boolean vertexAttribDivisorSupported;
   private boolean instancedArraysSupported;
   private static final float[] BOX_VERTICES = new float[]{
      0.0F,
      0.0F,
      0.0F,
      1.0F,
      0.0F,
      0.0F,
      1.0F,
      1.0F,
      0.0F,
      0.0F,
      1.0F,
      0.0F,
      0.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      0.0F,
      1.0F,
      0.0F,
      0.0F,
      1.0F,
      0.0F,
      0.0F,
      1.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      1.0F,
      0.0F,
      0.0F,
      1.0F,
      1.0F,
      1.0F,
      0.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      0.0F,
      1.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      1.0F,
      1.0F,
      0.0F,
      1.0F,
      1.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      0.0F,
      0.0F,
      1.0F,
      0.0F
   };
   private static final int[] BOX_INDICES = new int[]{
      2, 1, 0, 0, 3, 2, 6, 5, 4, 4, 7, 6, 10, 9, 8, 8, 11, 10, 14, 13, 12, 12, 15, 14, 18, 17, 16, 16, 19, 18, 20, 21, 22, 22, 23, 20
   };

   private GlGenericObjectRenderer() {
   }

   @Override
   public void preRender(DhApiRenderParam apiRenderEventParam) {
      this.init();
      RenderParam renderEventParam = (RenderParam)apiRenderEventParam;
      IProfilerWrapper profiler = renderEventParam.profiler;

      try (IProfilerWrapper.IProfileBlock setup_profile = profiler.push("setup")) {
         boolean renderWireframe = Config.Client.Advanced.Debugging.renderWireframe.get();
         if (renderWireframe) {
            LWJGLServiceProvider.LWJGL.glPolygonMode(1032, 6913);
            GLMC.disableFaceCulling();
         } else {
            LWJGLServiceProvider.LWJGL.glPolygonMode(1032, 6914);
            GLMC.enableFaceCulling();
         }

         GLMC.enableBlend();
         LWJGLServiceProvider.LWJGL.glBlendEquation(32774);
         GLMC.glBlendFuncSeparate(770, 771, 1, 771);
         IDhApiGenericObjectShaderProgram shaderProgram = this.instancedRenderingAvailable ? this.instancedShaderProgram : this.directShaderProgram;
         IDhApiGenericObjectShaderProgram shaderProgramOverride = OverrideInjector.INSTANCE.get(IDhApiGenericObjectShaderProgram.class);
         if (shaderProgramOverride != null && shaderProgram.overrideThisFrame()) {
            shaderProgram = shaderProgramOverride;
         }

         shaderProgram.bind(renderEventParam);
         shaderProgram.bindVertexBuffer(this.boxVertexBuffer.getId());
         this.currentShaderProgram = shaderProgram;
         this.boxIndexBuffer.bind();
      }
   }

   private void init() {
      if (!this.init) {
         this.init = true;
         this.vertexAttribDivisorSupported = GLProxy.getInstance().vertexAttribDivisorSupported;
         this.instancedArraysSupported = GLProxy.getInstance().instancedArraysSupported;
         boolean isMac = EPlatform.get() == EPlatform.MACOS;
         if (isMac) {
            LOGGER.warn("Generic rendering not supported by Mac. Clouds, beacons, and some other effects will be disabled.");
            Config.Client.Advanced.Graphics.GenericRendering.enableGenericRendering.setMcVersionOverrideValue(false);
            Config.Client.Advanced.Graphics.GenericRendering.enableCloudRendering.setMcVersionOverrideValue(false);
            Config.Client.Advanced.Graphics.GenericRendering.enableBeaconRendering.setMcVersionOverrideValue(false);
         } else {
            this.instancedRenderingAvailable = (this.vertexAttribDivisorSupported || this.instancedArraysSupported) && !isMac;
            if (!this.instancedRenderingAvailable) {
               LOGGER.warn(
                  "Instanced rendering not supported by this GPU, falling back to direct rendering. Generic object rendering will be slow and some effects may be disabled."
               );
            }

            this.instancedShaderProgram = new GlGenericObjectShaderProgram(true);
            this.directShaderProgram = new GlGenericObjectShaderProgram(false);
            this.createBuffers();
         }
      }
   }

   private void createBuffers() {
      ByteBuffer boxVerticesBuffer = ByteBuffer.allocateDirect(BOX_VERTICES.length * 4);
      boxVerticesBuffer.order(ByteOrder.nativeOrder());
      boxVerticesBuffer.asFloatBuffer().put(BOX_VERTICES);
      boxVerticesBuffer.rewind();
      this.boxVertexBuffer = new GLVertexBuffer(false);
      this.boxVertexBuffer.bind();
      this.boxVertexBuffer.uploadBuffer(boxVerticesBuffer, 8, EDhApiGpuUploadMethod.DATA, BOX_VERTICES.length * 4);
      ByteBuffer solidIndexBuffer = ByteBuffer.allocateDirect(BOX_INDICES.length * 4);
      solidIndexBuffer.order(ByteOrder.nativeOrder());
      solidIndexBuffer.asIntBuffer().put(BOX_INDICES);
      solidIndexBuffer.rewind();
      this.boxIndexBuffer = new GLIndexBuffer(false);
      this.boxIndexBuffer.uploadBuffer(solidIndexBuffer, EDhApiGpuUploadMethod.DATA, BOX_INDICES.length * 4, 35044);
      this.boxIndexBuffer.bind();
   }

   @Override
   public void render(DhApiRenderParam apiRenderEventParam, IDhApiRenderableBoxGroup apiBoxGroup) {
      RenderParam renderEventParam = (RenderParam)apiRenderEventParam;
      IProfilerWrapper profiler = renderEventParam.profiler;
      if (EPlatform.get() != EPlatform.MACOS) {
         profiler.popPush("rendering");

         try (
            IProfilerWrapper.IProfileBlock namespace_profile = profiler.push(apiBoxGroup.getResourceLocationNamespace());
            IProfilerWrapper.IProfileBlock location_profile = profiler.push(apiBoxGroup.getResourceLocationPath());
         ) {
            if (this.instancedRenderingAvailable) {
               this.renderBoxGroupInstanced(this.currentShaderProgram, renderEventParam, apiBoxGroup, renderEventParam.exactCameraPosition, profiler);
            } else {
               this.renderBoxGroupDirect(this.currentShaderProgram, renderEventParam, apiBoxGroup, renderEventParam.exactCameraPosition, profiler);
            }
         }
      }
   }

   @Override
   public void postRender(DhApiRenderParam apiRenderEventParam) {
      RenderParam renderEventParam = (RenderParam)apiRenderEventParam;
      IProfilerWrapper profiler = renderEventParam.profiler;
      profiler.popPush("cleanup");
      ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeGenericRenderCleanupEvent.class, renderEventParam.apiCopy);
      boolean renderWireframe = Config.Client.Advanced.Debugging.renderWireframe.get();
      if (renderWireframe) {
         LWJGLServiceProvider.LWJGL.glPolygonMode(1032, 6914);
         GLMC.enableFaceCulling();
      }

      this.currentShaderProgram.unbind();
      this.currentShaderProgram = null;
      this.boxVertexBuffer.unbind();
      this.boxIndexBuffer.unbind();
   }

   private void renderBoxGroupInstanced(
      IDhApiGenericObjectShaderProgram shaderProgram,
      DhApiRenderParam renderEventParam,
      IDhApiRenderableBoxGroup boxGroup,
      DhVec3d camPos,
      IProfilerWrapper profiler
   ) {
      try (IProfilerWrapper.IProfileBlock render_profile = profiler.push("vertex setup")) {
         DhApiRenderableBoxGroupShading shading = boxGroup.getShading();
         if (shading == null) {
            shading = DEFAULT_SHADING;
         }

         shaderProgram.fillIndirectUniformData(renderEventParam, shading, boxGroup, camPos);
         profiler.popPush("binding");
         GlGenericObjectVertexContainer container = (GlGenericObjectVertexContainer)boxGroup.getRenderVertexBufferContainer();
         LWJGLServiceProvider.LWJGL.glBindBuffer(34962, container.color);
         LWJGLServiceProvider.LWJGL.glEnableVertexAttribArray(1);
         LWJGLServiceProvider.LWJGL.glVertexAttribPointer(1, 4, 5126, false, 16, 0L);
         this.vertexAttribDivisor(1, 1);
         LWJGLServiceProvider.LWJGL.glBindBuffer(34962, container.scale);
         LWJGLServiceProvider.LWJGL.glEnableVertexAttribArray(2);
         this.vertexAttribDivisor(2, 1);
         LWJGLServiceProvider.LWJGL.glVertexAttribPointer(2, 3, 5126, false, 12, 0L);
         LWJGLServiceProvider.LWJGL.glBindBuffer(34962, container.chunkPos);
         LWJGLServiceProvider.LWJGL.glEnableVertexAttribArray(3);
         this.vertexAttribDivisor(3, 1);
         LWJGLServiceProvider.LWJGL.glVertexAttribIPointer(3, 3, 5124, 12, 0L);
         LWJGLServiceProvider.LWJGL.glBindBuffer(34962, container.subChunkPos);
         LWJGLServiceProvider.LWJGL.glEnableVertexAttribArray(4);
         this.vertexAttribDivisor(4, 1);
         LWJGLServiceProvider.LWJGL.glVertexAttribPointer(4, 3, 5126, false, 12, 0L);
         LWJGLServiceProvider.LWJGL.glBindBuffer(34962, container.material);
         LWJGLServiceProvider.LWJGL.glEnableVertexAttribArray(5);
         this.vertexAttribDivisor(5, 1);
         LWJGLServiceProvider.LWJGL.glVertexAttribIPointer(5, 1, 5120, 1, 0L);
         profiler.popPush("render");
         if (container.uploadedBoxCount > 0) {
            LWJGLServiceProvider.LWJGL.glDrawElementsInstanced(4, BOX_INDICES.length, 5125, 0, container.uploadedBoxCount);
         }

         profiler.popPush("cleanup");
         LWJGLServiceProvider.LWJGL.glDisableVertexAttribArray(1);
         LWJGLServiceProvider.LWJGL.glDisableVertexAttribArray(2);
         LWJGLServiceProvider.LWJGL.glDisableVertexAttribArray(3);
         LWJGLServiceProvider.LWJGL.glDisableVertexAttribArray(4);
         LWJGLServiceProvider.LWJGL.glDisableVertexAttribArray(5);
      }
   }

   private void vertexAttribDivisor(int index, int divisor) {
      if (this.vertexAttribDivisorSupported) {
         LWJGLServiceProvider.LWJGL.glVertexAttribDivisor(index, divisor);
      } else {
         if (!this.instancedArraysSupported) {
            throw new IllegalStateException("Instanced rendering isn't supported by this machine. Direct rendering should have been used instead.");
         }

         ARBInstancedArrays.glVertexAttribDivisorARB(index, divisor);
      }
   }

   private void renderBoxGroupDirect(
      IDhApiGenericObjectShaderProgram shaderProgram,
      DhApiRenderParam renderEventParam,
      IDhApiRenderableBoxGroup boxGroup,
      DhVec3d camPos,
      IProfilerWrapper profiler
   ) {
      profiler.popPush("shared uniforms");
      DhApiRenderableBoxGroupShading shading = boxGroup.getShading();
      if (shading == null) {
         shading = DhApiRenderableBoxGroupShading.getUnshaded();
      }

      shaderProgram.fillSharedDirectUniformData(renderEventParam, shading, boxGroup, camPos);

      for (int i = 0; i < boxGroup.size(); i++) {
         try {
            DhApiRenderableBox box = boxGroup.get(i);
            if (box != null) {
               profiler.popPush("direct uniforms");
               shaderProgram.fillDirectUniformData(renderEventParam, boxGroup, box, camPos);
               profiler.popPush("render");
               LWJGLServiceProvider.LWJGL.glDrawElements(4, BOX_INDICES.length, 5125, 0);
            }
         } catch (IndexOutOfBoundsException e) {
            break;
         }
      }
   }

   public boolean getInstancedRenderingAvailable() throws IllegalStateException {
      if (!this.init) {
         throw new IllegalStateException("GL initialization hasn't been completed.");
      } else {
         return this.instancedRenderingAvailable;
      }
   }

   @Override
   public void close() {
      if (this.boxVertexBuffer != null) {
         this.boxVertexBuffer.close();
      }

      if (this.boxIndexBuffer != null) {
         this.boxIndexBuffer.close();
      }
   }
}
