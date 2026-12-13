package com.seibel.distanthorizons.api.interfaces.render.renderDef;

import com.seibel.distanthorizons.api.interfaces.render.IDhApiRenderableBoxGroup;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;

public interface IDhApiGenericRenderer extends AutoCloseable {
   void preRender(DhApiRenderParam var1);

   void render(DhApiRenderParam var1, IDhApiRenderableBoxGroup var2);

   void postRender(DhApiRenderParam var1);

   @Override
   void close();
}
