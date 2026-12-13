package com.seibel.distanthorizons.common.render.openGl;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainRenderPass;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiTerrainRenderer;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiTerrainBufferContainer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.api.objects.util.IDhApiReadOnlyList;
import com.seibel.distanthorizons.common.render.openGl.terrain.GlDhTerrainShaderProgram;
import com.seibel.distanthorizons.core.render.RenderParam;

public class GlDhTerrainRenderer implements IDhApiTerrainRenderer {
   public static final GlDhTerrainRenderer INSTANCE = new GlDhTerrainRenderer();
   private GlDhTerrainShaderProgram terrainShaderProgram = null;

   private GlDhTerrainRenderer() {
   }

   public GlDhTerrainShaderProgram getTerrainShaderProgram() {
      if (this.terrainShaderProgram == null) {
         this.terrainShaderProgram = new GlDhTerrainShaderProgram();
      }

      return this.terrainShaderProgram;
   }

   @Override
   public void render(
      DhApiRenderParam apiRenderEventParam, EDhApiTerrainRenderPass renderPass, IDhApiReadOnlyList<? extends IDhApiTerrainBufferContainer> bufferContainers
   ) {
      RenderParam renderEventParam = (RenderParam)apiRenderEventParam;
      this.getTerrainShaderProgram();
      this.terrainShaderProgram.tryInit();
      this.terrainShaderProgram.render(renderEventParam, renderPass, bufferContainers);
   }
}
