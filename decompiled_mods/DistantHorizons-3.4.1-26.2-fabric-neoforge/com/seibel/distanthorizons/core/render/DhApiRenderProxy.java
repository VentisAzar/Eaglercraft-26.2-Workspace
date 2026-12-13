package com.seibel.distanthorizons.core.render;

import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.api.enums.config.EDhApiMcRenderingFadeMode;
import com.seibel.distanthorizons.api.enums.config.EDhApiRenderingApi;
import com.seibel.distanthorizons.api.enums.config.EDhApiRenderingEngine;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiBlazeTextureWrapper;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiRenderProxy;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.api.interfaces.world.IDhApiLevelWrapper;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiEBeforeRenderDataCacheClearEvent;
import com.seibel.distanthorizons.api.objects.DhApiResult;
import com.seibel.distanthorizons.api.objects.math.DhApiMat4f;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import com.seibel.distanthorizons.core.api.internal.SharedApi;
import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockRenderRegistry;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.level.IDhClientLevel;
import com.seibel.distanthorizons.core.level.IDhLevel;
import com.seibel.distanthorizons.core.util.RenderUtil;
import com.seibel.distanthorizons.core.world.AbstractDhWorld;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.IDependencySetup;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.DependencyInjection.OverrideInjector;
import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.Nullable;

public class DhApiRenderProxy implements IDhApiRenderProxy {
   public static final DhApiRenderProxy INSTANCE = new DhApiRenderProxy();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final IDependencySetup DEPENDENCY_SETUP = SingletonInjector.INSTANCE.get(IDependencySetup.class);
   private boolean deferTransparentRendering = false;
   @Nullable
   public EDhApiRenderingEngine currentRenderingEngine = null;
   public static int activeOpenGlDhDepthTextureId = -1;
   public static IDhApiBlazeTextureWrapper activeBlazeDhDepthTextureWrapper = null;
   public static int activeOpenGlDhColorTextureId = -1;
   public static IDhApiBlazeTextureWrapper activeBlazeDhColorTextureWrapper = null;
   public static int getDhBlockRatioAtlasTextureGlId = -1;
   public static IDhApiBlazeTextureWrapper activeBlazeDhBlockRatioAtlasTextureWrapper = null;

   private DhApiRenderProxy() {
   }

   @Override
   public DhApiResult<Boolean> clearRenderDataCache() {
      return this.reloadRenderDataCache(true);
   }

   @Override
   public DhApiResult<Boolean> reloadRenderDataCache() {
      return this.reloadRenderDataCache(false);
   }

   private DhApiResult<Boolean> reloadRenderDataCache(boolean clearExistingData) {
      AbstractDhWorld world = SharedApi.getAbstractDhWorld();
      if (world == null) {
         return DhApiResult.createFail("No world loaded");
      }

      DhApi.events.fireAllEvents(DhApiEBeforeRenderDataCacheClearEvent.class, new DhApiEBeforeRenderDataCacheClearEvent.EventParam());
      BlockRenderRegistry.INSTANCE.clear();

      for (IDhLevel level : world.getAllLoadedLevels()) {
         if (level instanceof IDhClientLevel) {
            ((IDhClientLevel)level).clearRenderCache(clearExistingData);
         }
      }

      return DhApiResult.createSuccess();
   }

   @Override
   public EDhApiRenderingApi getRenderingApi() throws IllegalStateException {
      AbstractDhApiRenderDefinition apiDef = OverrideInjector.INSTANCE.get(AbstractDhApiRenderDefinition.class);
      if (apiDef == null) {
         throw new IllegalStateException("Distant Horizons hasn't finished setup yet. No renderer has been set.");
      } else {
         return apiDef.getRenderApi();
      }
   }

   @Override
   public EDhApiRenderingEngine getRenderingEngine() throws IllegalStateException {
      EDhApiRenderingEngine engine = this.currentRenderingEngine;
      if (engine == null) {
         throw new IllegalStateException("Distant Horizons hasn't finished setup yet. No renderer has been set.");
      } else {
         return engine;
      }
   }

