package com.seibel.distanthorizons.core.render;

import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.interfaces.override.rendering.IDhApiCullingFrustum;
import com.seibel.distanthorizons.api.interfaces.override.rendering.IDhApiShadowCullingFrustum;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiVertexBufferWrapper;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding.LodBufferContainer;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.logging.f3.F3Screen;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.render.QuadTree.LodQuadTree;
import com.seibel.distanthorizons.core.render.QuadTree.LodRenderSection;
import com.seibel.distanthorizons.core.render.renderer.cullingFrustum.DhFrustumBounds;
import com.seibel.distanthorizons.core.render.renderer.cullingFrustum.NeverCullFrustum;
import com.seibel.distanthorizons.core.util.LodUtil;
import com.seibel.distanthorizons.core.util.math.DhMat4f;
import com.seibel.distanthorizons.core.util.objects.SortedArraySet;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IIrisAccessor;
import com.seibel.distanthorizons.coreapi.ModInfo;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.function.Function;
import org.joml.Matrix4f;

public class RenderBufferHandler implements AutoCloseable {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final IIrisAccessor IRIS_ACCESSOR = ModAccessorInjector.INSTANCE.get(IIrisAccessor.class);
   private static final float[] JOML_TRANSPOSE_ARRAY = new float[16];
   private static final Matrix4f WORLD_VIEW_JOML_MATRIX = new Matrix4f();
   private static final Matrix4f WORLD_VIEW_PROJ_JOML_MATRIX = new Matrix4f();
   private static final DhMat4f FRUSTOM_DH_MATRIX = new DhMat4f();
   public final LodQuadTree lodQuadTree;
   private final SortedArraySet<LodBufferContainer> loadedNearToFarBuffers;
   private AbstractDhApiRenderDefinition currentRenderDefinition;
   private double sortCameraBlockX;
   private double sortCameraBlockZ;
   private final ArrayList<LodRenderSection> tempProcessNodeList = new ArrayList<>();
   private long visibleBufferCount;
   private long culledBufferCount;
   private long shadowVisibleBufferCount;
   private long shadowCulledBufferCount;

   public RenderBufferHandler(LodQuadTree lodQuadTree) {
      this.lodQuadTree = lodQuadTree;
      IDhApiCullingFrustum coreCameraFrustum = DhApi.overrides.get(IDhApiCullingFrustum.class, -1);
      if (coreCameraFrustum == null) {
         DhApi.overrides.bind(IDhApiCullingFrustum.class, new DhFrustumBounds());
      }

      IDhApiShadowCullingFrustum coreShadowFrustum = DhApi.overrides.get(IDhApiShadowCullingFrustum.class, -1);
      if (coreShadowFrustum == null) {
         DhApi.overrides.bind(IDhApiShadowCullingFrustum.class, new NeverCullFrustum());
      }

      this.loadedNearToFarBuffers = new SortedArraySet<>(this::sortBufferContainersNearToFar);
   }

   private int sortBufferContainersNearToFar(LodBufferContainer loadedBufferA, LodBufferContainer loadedBufferB) {
      return Double.compare(this.distanceSquaredToCamera(loadedBufferA.pos), this.distanceSquaredToCamera(loadedBufferB.pos));
   }

   private double distanceSquaredToCamera(long pos) {
      double halfWidth = DhSectionPos.getBlockWidth(pos) / 2.0;
      double x = DhSectionPos.getMinCornerBlockX(pos) + halfWidth - this.sortCameraBlockX;
      double z = DhSectionPos.getMinCornerBlockZ(pos) + halfWidth - this.sortCameraBlockZ;
      return x * x + z * z;
   }

