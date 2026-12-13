package com.seibel.distanthorizons.common.render.openGl;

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
import com.seibel.distanthorizons.common.render.openGl.generic.GlGenericObjectRenderer;
import com.seibel.distanthorizons.common.render.openGl.generic.GlGenericObjectVertexContainer;
import com.seibel.distanthorizons.common.render.openGl.glObject.GlDummyUniformData;
import com.seibel.distanthorizons.common.render.openGl.glObject.buffer.GLVertexBuffer;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.antialiasing.GlDhTaaRenderer;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.fade.GlDhFarFadeRenderer;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.fade.GlVanillaFadeRenderer;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.fog.GlDhFogRenderer;
import com.seibel.distanthorizons.common.render.openGl.postProcessing.ssao.GlDhSSAORenderer;
import com.seibel.distanthorizons.common.render.openGl.terrain.GlBlockTextureAtlas;
import com.seibel.distanthorizons.common.render.openGl.test.GlTestTriangleRenderer;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IIrisAccessor;

public class GlDhRenderApiDefinition extends AbstractDhApiRenderDefinition {
   private static final IIrisAccessor IRIS_ACCESSOR = ModAccessorInjector.INSTANCE.get(IIrisAccessor.class);

   @Override
   public String getName() {
      return "OpenGL";
   }

   @Override
   public EDhApiDepthDirection getDepthDirection() {
      return IRIS_ACCESSOR != null && IRIS_ACCESSOR.isShaderPackInUse() && !IRIS_ACCESSOR.isReverseZDuringShaders()
         ? EDhApiDepthDirection.FORWARD_Z
         : EDhApiDepthDirection.REVERSE_Z;
   }

   @Override
   public EDhApiDepthRange getDepthRange() {
      return EDhApiDepthRange.ZERO_TO_POS_ONE;
   }

   @Override
   public EDhApiRenderingApi getRenderApi() {
      return EDhApiRenderingApi.OPEN_GL;
   }

   @Override
   public boolean isNativeRenderer() {
      return true;
   }

   @Override
   public EDhApiTerrainVertexFormat getTerrainVertexFormat() {
      boolean shaderPackInUse = IRIS_ACCESSOR != null && IRIS_ACCESSOR.isShaderPackInUse();
      return shaderPackInUse
         ? EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE
         : EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE_OFFSET;
   }

   @Override
   public int getPriority() {
      return -1;
   }

   @Override
   public IDhApiMetaRenderer getMetaRenderer() {
      return GlDhMetaRenderer.INSTANCE;
   }

   @Override
   public IDhApiTerrainRenderer getTerrainRenderer() {
      return GlDhTerrainRenderer.INSTANCE;
   }

   @Override
   public IDhApiSsaoRenderer getSsaoRenderer() {
      return GlDhSSAORenderer.INSTANCE;
   }

   @Override
   public IDhApiFogRenderer getFogRenderer() {
      return GlDhFogRenderer.INSTANCE;
   }

   @Override
   public IDhApiFarFadeRenderer getFarFadeRenderer() {
      return GlDhFarFadeRenderer.INSTANCE;
   }

   @Override
   public IDhApiAntiAliasRenderer getAntiAliasRenderer() {
      return GlDhTaaRenderer.INSTANCE;
   }

   @Override
   public IDhApiDebugWireframeRenderer getDebugWireframeRenderer() {
      return GlDhDebugWireframeRenderer.INSTANCE;
   }

   @Override
   public IDhApiVanillaFadeRenderer getVanillaFadeRenderer() {
      return GlVanillaFadeRenderer.INSTANCE;
   }

   @Override
   public IDhApiTestTriangleRenderer getTestTriangleRenderer() {
      return GlTestTriangleRenderer.INSTANCE;
   }

   @Override
   public IDhApiGenericRenderer getGenericRenderer() {
      return GlGenericObjectRenderer.INSTANCE;
   }

   @Override
   public IDhApiBlockTextureAtlas getTextureAtlasWrapper() {
      return GlBlockTextureAtlas.INSTANCE;
   }

   @Override
   public IDhApiVertexBufferWrapper createVboWrapper(String name) {
      return new GLVertexBuffer();
   }

   @Override
   public IDhApiTerrainContainerUniformBufferWrapper createLodContainerUniformWrapper() {
      return new GlDummyUniformData();
   }

   @Override
   public IDhApiGenericObjectVertexBufferContainer createGenericObjectVboContainer() {
      return new GlGenericObjectVertexContainer();
   }
}
