package com.seibel.distanthorizons.core.api.internal;

import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.enums.config.EDhApiMcRenderingFadeMode;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiRenderPass;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiRendererMode;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiMetaRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiTestTriangleRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiVanillaFadeRenderer;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiAfterRenderEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeDeferredRenderEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeRenderEvent;
import com.seibel.distanthorizons.core.api.internal.rendering.DhRenderState;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.network.messages.AbstractNetworkMessage;
import com.seibel.distanthorizons.core.network.session.NetworkSession;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.render.CameraZoom;
import com.seibel.distanthorizons.core.render.DhApiRenderProxy;
import com.seibel.distanthorizons.core.render.RenderParam;
import com.seibel.distanthorizons.core.render.RenderThreadTaskHandler;
import com.seibel.distanthorizons.core.render.renderer.LodRenderer;
import com.seibel.distanthorizons.core.util.math.DhVec3d;
import com.seibel.distanthorizons.core.util.objects.Pair;
import com.seibel.distanthorizons.core.util.objects.RollingAverage;
import com.seibel.distanthorizons.core.util.threading.ThreadPoolUtil;
import com.seibel.distanthorizons.core.world.AbstractDhWorld;
import com.seibel.distanthorizons.core.world.DhClientWorld;
import com.seibel.distanthorizons.core.world.IDhClientWorld;
import com.seibel.distanthorizons.core.wrapperInterfaces.IVersionConstants;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftClientWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IProfilerWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IImmersivePortalsAccessor;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IIrisAccessor;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.ModInfo;
import com.seibel.distanthorizons.coreapi.DependencyInjection.ApiEventInjector;
import java.io.File;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ClientApi {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final DhLogger RATE_LIMITED_LOGGER = new DhLoggerBuilder().maxCountPerSecond(1).build();
   public static final ClientApi INSTANCE = new ClientApi();
   private static final IMinecraftClientWrapper MC_CLIENT = SingletonInjector.INSTANCE.get(IMinecraftClientWrapper.class);
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final IVersionConstants VERSION_CONSTANTS = SingletonInjector.INSTANCE.get(IVersionConstants.class);
   private static final int MS_BETWEEN_WARNING_MESSAGES = 3000;
   public static final DhRenderState RENDER_STATE = new DhRenderState();
   private static final RenderParam RENDER_PARAMS = new RenderParam();
   private static final long MIN_MS_BETWEEN_SPEED_CHECKS = 50L;
   private boolean isDevBuildMessagePrinted = false;
   private boolean lowMemoryWarningPrinted = false;
   private boolean highVanillaRenderDistanceWarningPrinted = false;
   private long lastSlowChatMessageSentMsTime = 0L;
   private final Queue<String> slowChatMessageQueue = new LinkedBlockingQueue<>();
   private final Queue<String> fastChatMessageQueue = new LinkedBlockingQueue<>();
   private final Queue<String> overlayMessageQueue = new LinkedBlockingQueue<>();
   public boolean rendererDisabledBecauseOfExceptions = false;
   public final HashSet<IClientLevelWrapper> waitingClientLevels = new HashSet<>();
   public final Map<Pair<IClientLevelWrapper, DhChunkPos>, IChunkWrapper> waitingChunkByClientLevelAndPos = new ConcurrentHashMap<>();
   @Nullable
   public String lastRenderParamValidationMessage = null;
   private final RollingAverage cameraSpeedRollingAverage = new RollingAverage(40);
   private DhVec3d lastCameraPosForSpeedCheck = new DhVec3d();
   private long msSinceLastSpeedCheck = 0L;
   private boolean irisShadersEnabledLastFrame = false;
   public boolean useDhRenderInjectionPoints = true;

   public double getAvgCameraSpeed() {
      return this.cameraSpeedRollingAverage.getAverage();
   }

   private ClientApi() {
   }

   public synchronized void onClientOnlyConnected() {
      boolean connectedToServer = MC_CLIENT.clientConnectedToDedicatedServer();
      boolean connectedToReplay = MC_CLIENT.connectedToReplay();
      if (connectedToServer || connectedToReplay) {
         if (connectedToServer) {
            LOGGER.info("Client on ClientOnly mode connecting.");
         } else {
            LOGGER.info("Replay on ClientServer mode connecting.");
            if (Config.Common.Logging.Warning.showReplayWarningOnStartup.get()) {
               MC_CLIENT.sendChatMessage("§6Distant Horizons: Replay detected.§r");
               MC_CLIENT.sendChatMessage("DH may behave strangely or have missing functionality.");
               MC_CLIENT.sendChatMessage("In order to use pre-generated LODs, put your DH database(s) in:");
               MC_CLIENT.sendChatMessage(
                  "§7.Minecraft" + File.separator + "Distant_Horizons_server_data" + File.separator + "REPLAY" + File.separator + "DIMENSION_NAME" + "§r"
               );
               MC_CLIENT.sendChatMessage("This message can be disabled in DH's config under Advanced -> Logging.");
               MC_CLIENT.sendChatMessage("");
            }
         }

         DhClientWorld world = new DhClientWorld();
         SharedApi.setDhWorld(world);
      }
   }

   public synchronized void onClientOnlyDisconnected() {
      AbstractDhWorld world = SharedApi.getAbstractDhWorld();
      if (world != null) {
         LOGGER.info("Client on ClientOnly mode disconnecting.");
         world.close();
         SharedApi.setDhWorld(null);
      }

      this.waitingChunkByClientLevelAndPos.clear();
   }

   public void loadWaitingChunksForLevel(IClientLevelWrapper level) {
      HashSet<Pair<IClientLevelWrapper, DhChunkPos>> keysToRemove = new HashSet<>();
      String levelDimensionName = level.getDimensionName();

      for (Pair<IClientLevelWrapper, DhChunkPos> levelChunkPair : this.waitingChunkByClientLevelAndPos.keySet()) {
         IClientLevelWrapper levelWrapper = levelChunkPair.first;
         if (levelWrapper.equals(level) || levelWrapper.getDimensionName().equals(levelDimensionName)) {
            IChunkWrapper chunkWrapper = this.waitingChunkByClientLevelAndPos.get(levelChunkPair);
            SharedApi.INSTANCE.applyChunkUpdate(chunkWrapper.copyWithLevel(level), level, false);
            keysToRemove.add(levelChunkPair);
         }
      }

      LOGGER.info("Loaded [" + keysToRemove.size() + "] waiting chunk wrappers.");

      for (Pair<IClientLevelWrapper, DhChunkPos> keyToRemove : keysToRemove) {
         this.waitingChunkByClientLevelAndPos.remove(keyToRemove);
      }
   }

   public void pluginMessageReceived(@NotNull AbstractNetworkMessage message) {
      ThreadPoolExecutor executor = ThreadPoolUtil.networkClientHandlerExecutor();
      if (executor == null) {
         LOGGER.warn("warn");
      } else {
         try {
            executor.execute(() -> {
               try {
                  IDhClientWorld clientWorld = SharedApi.tryGetDhClientWorld();
                  if (!(clientWorld instanceof DhClientWorld)) {
                     return;
                  }

                  DhClientWorld world = (DhClientWorld)clientWorld;
                  NetworkSession networkSession = world.pluginChannelApi.networkSession;
                  if (networkSession != null) {
                     networkSession.tryHandleMessage(message);
                  }
               } catch (Exception e) {
                  LOGGER.warn("pluginMessageReceived unexpected error: [" + e.getMessage() + "]", e);
               }
            });
         } catch (RejectedExecutionException e) {
            LOGGER.warn("Plugin message executor rejected");
         }
      }
   }

   public void renderLods() {
      if (this.useDhRenderInjectionPoints) {
         this.renderLodLayer(false);
      }
   }

   public void renderDeferredLodsForShaders() {
      if (this.useDhRenderInjectionPoints) {
         this.renderLodLayer(true);
      }
   }

   public void renderLodsFromApi(boolean renderingDeferredLayer) {
      this.renderLodLayer(renderingDeferredLayer);
   }

   private void renderLodLayer(boolean renderingDeferredLayer) {
      IProfilerWrapper profiler = MC_CLIENT.getProfiler();
      IProfilerWrapper.IProfileBlock dhRender_profile = profiler.push("DH-RenderLevel");

      label179: {
         label180: {
            label181: {
               try {
                  if (!renderingDeferredLayer) {
                  }

                  if (!renderingDeferredLayer) {
                     IProfilerWrapper.IProfileBlock renderTask_profile = profiler.push("DH render thread tasks");

                     try {
                        this.sendQueuedChatMessages();

                        try {
                           RenderThreadTaskHandler.INSTANCE.runRenderThreadTasks();
                        } catch (Exception e) {
                           LOGGER.error("Unexpected issue running render thread tasks, error: [" + e.getMessage() + "].", e);
                        }

                        long nowMs = System.currentTimeMillis();
                        if (this.msSinceLastSpeedCheck + 50L < nowMs
                           && (ClientApi.DelayedAccessors.IMMERSIVE_PORTALS == null || !ClientApi.DelayedAccessors.IMMERSIVE_PORTALS.isRenderingPortal())) {
                           double secSinceLastCheck = (nowMs - this.msSinceLastSpeedCheck) / 1000.0;
                           this.msSinceLastSpeedCheck = nowMs;
                           DhVec3d camPos = MC_RENDER.getCameraExactPosition();
                           double distanceInBlocks = camPos.getDistance(this.lastCameraPosForSpeedCheck);
                           double speed = distanceInBlocks / secSinceLastCheck;
                           this.cameraSpeedRollingAverage.add(speed);
                           this.lastCameraPosForSpeedCheck = camPos;
                        }

                        if (ClientApi.DelayedAccessors.IRIS != null) {
                           boolean shadersActive = ClientApi.DelayedAccessors.IRIS.isShaderPackInUse();
                           if (this.irisShadersEnabledLastFrame != shadersActive) {
                              this.irisShadersEnabledLastFrame = shadersActive;
                              DhApi.Delayed.renderProxy.clearRenderDataCache();
                           }
                        }

                        boolean updateCameraZoom = true;
                        if (ClientApi.DelayedAccessors.IRIS != null && ClientApi.DelayedAccessors.IRIS.isRenderingShadowPass()) {
                           updateCameraZoom = false;
                        }

                        if (updateCameraZoom) {
                           CameraZoom.INSTANCE.update(RENDER_STATE);
                        }

                        if (ClientApi.DelayedAccessors.IMMERSIVE_PORTALS != null) {
                           ClientApi.DelayedAccessors.IMMERSIVE_PORTALS.logWarningIfMixinNotRunRecently();
                        }
                     } catch (Throwable var18) {
                        if (renderTask_profile != null) {
                           try {
                              renderTask_profile.close();
                           } catch (Throwable var15) {
                              var18.addSuppressed(var15);
                           }
                        }

                        throw var18;
                     }

                     if (renderTask_profile != null) {
                        renderTask_profile.close();
                     }
                  }

                  EDhApiRenderPass renderPass;
                  if (DhApiRenderProxy.INSTANCE.getDeferTransparentRendering()) {
                     if (renderingDeferredLayer) {
                        renderPass = EDhApiRenderPass.TRANSPARENT;
                     } else {
                        renderPass = EDhApiRenderPass.OPAQUE;
                     }
                  } else {
                     renderPass = EDhApiRenderPass.OPAQUE_AND_TRANSPARENT;
                  }

                  RENDER_PARAMS.update(renderPass, RENDER_STATE);
                  String validationMessage = RENDER_PARAMS.getValidationErrorMessage();
                  if (validationMessage != null) {
                     this.lastRenderParamValidationMessage = validationMessage;
                     if (Config.Client.Advanced.Debugging.rendererMode.get() != EDhApiRendererMode.DEBUG_TRIANGLE) {
                        break label179;
                     }
                  } else {
                     this.lastRenderParamValidationMessage = null;
                  }

                  if (this.rendererDisabledBecauseOfExceptions) {
                     if (!Config.Client.quickEnableRendering.get()) {
                        LOGGER.info(
                           "DH Renderer re-enabled after exception. Some rendering issues may occur. Please reboot Minecraft if you see any rendering issues."
                        );
                        this.rendererDisabledBecauseOfExceptions = false;
                        Config.Client.quickEnableRendering.set(true);
                     }
                     break label180;
                  }

                  if (Config.Client.Advanced.Debugging.rendererMode.get() == EDhApiRendererMode.DISABLED) {
                     break label181;
                  }

                  try {
                     if (Config.Client.Advanced.Debugging.rendererMode.get() == EDhApiRendererMode.DEFAULT) {
                        if (!renderingDeferredLayer) {
                           boolean renderingCancelled = ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeRenderEvent.class, RENDER_PARAMS);
                           if (!renderingCancelled) {
                              LodRenderer.INSTANCE.render(RENDER_PARAMS, profiler);
                           }

                           if (!DhApi.Delayed.renderProxy.getDeferTransparentRendering()) {
                              ApiEventInjector.INSTANCE.fireAllEvents(DhApiAfterRenderEvent.class, null);
                           }
                        } else {
                           boolean renderingCancelled = ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeDeferredRenderEvent.class, RENDER_PARAMS);
                           if (!renderingCancelled) {
                              LodRenderer.INSTANCE.renderDeferred(RENDER_PARAMS, profiler);
                           }

                           if (DhApi.Delayed.renderProxy.getDeferTransparentRendering()) {
                              ApiEventInjector.INSTANCE.fireAllEvents(DhApiAfterRenderEvent.class, null);
                           }
                        }
                     } else if (!renderingDeferredLayer) {
                        IDhApiMetaRenderer metaRenderer = RENDER_PARAMS.renderDefinition.getMetaRenderer();
                        IDhApiTestTriangleRenderer testRenderer = RENDER_PARAMS.renderDefinition.getTestTriangleRenderer();
                        if (testRenderer != null && metaRenderer != null) {
                           metaRenderer.runRenderPassSetup(RENDER_PARAMS);
                           testRenderer.render(RENDER_PARAMS);
                           metaRenderer.runRenderPassCleanup(RENDER_PARAMS);
                        } else {
                           RATE_LIMITED_LOGGER.warn("Unable to find singleton [" + IDhApiTestTriangleRenderer.class.getSimpleName() + "]");
                        }
                     }
                  } catch (Exception e) {
                     this.rendererDisabledBecauseOfExceptions = true;
                     LOGGER.error("Unexpected Renderer error in render pass [" + renderPass + "]. Error: " + e.getMessage(), e);
                     MC_CLIENT.sendChatMessage("§4§lERROR: Distant Horizons renderer has encountered an exception!§r");
                     MC_CLIENT.sendChatMessage("§4Renderer disabled to try preventing GL state corruption.§r");
                     MC_CLIENT.sendChatMessage("§4Toggle DH rendering via the config UI to re-activate DH rendering.§r");
                     MC_CLIENT.sendChatMessage("§4Error: §r" + e);
                  }
               } catch (Throwable var19) {
                  if (dhRender_profile != null) {
                     try {
                        dhRender_profile.close();
                     } catch (Throwable var14) {
                        var19.addSuppressed(var14);
                     }
                  }

                  throw var19;
               }

               if (dhRender_profile != null) {
                  dhRender_profile.close();
               }

               return;
            }

            if (dhRender_profile != null) {
               dhRender_profile.close();
            }

            return;
         }

         if (dhRender_profile != null) {
            dhRender_profile.close();
         }

         return;
      }

      if (dhRender_profile != null) {
         dhRender_profile.close();
      }
   }

   public void renderFadeOpaque() {
      if (this.useDhRenderInjectionPoints) {
         this.renderFadePass(EDhApiMcRenderingFadeMode.DOUBLE_PASS);
      }
   }

   public void renderFadeTransparent() {
      if (this.useDhRenderInjectionPoints) {
         this.renderFadePass(EDhApiMcRenderingFadeMode.SINGLE_PASS);
      }
   }

   public void renderFadeFromApi(EDhApiMcRenderingFadeMode fadeMode) {
      this.renderFadePass(fadeMode);
   }

   private void renderFadePass(EDhApiMcRenderingFadeMode expectedFadeMode) {
      AbstractDhApiRenderDefinition renderDef = RENDER_PARAMS.renderDefinition;
      if (renderDef != null) {
         IDhApiVanillaFadeRenderer fadeRenderer = renderDef.getVanillaFadeRenderer();
         if (fadeRenderer != null) {
            if (Config.Client.Advanced.Debugging.rendererMode.get() == EDhApiRendererMode.DEFAULT) {
               boolean renderFade = Config.Client.Advanced.Graphics.Quality.vanillaFadeMode.get() == expectedFadeMode
                  || Config.Client.Advanced.Graphics.Quality.vanillaFadeMode.get() == EDhApiMcRenderingFadeMode.DOUBLE_PASS
                  || Config.Client.Advanced.Debugging.lodOnlyMode.get();
               if (renderFade) {
                  if (ClientApi.DelayedAccessors.IRIS == null || !ClientApi.DelayedAccessors.IRIS.isShaderPackInUse()) {
                     if (ClientApi.DelayedAccessors.IMMERSIVE_PORTALS == null || !ClientApi.DelayedAccessors.IMMERSIVE_PORTALS.isRenderingPortal()) {
                        RENDER_PARAMS.update(EDhApiRenderPass.TRANSPARENT, RENDER_STATE);
                        fadeRenderer.render(RENDER_PARAMS);
                     }
                  }
               }
            }
         }
      }
   }

   private void sendQueuedChatMessages() {
      this.detectAndSendBootTimeWarnings();
      boolean chatQueueBackedUp = this.slowChatMessageQueue.size() > 25;

      while (!this.slowChatMessageQueue.isEmpty() && (!this.chatMessageSentRecently() || chatQueueBackedUp)) {
         this.lastSlowChatMessageSentMsTime = System.currentTimeMillis();
         String message = this.slowChatMessageQueue.poll();
         if (message == null) {
            message = "";
         }

         MC_CLIENT.sendChatMessage(message);
      }

      while (!this.fastChatMessageQueue.isEmpty()) {
         String message = this.fastChatMessageQueue.poll();
         if (message == null) {
            message = "";
         }

         MC_CLIENT.sendChatMessage(message);
      }

      while (!this.overlayMessageQueue.isEmpty()) {
         String message = this.overlayMessageQueue.poll();
         if (message == null) {
            message = "";
         }

         MC_CLIENT.sendOverlayMessage(message);
      }
   }

   private void detectAndSendBootTimeWarnings() {
      if (ModInfo.IS_DEV_BUILD && !this.isDevBuildMessagePrinted && MC_CLIENT.playerExists()) {
         this.isDevBuildMessagePrinted = true;
         this.lastSlowChatMessageSentMsTime = System.currentTimeMillis();
         String message = "§2Distant Horizons: nightly/unstable build, version: [3.4.1].§r\nIssues may occur with this version.\nHere be dragons!\n";
         MC_CLIENT.sendChatMessage(message);
      }

      if (!this.chatMessageSentRecently()) {
         if (!this.lowMemoryWarningPrinted && Config.Common.Logging.Warning.showLowMemoryWarningOnStartup.get()) {
            this.lowMemoryWarningPrinted = true;
            this.lastSlowChatMessageSentMsTime = System.currentTimeMillis();
            long minimumRecommendedMemoryInBytes = 4000000000L;
            long maxMemoryInBytes = Runtime.getRuntime().maxMemory();
            if (maxMemoryInBytes < minimumRecommendedMemoryInBytes) {
               String message = "§6Distant Horizons: Low memory detected.§r\nStuttering or low FPS may occur. \nPlease increase Minecraft's available memory to 4 GB or more. \nThis warning can be disabled in DH's config under Advanced -> Logging. \n";
               MC_CLIENT.sendChatMessage(message);
            }
         }

         if (!this.chatMessageSentRecently()) {
            if (!this.highVanillaRenderDistanceWarningPrinted && Config.Common.Logging.Warning.showHighVanillaRenderDistanceWarning.get()) {
               this.highVanillaRenderDistanceWarningPrinted = true;
               if (MC_RENDER.getRenderDistance() > 12) {
                  this.lastSlowChatMessageSentMsTime = System.currentTimeMillis();
                  String message = "§eDistant Horizons: High vanilla render distance detected.§r\nUsing a high vanilla render distance uses a lot of CPU power \nand doesn't improve graphics much after about 12.\nLowering your vanilla render distance will give you better FPS\nand reduce stuttering at a similar visual quality.\n§7A vanilla render distance of 8 is recommended.§r\nThis message can be disabled in DH's config under Advanced -> Logging.\n";
                  MC_CLIENT.sendChatMessage(message);
               }
            }
         }
      }
   }

   private boolean chatMessageSentRecently() {
      if (this.lastSlowChatMessageSentMsTime == 0L) {
         return false;
      }

      long timeSinceLastMessage = System.currentTimeMillis() - this.lastSlowChatMessageSentMsTime;
      return timeSinceLastMessage <= 3000L;
   }

   public void queueSlowChatMessage(String chatMessage) {
      this.slowChatMessageQueue.add(chatMessage);
   }

   public void queueFastChatMessage(String chatMessage) {
      this.fastChatMessageQueue.add(chatMessage);
   }

   public void queueOverlayMessage(String message) {
      this.overlayMessageQueue.add(message);
   }

   public static void clearLevelReferences() {
      RENDER_STATE.clearLevelReferences();
      RENDER_PARAMS.clearLevelReferences();
   }

   private static class DelayedAccessors {
      public static final IImmersivePortalsAccessor IMMERSIVE_PORTALS = ModAccessorInjector.INSTANCE.get(IImmersivePortalsAccessor.class);
      public static final IIrisAccessor IRIS = ModAccessorInjector.INSTANCE.get(IIrisAccessor.class);
   }
}