   public void buildRenderList(RenderParam renderParams) {
      if (ModInfo.IS_DEV_BUILD && !RenderThreadTaskHandler.INSTANCE.isCurrentThread()) {
         LodUtil.assertNotReach("Should only be run on the render thread");
      }

      this.loadedNearToFarBuffers.clear();
      this.currentRenderDefinition = renderParams.renderDefinition;
      boolean isShadowPass = IRIS_ACCESSOR != null && IRIS_ACCESSOR.isRenderingShadowPass();
      boolean enableFrustumCulling;
      IDhApiCullingFrustum frustum;
      if (isShadowPass) {
         enableFrustumCulling = !Config.Client.Advanced.Graphics.Culling.disableShadowPassFrustumCulling.get();
         frustum = DhApi.overrides.get(IDhApiShadowCullingFrustum.class);
      } else {
         enableFrustumCulling = !Config.Client.Advanced.Graphics.Culling.disableFrustumCulling.get();
         frustum = DhApi.overrides.get(IDhApiCullingFrustum.class);
      }

      if (enableFrustumCulling) {
         int worldMinY = renderParams.clientLevelWrapper.getMinHeight();
         int worldHeight = renderParams.clientLevelWrapper.getMaxHeight();
         renderParams.mcModelViewMatrix.putValuesInArray(JOML_TRANSPOSE_ARRAY);
         WORLD_VIEW_JOML_MATRIX.setTransposed(JOML_TRANSPOSE_ARRAY)
            .translate(-((float)renderParams.exactCameraPosition.x), -((float)renderParams.exactCameraPosition.y), -((float)renderParams.exactCameraPosition.z));
         renderParams.dhProjectionMatrix.putValuesInArray(JOML_TRANSPOSE_ARRAY);
         WORLD_VIEW_PROJ_JOML_MATRIX.setTransposed(JOML_TRANSPOSE_ARRAY).mul(WORLD_VIEW_JOML_MATRIX);
         FRUSTOM_DH_MATRIX.set(WORLD_VIEW_PROJ_JOML_MATRIX);
         frustum.update(worldMinY, worldMinY + worldHeight, FRUSTOM_DH_MATRIX);
      }

      if (isShadowPass) {
         this.shadowCulledBufferCount = 0L;
      } else {
         this.culledBufferCount = 0L;
      }

      this.lodQuadTree.populateListWithEnabledRenderSections(this.tempProcessNodeList);
      Iterator var13 = this.tempProcessNodeList.iterator();

      while (true) {
         LodRenderSection renderSection;
         while (true) {
            if (!var13.hasNext()) {
               this.sortCameraBlockX = renderParams.exactCameraPosition.x;
               this.sortCameraBlockZ = renderParams.exactCameraPosition.z;
               this.loadedNearToFarBuffers.sort();
               if (isShadowPass) {
                  this.shadowVisibleBufferCount = this.loadedNearToFarBuffers.size();
               } else {
                  this.visibleBufferCount = this.loadedNearToFarBuffers.size();
               }

               return;
            }

            renderSection = (LodRenderSection)var13.next();
            if (renderSection != null) {
               try {
                  if (!enableFrustumCulling) {
                     break;
                  }

                  int blockMinX = DhSectionPos.getMinCornerBlockX(renderSection.pos);
                  int blockMinZ = DhSectionPos.getMinCornerBlockZ(renderSection.pos);
                  int blockWidth = DhSectionPos.getBlockWidth(renderSection.pos);
                  byte detailLevel = DhSectionPos.getDetailLevel(renderSection.pos);
                  if (frustum.intersects(blockMinX, blockMinZ, blockWidth, detailLevel)) {
                     break;
                  }

                  if (isShadowPass) {
                     this.shadowCulledBufferCount++;
                  } else {
                     this.culledBufferCount++;
                  }
               } catch (Exception e) {
                  LOGGER.error(
                     "Unexpected issue during culling for node pos: [" + DhSectionPos.toString(renderSection.pos) + "], error: [" + e.getMessage() + "].", e
                  );
                  break;
               }
            }
         }

         try {
            LodBufferContainer bufferContainer = renderSection.renderBufferContainer;
            if (bufferContainer != null && renderSection.getRenderingEnabled() && bufferContainer.buffersUploaded) {
               if (bufferContainer.isIncompatibleWith(renderParams.renderDefinition)) {
                  renderSection.renderDataDirty = true;
               } else {
                  this.loadedNearToFarBuffers.add(bufferContainer);
               }
            }
         } catch (Exception e) {
            LOGGER.error("Error updating QuadTree render source at [" + DhSectionPos.toString(renderSection.pos) + "], error: [" + e.getMessage() + "].", e);
         }
      }
   }

