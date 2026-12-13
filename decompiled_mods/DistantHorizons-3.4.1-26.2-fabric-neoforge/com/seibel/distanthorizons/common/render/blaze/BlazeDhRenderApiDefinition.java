package com.seibel.distanthorizons.common.render.blaze;

import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.api.enums.config.EDhApiRenderingApi;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainVertexFormat;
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
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiTestTriangleRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiVanillaFadeRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiGenericObjectVertexBufferContainer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiTerrainContainerUniformBufferWrapper;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiVertexBufferWrapper;
import com.seibel.distanthorizons.common.render.blaze.objects.BlazeGenericObjectVertexContainer;
import com.seibel.distanthorizons.common.render.blaze.postProcessing.BlazeDhFarFadeRenderer;
import com.seibel.distanthorizons.common.render.blaze.postProcessing.BlazeDhFogRenderer;
import com.seibel.distanthorizons.common.render.blaze.postProcessing.BlazeDhSsaoRenderer;
import com.seibel.distanthorizons.common.render.blaze.postProcessing.BlazeDhTaaRenderer;
import com.seibel.distanthorizons.common.render.blaze.postProcessing.BlazeVanillaFadeRenderer;
import com.seibel.distanthorizons.common.render.blaze.test.BlazeDhTestTriangleRenderer;
import com.seibel.distanthorizons.common.render.blaze.wrappers.buffer.BlazeVertexBufferWrapper;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeBlockTextureAtlas;
import com.seibel.distanthorizons.common.render.blaze.wrappers.uniform.BlazeLodUniformBufferWrapper;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftRenderWrapper;

public class BlazeDhRenderApiDefinition extends AbstractDhApiRenderDefinition {
   private final String engineName;
   private final EDhApiRenderingApi renderApi = MinecraftRenderWrapper.INSTANCE.getMcRenderingApi();

   @Override
   public String getName() {
      return this.engineName;
   }

   @Override
   public EDhApiDepthDirection getDepthDirection() {
      return EDhApiDepthDirection.REVERSE_Z;
   }

   @Override
   public EDhApiDepthRange getDepthRange() {
      return EDhApiDepthRange.ZERO_TO_POS_ONE;
   }

   @Override
   public EDhApiRenderingApi getRenderApi() {
      return this.renderApi;
   }

   @Override
   public boolean isNativeRenderer() {
      return false;
   }

   @Override
   public EDhApiTerrainVertexFormat getTerrainVertexFormat() {
      return EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE_OFFSET;
   }

   @Override
   public int getPriority() {
      return -1;
   }

   public BlazeDhRenderApiDefinition() {
      this.engineName = "Blaze3D: " + this.getRenderApi();
   }

   @Override
   public IDhApiMetaRenderer getMetaRenderer() {
      return BlazeDhMetaRenderer.INSTANCE;
   }

   @Override
   public IDhApiTerrainRenderer getTerrainRenderer() {
      return BlazeDhTerrainRenderer.INSTANCE;
   }

   @Override
   public IDhApiSsaoRenderer getSsaoRenderer() {
      return BlazeDhSsaoRenderer.INSTANCE;
   }

   @Override
   public IDhApiFogRenderer getFogRenderer() {
      return BlazeDhFogRenderer.INSTANCE;
   }

   @Override
   public IDhApiFarFadeRenderer getFarFadeRenderer() {
      return BlazeDhFarFadeRenderer.INSTANCE;
   }

   @Override
   public IDhApiAntiAliasRenderer getAntiAliasRenderer() {
      return BlazeDhTaaRenderer.INSTANCE;
   }

   @Override
   public IDhApiDebugWireframeRenderer getDebugWireframeRenderer() {
      return BlazeDebugWireframeRenderer.INSTANCE;
   }

   @Override
   public IDhApiVanillaFadeRenderer getVanillaFadeRenderer() {
      return BlazeVanillaFadeRenderer.INSTANCE;
   }

   @Override
   public IDhApiTestTriangleRenderer getTestTriangleRenderer() {
      return BlazeDhTestTriangleRenderer.INSTANCE;
   }

   @Override
   public IDhApiGenericRenderer getGenericRenderer() {
      return BlazeDhGenericObjectRenderer.INSTANCE;
   }

   @Override
   public IDhApiBlockTextureAtlas getTextureAtlasWrapper() {
      return BlazeBlockTextureAtlas.INSTANCE;
   }

   @Override
   public IDhApiVertexBufferWrapper createVboWrapper(String name) {
      return new BlazeVertexBufferWrapper(name);
   }

   @Override
   public IDhApiTerrainContainerUniformBufferWrapper createLodContainerUniformWrapper() {
      return new BlazeLodUniformBufferWrapper();
   }

   @Override
   public IDhApiGenericObjectVertexBufferContainer createGenericObjectVboContainer() {
      return new BlazeGenericObjectVertexContainer();
   }
}
