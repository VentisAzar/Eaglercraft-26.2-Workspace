package com.seibel.distanthorizons.core.api.external.methods.config.client;

import com.seibel.distanthorizons.api.interfaces.config.IDhApiConfigValue;
import com.seibel.distanthorizons.api.interfaces.config.client.IDhApiTextureConfig;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.config.api.DhApiConfigValue;

public class DhApiTextureConfig implements IDhApiTextureConfig {
   public static DhApiTextureConfig INSTANCE = new DhApiTextureConfig();

   private DhApiTextureConfig() {
   }

   @Override
   public IDhApiConfigValue<Boolean> texturesEnabled() {
      return new DhApiConfigValue<>(Config.Client.Advanced.Graphics.Texture.enableTexturedLods);
   }

   @Override
   public IDhApiConfigValue<Integer> maxTexturedLodDetailLevel() {
      return new DhApiConfigValue<>(Config.Client.Advanced.Graphics.Texture.maxTexturedLodDetailLevel);
   }

   @Override
   public IDhApiConfigValue<String> blocksDontRenderTextureCsv() {
      return new DhApiConfigValue<>(Config.Client.Advanced.Graphics.Texture.blocksDontRenderTextureCsv);
   }

   @Override
   public IDhApiConfigValue<String> blocksDontUseSideTextureCsv() {
      return new DhApiConfigValue<>(Config.Client.Advanced.Graphics.Texture.blocksDontUseSideTextureCsv);
   }

   @Override
   public IDhApiConfigValue<String> blockTagsDontUseSideTextureCsv() {
      return new DhApiConfigValue<>(Config.Client.Advanced.Graphics.Texture.blockTagsDontUseSideTextureCsv);
   }

   @Override
   public IDhApiConfigValue<String> blocksAlwaysRasterizeTextureCsv() {
      return new DhApiConfigValue<>(Config.Client.Advanced.Graphics.Texture.blocksAlwaysRasterizeTextureCsv);
   }
}