   private static long countAllVerticies(SortedArraySet<LodBufferContainer> containers) {
      long vertexCount = 0L;
      vertexCount += countVertices(containers, RenderBufferHandler::getOpaqueBufferWrappers);
      vertexCount += countVertices(containers, RenderBufferHandler::getTransparentBufferWrappers);
      return vertexCount + countVertices(containers, RenderBufferHandler::getOpaqueNoSsaoBufferWrappers);
   }

   private static long countAllVerticies(LodBufferContainer container) {
      long vertexCount = 0L;
      vertexCount += countVertices(container, RenderBufferHandler::getOpaqueBufferWrappers);
      vertexCount += countVertices(container, RenderBufferHandler::getTransparentBufferWrappers);
      return vertexCount + countVertices(container, RenderBufferHandler::getOpaqueNoSsaoBufferWrappers);
   }

   private static long countVertices(
      SortedArraySet<LodBufferContainer> bufferContainerList, Function<LodBufferContainer, IDhApiVertexBufferWrapper[]> getBufferWrapperArrayFunc
   ) {
      long vertexCount = 0L;

      for (int containerIndex = 0; containerIndex < bufferContainerList.size(); containerIndex++) {
         LodBufferContainer bufferContainer = bufferContainerList.get(containerIndex);
         if (bufferContainer != null) {
            vertexCount += countVertices(bufferContainer, getBufferWrapperArrayFunc);
         }
      }

      return vertexCount;
   }

   private static long countVertices(LodBufferContainer bufferContainer, Function<LodBufferContainer, IDhApiVertexBufferWrapper[]> getBufferWrapperArrayFunc) {
      long vertexCount = 0L;
      IDhApiVertexBufferWrapper[] bufferWrapperArray = getBufferWrapperArrayFunc.apply(bufferContainer);

      for (int bufferIndex = 0; bufferIndex < bufferWrapperArray.length; bufferIndex++) {
         IDhApiVertexBufferWrapper bufferWrapper = bufferWrapperArray[bufferIndex];
         if (bufferWrapper != null) {
            vertexCount += bufferWrapper.getVertexCount();
         }
      }

      return vertexCount;
   }

   private static IDhApiVertexBufferWrapper[] getOpaqueBufferWrappers(LodBufferContainer container) {
      return container.getVboOpaqueWrappers();
   }

   private static IDhApiVertexBufferWrapper[] getTransparentBufferWrappers(LodBufferContainer container) {
      return container.getVboTransparentWrappers();
   }

   private static IDhApiVertexBufferWrapper[] getOpaqueNoSsaoBufferWrappers(LodBufferContainer container) {
      return container.getVboWithoutSsaoWrappers();
   }

   public SortedArraySet<LodBufferContainer> getColumnRenderBuffers(RenderParam renderParams) {
      if (this.currentRenderDefinition != renderParams.renderDefinition) {
         this.buildRenderList(renderParams);
      }

      return this.loadedNearToFarBuffers;
   }

   public String getVboRenderDebugMenuString() {
      String bufferCountText = F3Screen.NUMBER_FORMAT.format(this.visibleBufferCount);
      if (!Config.Client.Advanced.Graphics.Culling.disableFrustumCulling.get()) {
         bufferCountText = bufferCountText + "/" + F3Screen.NUMBER_FORMAT.format(this.visibleBufferCount + this.culledBufferCount);
      }

      return "VBO Render Count: [" + bufferCountText + "]";
   }

   public String getShadowPassRenderDebugMenuString() {
      boolean hasIrisShaders = IRIS_ACCESSOR != null && IRIS_ACCESSOR.isShaderPackInUse();
      if (!hasIrisShaders) {
         return null;
      }

      String countText = F3Screen.NUMBER_FORMAT.format(this.shadowVisibleBufferCount);
      if (!Config.Client.Advanced.Graphics.Culling.disableFrustumCulling.get()) {
         countText = countText + "/" + F3Screen.NUMBER_FORMAT.format(this.shadowVisibleBufferCount + this.shadowCulledBufferCount);
      }

      return "Shadow VBO Render Count: [" + countText + "]";
   }

   @Override
   public void close() {
      this.lodQuadTree.close();
   }
}
