package com.seibel.distanthorizons.api.interfaces.render;

import com.seibel.distanthorizons.api.objects.math.DhApiVec3d;
import com.seibel.distanthorizons.api.objects.render.DhApiRenderableBox;
import com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection.IBindable;
import java.util.List;

public interface IDhApiCustomRenderObjectFactory extends IBindable {
   IDhApiRenderableBoxGroup createForSingleBox(String var1, DhApiRenderableBox var2) throws IllegalArgumentException;

   IDhApiRenderableBoxGroup createRelativePositionedGroup(String var1, DhApiVec3d var2, List<DhApiRenderableBox> var3);

   IDhApiRenderableBoxGroup createAbsolutePositionedGroup(String var1, List<DhApiRenderableBox> var2);
}
