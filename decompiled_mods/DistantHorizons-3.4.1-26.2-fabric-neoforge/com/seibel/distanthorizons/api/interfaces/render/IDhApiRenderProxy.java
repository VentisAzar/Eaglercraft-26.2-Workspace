package com.seibel.distanthorizons.api.interfaces.render;

import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.api.enums.config.EDhApiRenderingApi;
import com.seibel.distanthorizons.api.enums.config.EDhApiRenderingEngine;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.api.interfaces.world.IDhApiLevelWrapper;
import com.seibel.distanthorizons.api.objects.DhApiResult;
import com.seibel.distanthorizons.api.objects.math.DhApiMat4f;
import java.util.concurrent.CompletableFuture;

public interface IDhApiRenderProxy {
   DhApiResult<Boolean> clearRenderDataCache();

   DhApiResult<Boolean> reloadRenderDataCache();

   EDhApiRenderingApi getRenderingApi() throws IllegalStateException;

   EDhApiRenderingEngine getRenderingEngine() throws IllegalStateException;

   boolean isNativeRenderer() throws IllegalStateException;

   EDhApiDepthRange getDepthRange() throws IllegalStateException;

   EDhApiDepthDirection getDepthDirection() throws IllegalStateException;

   CompletableFuture<DhApiResult<String>> setRenderDefinitionOverrideAsync(AbstractDhApiRenderDefinition var1, String var2);

   CompletableFuture<DhApiResult<String>> clearRenderDefinitionOverrideAsync();

   @Deprecated
   default DhApiResult<Integer> getDhDepthTextureId() {
      return this.getDhDepthTextureGlId();
   }

   DhApiResult<Integer> getDhDepthTextureGlId();

   DhApiResult<IDhApiBlazeTextureWrapper> getDhDepthTextureBlazeWrapper();

   @Deprecated
   default DhApiResult<Integer> getDhColorTextureId() {
      return this.getDhColorTextureGlId();
   }

   DhApiResult<Integer> getDhColorTextureGlId();

   DhApiResult<IDhApiBlazeTextureWrapper> getDhColorTextureBlazeWrapper();

   DhApiResult<Integer> getDhBlockRatioAtlasTextureGlId();

   DhApiResult<IDhApiBlazeTextureWrapper> getDhBlockRatioAtlasTextureBlazeWrapper();

   void setDeferTransparentRendering(boolean var1);

   boolean getDeferTransparentRendering();

   float getNearClipPlaneDistanceInBlocks(float var1);

   void setUseDhRenderInjections(boolean var1);

   boolean getUseDhRenderInjections();

   void renderLodPass(DhApiMat4f var1, DhApiMat4f var2, float var3, IDhApiLevelWrapper var4, boolean var5) throws RuntimeException;

   void renderVanillaFadePass(DhApiMat4f var1, DhApiMat4f var2, float var3, IDhApiLevelWrapper var4, boolean var5) throws RuntimeException;
}
