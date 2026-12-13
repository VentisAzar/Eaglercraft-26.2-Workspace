package com.seibel.distanthorizons.api.interfaces.render;

import com.seibel.distanthorizons.api.interfaces.render.renderDef.objects.IDhApiGenericObjectVertexBufferContainer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.api.objects.math.DhApiVec3d;
import com.seibel.distanthorizons.api.objects.render.DhApiRenderableBox;
import com.seibel.distanthorizons.api.objects.render.DhApiRenderableBoxGroupShading;
import java.util.List;
import java.util.function.Consumer;

public interface IDhApiRenderableBoxGroup extends List<DhApiRenderableBox> {
   long getId();

   String getResourceLocationNamespace();

   String getResourceLocationPath();

   void setActive(boolean var1);

   boolean isActive();

   void setSsaoEnabled(boolean var1);

   boolean isSsaoEnabled();

   void setOriginBlockPos(DhApiVec3d var1);

   DhApiVec3d getOriginBlockPos();

   void setPreRenderFunc(Consumer<DhApiRenderParam> var1);

   void setPostRenderFunc(Consumer<DhApiRenderParam> var1);

   void triggerBoxChange();

   void setSkyLight(int var1);

   int getSkyLight();

   void setBlockLight(int var1);

   int getBlockLight();

   void setShading(DhApiRenderableBoxGroupShading var1);

   DhApiRenderableBoxGroupShading getShading();

   IDhApiGenericObjectVertexBufferContainer getRenderVertexBufferContainer();
}
