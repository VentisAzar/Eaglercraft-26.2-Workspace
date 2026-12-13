package com.seibel.distanthorizons.core.wrapperInterfaces.block;

import com.seibel.distanthorizons.api.interfaces.block.IDhApiBlockStateWrapper;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import java.awt.Color;

public interface IBlockStateWrapper extends IDhApiBlockStateWrapper {
   @Override
   String getSerialString();

   @Override
   int getOpacity();

   int getLightEmission();

   @Override
   byte getMaterialId();

   boolean isBeaconBlock();

   boolean isBeaconTintBlock();

   boolean allowsBeaconBeamPassage();

   boolean isBeaconBaseBlock();

   boolean isIceBlock();

   int getFluidAmount();

   boolean isWaterlogged();

   boolean isRotatedPillar();

   boolean isFullBlock();

   boolean isFaceFull(EDhDirection var1);

   float getMaxHorizontalModelOffset();

   float getMaxVerticalModelOffset();

   boolean renderTexture();

   boolean renderModel();

   boolean useBottomTextureForSides();

   boolean alwaysRasterizeTexture();

   boolean allowApiColorOverride();

   boolean allowApiTextureOverride();

   boolean allowApiModelOverride();

   Color getMapColor();

   Color getBeaconTintColor();
}
