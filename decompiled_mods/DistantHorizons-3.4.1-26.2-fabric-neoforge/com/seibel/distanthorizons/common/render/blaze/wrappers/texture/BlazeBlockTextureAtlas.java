package com.seibel.distanthorizons.common.render.blaze.wrappers.texture;

import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiBlockTextureAtlas;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListCheckout;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListPool;
import com.seibel.distanthorizons.coreapi.util.BitShiftUtil;
import com.seibel.distanthorizons.coreapi.util.TextureUtil;
import java.nio.ByteBuffer;

public class BlazeBlockTextureAtlas implements IDhApiBlockTextureAtlas {
   public static final BlazeBlockTextureAtlas INSTANCE = new BlazeBlockTextureAtlas();
   private final BlazeTextureWrapper textureWrapper = BlazeTextureWrapper.createTextureAtlas("BlockTextureAtlas");
   private static final PhantomArrayListPool ARRAY_LIST_POOL = new PhantomArrayListPool("BlazeTextureAtlas");

   private BlazeBlockTextureAtlas() {
   }

   @Override
   public void tryCreateOrResize(int width, int height) {
      this.textureWrapper.tryCreateOrResize(width, height);
   }

   public BlazeTextureWrapper getTextureWrapper() {
      return this.textureWrapper;
   }

   @Override
   public void beforeWriteToTexture() {
   }

   @Override
   public void writeToTexture(ByteBuffer pixelBuffer, int destinationX, int destinationY, int tileWidth, int tileHeight) {
      if (tileWidth != tileHeight) {
         throw new IllegalArgumentException("Mip maps require textures be a square, width: [" + tileWidth + "], height: [" + tileHeight + "].");
      }

      int size = TextureUtil.TEXTURE_WIDTH_AND_HEIGHT;
      int mipLevel = 0;
      ByteBuffer currentLevelData = pixelBuffer;

      try (PhantomArrayListCheckout checkout = ARRAY_LIST_POOL.checkoutByteBuffers(1)) {
         do {
            this.textureWrapper
               .writeToTexture(
                  currentLevelData,
                  BitShiftUtil.divideByPowerOfTwo(destinationX, mipLevel),
                  BitShiftUtil.divideByPowerOfTwo(destinationY, mipLevel),
                  mipLevel,
                  size,
                  size
               );
            currentLevelData = this.generateNextMipLevel(currentLevelData, size, checkout);
            size /= 2;
            mipLevel++;
         } while (size >= 1);
      }
   }

   private ByteBuffer generateNextMipLevel(ByteBuffer sourceData, int sourceSize, PhantomArrayListCheckout checkout) {
      int textureWidthHeight = sourceSize / 2;
      ByteBuffer mipData = checkout.getByteBuffer(0, textureWidthHeight * textureWidthHeight * 4);

      for (int v = 0; v < textureWidthHeight; v++) {
         for (int u = 0; u < textureWidthHeight; u++) {
            int sourceU = u * 2;
            int sourceV = v * 2;
            int index00 = (sourceV * sourceSize + sourceU) * 4;
            int index10 = (sourceV * sourceSize + sourceU + 1) * 4;
            int index01 = ((sourceV + 1) * sourceSize + sourceU) * 4;
            int index11 = ((sourceV + 1) * sourceSize + sourceU + 1) * 4;

            for (int channelIndex = 0; channelIndex < 4; channelIndex++) {
               int sum = (sourceData.get(index00 + channelIndex) & 255)
                  + (sourceData.get(index10 + channelIndex) & 255)
                  + (sourceData.get(index01 + channelIndex) & 255)
                  + (sourceData.get(index11 + channelIndex) & 255);
               mipData.put((byte)(sum / 4));
            }
         }
      }

      mipData.flip();
      return mipData;
   }

   @Override
   public void afterWriteToTexture() {
   }
}