   @Override
   public boolean isNativeRenderer() throws IllegalStateException {
      AbstractDhApiRenderDefinition apiDef = OverrideInjector.INSTANCE.get(AbstractDhApiRenderDefinition.class);
      if (apiDef == null) {
         throw new IllegalStateException("Distant Horizons hasn't finished setup yet. No renderer has been set.");
      } else {
         return apiDef.isNativeRenderer();
      }
   }

   @Override
   public EDhApiDepthRange getDepthRange() throws IllegalStateException {
      AbstractDhApiRenderDefinition apiDef = OverrideInjector.INSTANCE.get(AbstractDhApiRenderDefinition.class);
      if (apiDef == null) {
         throw new IllegalStateException("Distant Horizons hasn't finished setup yet. No renderer has been set.");
      } else {
         return apiDef.getDepthRange();
      }
   }

   @Override
   public EDhApiDepthDirection getDepthDirection() throws IllegalStateException {
      AbstractDhApiRenderDefinition apiDef = OverrideInjector.INSTANCE.get(AbstractDhApiRenderDefinition.class);
      if (apiDef == null) {
         throw new IllegalStateException("Distant Horizons hasn't finished setup yet. No renderer has been set.");
      } else {
         return apiDef.getDepthDirection();
      }
   }

   @Override
   public CompletableFuture<DhApiResult<String>> setRenderDefinitionOverrideAsync(AbstractDhApiRenderDefinition renderDef, String apiUserDisplayName) {
      CompletableFuture<DhApiResult<String>> apiFuture = new CompletableFuture<>();
      CompletableFuture<String> setFuture = DEPENDENCY_SETUP.trySetRenderDefinitionAsync(renderDef, EDhApiRenderingEngine.API, apiUserDisplayName);
      setFuture.exceptionally(throwable -> {
         apiFuture.completeExceptionally(throwable);
         return null;
      });
      setFuture.thenAccept(message -> {
         if (message != null) {
            apiFuture.complete(DhApiResult.createFail(message));
         } else {
            apiFuture.complete(DhApiResult.createSuccess());
         }
      });
      return apiFuture;
   }

   @Override
   public CompletableFuture<DhApiResult<String>> clearRenderDefinitionOverrideAsync() {
      CompletableFuture<DhApiResult<String>> apiFuture = new CompletableFuture<>();
      DEPENDENCY_SETUP.clearRenderDefinitionOverrideAsync().thenAccept(voidObj -> apiFuture.complete(DhApiResult.createSuccess()));
      return apiFuture;
   }

   @Override
   public DhApiResult<Integer> getDhDepthTextureGlId() {
      int activeTexture = activeOpenGlDhDepthTextureId;
      return activeTexture == -1
         ? DhApiResult.createFail("DH's depth texture hasn't been created and/or bound yet.", -1)
         : DhApiResult.createSuccess(activeTexture);
   }

   @Override
   public DhApiResult<IDhApiBlazeTextureWrapper> getDhDepthTextureBlazeWrapper() {
      IDhApiBlazeTextureWrapper activeTexture = activeBlazeDhDepthTextureWrapper;
      return activeTexture == null
         ? DhApiResult.createFail("DH's depth texture hasn't been created and/or bound yet.", null)
         : DhApiResult.createSuccess(activeTexture);
   }

   @Override
   public DhApiResult<Integer> getDhColorTextureGlId() {
      int activeTexture = activeOpenGlDhColorTextureId;
      return activeTexture == -1
         ? DhApiResult.createFail("DH's color texture hasn't been created and/or bound yet.", -1)
         : DhApiResult.createSuccess(activeTexture);
   }

   @Override
   public DhApiResult<IDhApiBlazeTextureWrapper> getDhColorTextureBlazeWrapper() {
      IDhApiBlazeTextureWrapper activeTexture = activeBlazeDhColorTextureWrapper;
      return activeTexture == null
         ? DhApiResult.createFail("DH's color texture hasn't been created and/or bound yet.", null)
         : DhApiResult.createSuccess(activeTexture);
   }

   @Override
   public DhApiResult<Integer> getDhBlockRatioAtlasTextureGlId() {
      int activeTexture = getDhBlockRatioAtlasTextureGlId;
      return activeTexture == -1
         ? DhApiResult.createFail("DH's block ratio atlas texture hasn't been created and/or bound yet.", -1)
         : DhApiResult.createSuccess(activeTexture);
   }

