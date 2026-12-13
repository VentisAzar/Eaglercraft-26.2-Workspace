package com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor;

import java.awt.Color;

public interface IAngelicaAccessor extends IModAccessor {
   Color getFogColor();

   int getDepthTextureId();

   boolean canDoFadeShader();
}
