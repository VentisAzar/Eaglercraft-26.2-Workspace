package com.seibel.distanthorizons.api.interfaces.render.renderDef;

import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.api.objects.render.IDebugBox;

public interface IDhApiDebugWireframeRenderer {
   void beginRenderBatch(DhApiRenderParam var1);

   void renderBox(IDebugBox var1);

   void endRenderBatch(DhApiRenderParam var1);
}
