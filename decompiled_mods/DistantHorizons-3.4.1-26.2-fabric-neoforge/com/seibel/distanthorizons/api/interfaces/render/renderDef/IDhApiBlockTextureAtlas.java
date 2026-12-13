package com.seibel.distanthorizons.api.interfaces.render.renderDef;

import java.nio.ByteBuffer;

public interface IDhApiBlockTextureAtlas {
   void writeToTexture(ByteBuffer var1, int var2, int var3, int var4, int var5);

   void tryCreateOrResize(int var1, int var2);

   void beforeWriteToTexture();

   void afterWriteToTexture();
}
