package com.seibel.distanthorizons.api.interfaces.render.renderDef;

import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;

public interface IDhApiMetaRenderer {
   void runRenderPassSetup(DhApiRenderParam var1);

   void runRenderPassCleanup(DhApiRenderParam var1);

   void copyToMcTexture(DhApiRenderParam var1);

   void clearDhDepthAndColorTextures(DhApiRenderParam var1);
}
