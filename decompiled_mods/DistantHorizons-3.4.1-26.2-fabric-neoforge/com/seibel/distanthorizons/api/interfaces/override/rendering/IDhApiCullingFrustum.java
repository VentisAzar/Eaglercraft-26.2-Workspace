package com.seibel.distanthorizons.api.interfaces.override.rendering;

import com.seibel.distanthorizons.api.interfaces.override.IDhApiOverrideable;
import com.seibel.distanthorizons.api.objects.math.DhApiMat4f;

public interface IDhApiCullingFrustum extends IDhApiOverrideable {
   void update(int var1, int var2, DhApiMat4f var3);

   boolean intersects(int var1, int var2, int var3, int var4);
}
