package com.seibel.distanthorizons.api.interfaces.config.client;

import com.seibel.distanthorizons.api.interfaces.config.IDhApiConfigGroup;
import com.seibel.distanthorizons.api.interfaces.config.IDhApiConfigValue;

public interface IDhApiTextureConfig extends IDhApiConfigGroup {
   IDhApiConfigValue<Boolean> texturesEnabled();

   IDhApiConfigValue<Integer> maxTexturedLodDetailLevel();

   IDhApiConfigValue<String> blocksDontRenderTextureCsv();

   IDhApiConfigValue<String> blocksDontUseSideTextureCsv();

   IDhApiConfigValue<String> blockTagsDontUseSideTextureCsv();

   IDhApiConfigValue<String> blocksAlwaysRasterizeTextureCsv();
}
