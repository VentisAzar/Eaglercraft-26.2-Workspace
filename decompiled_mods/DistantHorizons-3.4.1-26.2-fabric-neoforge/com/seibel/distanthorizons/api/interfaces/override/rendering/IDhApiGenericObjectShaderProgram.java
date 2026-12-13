package com.seibel.distanthorizons.api.interfaces.override.rendering;

import com.seibel.distanthorizons.api.interfaces.override.IDhApiOverrideable;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiRenderableBoxGroup;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.api.objects.math.DhApiVec3d;
import com.seibel.distanthorizons.api.objects.render.DhApiRenderableBox;
import com.seibel.distanthorizons.api.objects.render.DhApiRenderableBoxGroupShading;

public interface IDhApiGenericObjectShaderProgram extends IDhApiOverrideable {
   boolean overrideThisFrame();

   int getId();

   void free();

   void bind(DhApiRenderParam var1);

   void unbind();

   void bindVertexBuffer(int var1);

   void fillIndirectUniformData(DhApiRenderParam var1, DhApiRenderableBoxGroupShading var2, IDhApiRenderableBoxGroup var3, DhApiVec3d var4);

   void fillSharedDirectUniformData(DhApiRenderParam var1, DhApiRenderableBoxGroupShading var2, IDhApiRenderableBoxGroup var3, DhApiVec3d var4);

   void fillDirectUniformData(DhApiRenderParam var1, IDhApiRenderableBoxGroup var2, DhApiRenderableBox var3, DhApiVec3d var4);
}
