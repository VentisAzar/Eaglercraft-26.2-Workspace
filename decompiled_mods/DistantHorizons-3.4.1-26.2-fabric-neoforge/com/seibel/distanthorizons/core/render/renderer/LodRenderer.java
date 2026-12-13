package com.seibel.distanthorizons.core.render.renderer;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainRenderPass;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiTransparency;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiCustomRenderRegister;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiRenderableBoxGroup;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiAntiAliasRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiBlockTextureAtlas;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiDebugWireframeRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiFarFadeRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiFogRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiGenericRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiMetaRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiSsaoRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiTerrainRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiGenericObjectVertexBufferContainer;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeApplyShaderRenderEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeFogRenderEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeGenericObjectRenderEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeGenericRenderCleanupEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeGenericRenderSetupEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeRenderCleanupEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeRenderSetupEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeTextureClearEvent;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding.LodBufferContainer;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.render.DhApiRenderProxy;
import com.seibel.distanthorizons.core.render.DhBlockTextureAtlasUploadHandler;
import com.seibel.distanthorizons.core.render.RenderBufferHandler;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.util.objects.SortedArraySet;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftClientWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IProfilerWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IIrisAccessor;
import com.seibel.distanthorizons.coreapi.DependencyInjection.ApiEventInjector;
import java.awt.Color;
import java.util.HashMap;

public class LodRenderer implements IDebugRenderable {
   public static final DhLogger LOGGER = new DhLoggerBuilder().fileLevelConfig(Config.Common.Logging.logRendererEventToFile).build();
   public static final DhLogger RATE_LIMITED_LOGGER = new DhLoggerBuilder()
      .fileLevelConfig(Config.Common.Logging.logRendererEventToFile)
      .maxCountPerSecond(4)
      .build();
   private static final IMinecraftClientWrapper MC = SingletonInjector.INSTANCE.get(IMinecraftClientWrapper.class);
   public static final LodRenderer INSTANCE = new LodRenderer();
   private static final DhApiBeforeGenericObjectRenderEvent.EventParam GENERIC_OBJ_RENDER_EVENT_PARAM = new DhApiBeforeGenericObjectRenderEvent.EventParam();
   private static final HashMap<AbstractDhApiRenderDefinition, DhBlockTextureAtlasUploadHandler> TEXTURE_UPLOAD_HANDLER_BY_RENDER_DEF = new HashMap<>();
   private boolean vanillaSettingsOverridden = false;

   private LodRenderer() {
   }

   public void render(RenderParam renderParams, IProfilerWrapper profiler) {
      this.renderTerrain(renderParams, profiler, false);
   }

   public void renderDeferred(RenderParam renderParams, IProfilerWrapper profiler) {
      this.renderTerrain(renderParams, profiler, true);
   }

