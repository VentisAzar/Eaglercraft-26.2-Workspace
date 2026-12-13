package com.seibel.distanthorizons.api.objects.render;

import com.seibel.distanthorizons.api.objects.math.DhApiVec3f;
import java.awt.Color;

public interface IDebugBox {
   DhApiVec3f getMinPos();

   DhApiVec3f getMaxPos();

   Color getColor();
}