   @Override
   public DhApiResult<IDhApiBlazeTextureWrapper> getDhBlockRatioAtlasTextureBlazeWrapper() {
      IDhApiBlazeTextureWrapper activeTexture = activeBlazeDhBlockRatioAtlasTextureWrapper;
      return activeTexture == null
         ? DhApiResult.createFail("DH's block ratio atlas texture hasn't been created and/or bound yet.", null)
         : DhApiResult.createSuccess(activeTexture);
   }

   @Override
   public void setDeferTransparentRendering(boolean deferTransparentRendering) {
      this.deferTransparentRendering = deferTransparentRendering;
   }

   @Override
   public boolean getDeferTransparentRendering() {
      return this.deferTransparentRendering;
   }

   @Override
   public float getNearClipPlaneDistanceInBlocks(float partialTicks) {
      return RenderUtil.getNearClipPlaneInBlocks();
   }

   @Override
   public void setUseDhRenderInjections(boolean useDhRenderInjections) {
      ClientApi.INSTANCE.useDhRenderInjectionPoints = useDhRenderInjections;
   }

   @Override
   public boolean getUseDhRenderInjections() {
      return ClientApi.INSTANCE.useDhRenderInjectionPoints;
   }

   @Override
   public void renderLodPass(
      DhApiMat4f minecraftModelViewMatrix,
      DhApiMat4f minecraftProjectionMatrix,
      float partialTickTime,
      IDhApiLevelWrapper clientLevelWrapper,
      boolean deferredLayer
   ) throws ClassCastException, IllegalArgumentException, NullPointerException {
      this.setRenderState(minecraftModelViewMatrix, minecraftProjectionMatrix, partialTickTime, clientLevelWrapper);
      ClientApi.INSTANCE.renderLodsFromApi(deferredLayer);
   }

   @Override
   public void renderVanillaFadePass(
      DhApiMat4f minecraftModelViewMatrix,
      DhApiMat4f minecraftProjectionMatrix,
      float partialTickTime,
      IDhApiLevelWrapper clientLevelWrapper,
      boolean transparentPass
   ) throws ClassCastException, IllegalArgumentException, NullPointerException {
      this.setRenderState(minecraftModelViewMatrix, minecraftProjectionMatrix, partialTickTime, clientLevelWrapper);
      EDhApiMcRenderingFadeMode fadeMode = transparentPass ? EDhApiMcRenderingFadeMode.SINGLE_PASS : EDhApiMcRenderingFadeMode.DOUBLE_PASS;
      ClientApi.INSTANCE.renderFadeFromApi(fadeMode);
   }

   private void setRenderState(
      DhApiMat4f minecraftModelViewMatrix, DhApiMat4f minecraftProjectionMatrix, float partialTickTime, IDhApiLevelWrapper clientLevelWrapper
   ) throws ClassCastException, IllegalArgumentException, NullPointerException {
      if (minecraftModelViewMatrix == null) {
         throw new NullPointerException("No Minecraft Model View Matrix provided.");
      }

      ClientApi.RENDER_STATE.mcModelViewMatrix.set(minecraftModelViewMatrix);
      if (minecraftProjectionMatrix == null) {
         throw new NullPointerException("No Minecraft Projection matrix provided.");
      }

      ClientApi.RENDER_STATE.mcProjectionMatrix.set(minecraftProjectionMatrix);
      if (partialTickTime < 0.0F) {
         throw new IllegalArgumentException("Partial ticks must be zero or greater.");
      }

      ClientApi.RENDER_STATE.partialTickTime = partialTickTime;
      if (clientLevelWrapper == null) {
         throw new NullPointerException("No client level wrapper provided.");
      }

      if (!(clientLevelWrapper instanceof IClientLevelWrapper)) {
         throw new ClassCastException(
            "DH expected a level wrapper of type ["
               + IClientLevelWrapper.class.getSimpleName()
               + "], but was provided a ["
               + clientLevelWrapper.getClass().getSimpleName()
               + "]."
         );
      }

      ClientApi.RENDER_STATE.clientLevelWrapper = (IClientLevelWrapper)clientLevelWrapper;
   }
}
