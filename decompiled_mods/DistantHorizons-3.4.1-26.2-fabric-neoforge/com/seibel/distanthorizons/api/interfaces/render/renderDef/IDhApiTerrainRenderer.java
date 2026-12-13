package com.seibel.distanthorizons.api.interfaces.render.renderDef;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainRenderPass;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiTerrainBufferContainer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.api.objects.util.IDhApiReadOnlyList;

public interface IDhApiTerrainRenderer {
   void render(DhApiRenderParam var1, EDhApiTerrainRenderPass var2, IDhApiReadOnlyList<? extends IDhApiTerrainBufferContainer> var3);
}
