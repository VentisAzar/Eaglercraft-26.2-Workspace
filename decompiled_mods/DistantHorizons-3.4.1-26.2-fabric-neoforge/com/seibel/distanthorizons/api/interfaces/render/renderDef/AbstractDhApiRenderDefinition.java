package com.seibel.distanthorizons.api.interfaces.render.renderDef;

import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.api.enums.config.EDhApiRenderingApi;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainVertexFormat;
import com.seibel.distanthorizons.api.interfaces.override.IDhApiOverrideable;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiGenericObjectVertexBufferContainer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiTerrainContainerUniformBufferWrapper;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiVertexBufferWrapper;

public abstract class AbstractDhApiRenderDefinition implements IDhApiOverrideable {
   public abstract String getName();

   public abstract EDhApiDepthDirection getDepthDirection();

   public abstract EDhApiDepthRange getDepthRange();

   public abstract EDhApiRenderingApi getRenderApi();

   public abstract boolean isNativeRenderer();

   public EDhApiTerrainVertexFormat getTerrainVertexFormat() {
      return EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE;
   }

   public abstract IDhApiMetaRenderer getMetaRenderer();

   public abstract IDhApiTerrainRenderer getTerrainRenderer();

   public abstract IDhApiSsaoRenderer getSsaoRenderer();

   public abstract IDhApiFogRenderer getFogRenderer();

   public abstract IDhApiFarFadeRenderer getFarFadeRenderer();

   public abstract IDhApiAntiAliasRenderer getAntiAliasRenderer();

   public abstract IDhApiDebugWireframeRenderer getDebugWireframeRenderer();

   public abstract IDhApiVanillaFadeRenderer getVanillaFadeRenderer();

   public abstract IDhApiTestTriangleRenderer getTestTriangleRenderer();

   public abstract IDhApiGenericRenderer getGenericRenderer();

   public abstract IDhApiBlockTextureAtlas getTextureAtlasWrapper();

   public abstract IDhApiVertexBufferWrapper createVboWrapper(String var1);

   public abstract IDhApiTerrainContainerUniformBufferWrapper createLodContainerUniformWrapper();

   public abstract IDhApiGenericObjectVertexBufferContainer createGenericObjectVboContainer();
}