   private void renderTerrain(RenderParam renderParams, IProfilerWrapper profiler, boolean runningDeferredPass) {
      boolean deferTransparentRendering = DhApiRenderProxy.INSTANCE.getDeferTransparentRendering();
      if (!runningDeferredPass || deferTransparentRendering) {
         boolean firstPass = !runningDeferredPass;
         if (!renderParams.hasBeenValidated) {
            throw new IllegalArgumentException("Render parameters validation");
         }

         ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeRenderSetupEvent.class, renderParams.apiCopy);
         IProfilerWrapper.IProfileBlock terrainRender_profile = profiler.push("LOD GL setup");

         try {
            AbstractDhApiRenderDefinition renderDefinition = renderParams.renderDefinition;
            IDhApiMetaRenderer metaRenderer = renderDefinition.getMetaRenderer();
            IDhApiTerrainRenderer terrainRenderer = renderDefinition.getTerrainRenderer();
            IDhApiSsaoRenderer ssaoRenderer = renderDefinition.getSsaoRenderer();
            IDhApiFogRenderer fogRenderer = renderDefinition.getFogRenderer();
            IDhApiFarFadeRenderer farFadeRenderer = renderDefinition.getFarFadeRenderer();
            IDhApiAntiAliasRenderer antiAliasRenderer = renderDefinition.getAntiAliasRenderer();
            IDhApiDebugWireframeRenderer debugWireframeRenderer = renderDefinition.getDebugWireframeRenderer();
            IDhApiGenericRenderer genericRenderer = renderDefinition.getGenericRenderer();
            RenderBufferHandler renderBufferHandler = renderParams.renderBufferHandler;
            IDhApiCustomRenderRegister genericRegister = renderParams.clientLevelWrapper.getRenderRegister();
            metaRenderer.runRenderPassSetup(renderParams);
            if (!this.vanillaSettingsOverridden) {
               if (Config.Client.Advanced.Graphics.overrideVanillaGraphicsSettings.get()) {
                  LOGGER.info("Overriding vanilla MC settings to better fit Distant Horizons... This behavior can be disabled in the Distant Horizons config.");
                  MC.disableVanillaClouds();
                  MC.disableVanillaChunkFadeIn();
                  MC.disableFabulousTransparency();
               }

               this.vanillaSettingsOverridden = true;
            }

            if (firstPass) {
               profiler.popPush("LOD build render list");
               renderBufferHandler.buildRenderList(renderParams);
            }

            Boolean apiFogOverride = Config.Client.Advanced.Graphics.Fog.enableDhFog.getApiValue();
            boolean renderFog;
            if (apiFogOverride != null) {
               renderFog = apiFogOverride;
            } else {
               renderFog = Config.Client.Advanced.Graphics.Fog.enableDhFog.get();
               renderFog |= renderParams.vanillaFogEnabled;
            }

            DhApiBeforeFogRenderEvent.EventParam fogRenderEventParam = FogRenderParamFactory.getRenderParam(renderParams);
            if (!runningDeferredPass) {
               boolean clearTextures = !ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeTextureClearEvent.class, renderParams.apiCopy);
               if (clearTextures) {
                  profiler.popPush("LOD Clear");
                  metaRenderer.clearDhDepthAndColorTextures(renderParams);
               }

               DhBlockTextureAtlasUploadHandler textureUploadHandler = TEXTURE_UPLOAD_HANDLER_BY_RENDER_DEF.get(renderDefinition);
               if (textureUploadHandler == null) {
                  IDhApiBlockTextureAtlas textureAtlasWrapper = renderDefinition.getTextureAtlasWrapper();
                  textureUploadHandler = new DhBlockTextureAtlasUploadHandler(textureAtlasWrapper);
                  TEXTURE_UPLOAD_HANDLER_BY_RENDER_DEF.put(renderDefinition, textureUploadHandler);
               }

               profiler.popPush("block texture upload");
               textureUploadHandler.uploadPendingTiles();
               profiler.popPush("LOD Opaque");
               this.renderTerrain(terrainRenderer, renderBufferHandler, renderParams, EDhApiTerrainRenderPass.OPAQUE);
               boolean ssaoEnabled = Config.Client.Advanced.Graphics.enableSsao.get();
               if (!ssaoEnabled) {
                  profiler.popPush("LOD Opaque Without SSAO");
                  this.renderTerrain(terrainRenderer, renderBufferHandler, renderParams, EDhApiTerrainRenderPass.OPAQUE_WITHOUT_SSAO);
               }

               if (Config.Client.Advanced.Graphics.GenericRendering.enableGenericRendering.get()) {
                  profiler.popPush("Custom Objects");
                  this.renderGenericObjects(renderParams, genericRegister, genericRenderer, true);
               }

               if (ssaoEnabled) {
                  profiler.popPush("LOD SSAO");
                  ssaoRenderer.render(renderParams);
                  profiler.popPush("LOD Opaque Without SSAO");
                  this.renderTerrain(terrainRenderer, renderBufferHandler, renderParams, EDhApiTerrainRenderPass.OPAQUE_WITHOUT_SSAO);
               }

               if (Config.Client.Advanced.Graphics.GenericRendering.enableGenericRendering.get()) {
                  profiler.popPush("Custom Objects");
                  this.renderGenericObjects(renderParams, genericRegister, genericRenderer, false);
               }

               if (!deferTransparentRendering && Config.Client.Advanced.Graphics.Quality.transparency.get() == EDhApiTransparency.COMPLETE) {
                  profiler.popPush("LOD Transparent");
                  this.renderTerrain(terrainRenderer, renderBufferHandler, renderParams, EDhApiTerrainRenderPass.TRANSPARENT);
               }

               boolean cancelFogEvent = ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeFogRenderEvent.class, fogRenderEventParam);
               if (renderFog && !cancelFogEvent) {
                  profiler.popPush("LOD Fog");
                  fogRenderer.render(renderParams, fogRenderEventParam.getFogRenderParam());
               }

               if (LodRenderer.DelayedAccessors.IRIS == null || !LodRenderer.DelayedAccessors.IRIS.isShaderPackInUse()) {
                  profiler.popPush("Fade Far Clip Fade");
                  farFadeRenderer.render(renderParams);
               }

               if (Config.Client.Advanced.Graphics.enableAntiAliasing.get()
                  && (LodRenderer.DelayedAccessors.IRIS == null || !LodRenderer.DelayedAccessors.IRIS.isShaderPackInUse())) {
                  profiler.popPush("Anti-Aliasing");
                  antiAliasRenderer.render(renderParams);
               }

               if (Config.Client.Advanced.Debugging.DebugWireframe.enableRendering.get()) {
                  profiler.popPush("Debug wireframes");
                  DebugWireframeHandler.INSTANCE.render(renderParams, debugWireframeRenderer);
               }

               boolean cancelApplyShader = ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeApplyShaderRenderEvent.class, renderParams.apiCopy);
               if (!cancelApplyShader) {
                  profiler.popPush("Apply to MC");
                  metaRenderer.copyToMcTexture(renderParams);
               }
            } else if (Config.Client.Advanced.Graphics.Quality.transparency.get() == EDhApiTransparency.COMPLETE) {
               profiler.popPush("LOD Transparent");
               this.renderTerrain(terrainRenderer, renderBufferHandler, renderParams, EDhApiTerrainRenderPass.TRANSPARENT);
               boolean cancelFogEvent = ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeFogRenderEvent.class, fogRenderEventParam);
               if (renderFog && !cancelFogEvent) {
                  profiler.popPush("LOD Fog");
                  fogRenderer.render(renderParams, fogRenderEventParam.getFogRenderParam());
               }
            }

            profiler.popPush("LOD cleanup");
            ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeRenderCleanupEvent.class, renderParams.apiCopy);
            metaRenderer.runRenderPassCleanup(renderParams);
         } catch (Throwable var27) {
            if (terrainRender_profile != null) {
               try {
                  terrainRender_profile.close();
               } catch (Throwable var26) {
                  var27.addSuppressed(var26);
               }
            }

            throw var27;
         }

         if (terrainRender_profile != null) {
            terrainRender_profile.close();
         }
      }
   }

   private void renderTerrain(
      IDhApiTerrainRenderer terrainRenderer, RenderBufferHandler lodBufferHandler, RenderParam renderEventParam, EDhApiTerrainRenderPass renderPass
   ) {
      SortedArraySet<LodBufferContainer> lodBufferContainer = lodBufferHandler.getColumnRenderBuffers(renderEventParam);
      if (lodBufferContainer != null) {
         terrainRenderer.render(renderEventParam, renderPass, lodBufferContainer);
      }
   }

   private void renderGenericObjects(
      RenderParam renderEventParam, IDhApiCustomRenderRegister renderRegister, IDhApiGenericRenderer genericRenderer, boolean renderingWithSsao
   ) {
      IProfilerWrapper profiler = renderEventParam.profiler;
      IProfilerWrapper.IProfileBlock generic_profile = profiler.push("setup");

      try {
         ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeGenericRenderSetupEvent.class, renderEventParam.apiCopy);

         for (IDhApiRenderableBoxGroup apiBoxGroup : renderRegister.getRenderBoxList()) {
            RenderableBoxGroup boxGroup = (RenderableBoxGroup)apiBoxGroup;
            if (boxGroup != null && boxGroup.ssaoEnabled == renderingWithSsao) {
               profiler.popPush("render prep");
               boxGroup.preRender(renderEventParam);
               if (boxGroup.active) {
                  GENERIC_OBJ_RENDER_EVENT_PARAM.update(renderEventParam, boxGroup);
                  boolean cancelRendering = ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeGenericObjectRenderEvent.class, GENERIC_OBJ_RENDER_EVENT_PARAM);
                  GENERIC_OBJ_RENDER_EVENT_PARAM.clearLevelReferences();
                  if (!cancelRendering) {
                     boxGroup.tryUpdateInstancedDataAsync(renderEventParam);
                     if (boxGroup.getRenderVertexBufferContainer().getState() == IDhApiGenericObjectVertexBufferContainer.EState.RENDER) {
                        genericRenderer.preRender(renderEventParam);
                        profiler.popPush("rendering");
                        IProfilerWrapper.IProfileBlock namespace_profile = profiler.push(boxGroup.getResourceLocationNamespace());

                        try {
                           IProfilerWrapper.IProfileBlock location_profile = profiler.push(boxGroup.getResourceLocationPath());

                           try {
                              genericRenderer.render(renderEventParam, boxGroup);
                           } catch (Throwable var19) {
                              if (location_profile != null) {
                                 try {
                                    location_profile.close();
                                 } catch (Throwable var18) {
                                    var19.addSuppressed(var18);
                                 }
                              }

                              throw var19;
                           }

                           if (location_profile != null) {
                              location_profile.close();
                           }
                        } catch (Throwable var20) {
                           if (namespace_profile != null) {
                              try {
                                 namespace_profile.close();
                              } catch (Throwable var17) {
                                 var20.addSuppressed(var17);
                              }
                           }

                           throw var20;
                        }

                        if (namespace_profile != null) {
                           namespace_profile.close();
                        }

                        genericRenderer.postRender(renderEventParam);
                     }
                  }
               }
            }
         }

         profiler.popPush("cleanup");
         ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeGenericRenderCleanupEvent.class, renderEventParam);
      } catch (Throwable var21) {
         if (generic_profile != null) {
            try {
               generic_profile.close();
            } catch (Throwable var16) {
               var21.addSuppressed(var16);
            }
         }

         throw var21;
      }

      if (generic_profile != null) {
         generic_profile.close();
      }
   }

   @Override
   public void debugRender(IDhApiDebugWireframeRenderer renderer) {
      if (Config.Client.Advanced.Debugging.PositionFinder.positionFinderEnable.get()) {
         renderer.renderBox(
            new DebugWireframeHandler.Box(
               DhSectionPos.encode(
                  Config.Client.Advanced.Debugging.PositionFinder.positionFinderDetailLevel.get().byteValue(),
                  Config.Client.Advanced.Debugging.PositionFinder.positionFinderXPos.get(),
                  Config.Client.Advanced.Debugging.PositionFinder.positionFinderZPos.get()
               ),
               Config.Client.Advanced.Debugging.PositionFinder.positionFinderMinBlockY.get().intValue(),
               Config.Client.Advanced.Debugging.PositionFinder.positionFinderMaxBlockY.get().intValue(),
               Config.Client.Advanced.Debugging.PositionFinder.positionFinderMarginPercent.get(),
               Color.GREEN
            )
         );
      }
   }

   private static class DelayedAccessors {
      private static final IIrisAccessor IRIS = ModAccessorInjector.INSTANCE.get(IIrisAccessor.class);
   }
}
