package com.seibel.distanthorizons.core.render;

import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiBlockTextureAtlas;
import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockRenderRegistry;
import com.seibel.distanthorizons.core.util.LodUtil;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListCheckout;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListPool;
import com.seibel.distanthorizons.coreapi.util.TextureUtil;
import java.nio.Buffer;
import java.nio.ByteBuffer;

public class DhBlockTextureAtlasUploadHandler {
   public static final int TILES_PER_ROW = 256;
   protected static final int ALLOCATION_ROW_COUNT = 16;
   protected static final PhantomArrayListPool ARRAY_LIST_POOL = new PhantomArrayListPool("BlockTextureAtlas");
   protected int allocatedTileCount = 0;
   protected int uploadedTileCount = 0;
   protected boolean atlasCreated = false;
   protected final IDhApiBlockTextureAtlas textureAtlasWrapper;

   public DhBlockTextureAtlasUploadHandler(IDhApiBlockTextureAtlas textureAtlasWrapper) {
      this.textureAtlasWrapper = textureAtlasWrapper;
   }

   public void uploadPendingTiles() {
      if (!this.atlasCreated) {
         this.atlasCreated = true;
         this.growAtlas(1);
      }

      int totalTileCount = BlockRenderRegistry.INSTANCE.getTileCount();
      if (totalTileCount != this.uploadedTileCount) {
         if (totalTileCount > this.allocatedTileCount) {
            this.growAtlas(totalTileCount);
         }

         BlockRenderRegistry.PendingTiles pendingTiles = BlockRenderRegistry.INSTANCE.getAndClearPendingUploadTiles();
         if (pendingTiles != null) {
            PhantomArrayListCheckout checkout = ARRAY_LIST_POOL.checkoutByteBuffers(1);

            try {
               this.textureAtlasWrapper.beforeWriteToTexture();
               ByteBuffer pixelBuffer = checkout.getByteBuffer(0, BlockRenderRegistry.TILE_BYTE_COUNT);

               for (int i = 0; i < pendingTiles.tilePixels.length; i++) {
                  byte[] tilePixels = pendingTiles.tilePixels[i];
                  if (tilePixels.length == 0) {
                     LodUtil.assertNotReach("Tiles should never have zero pixels, a static setup may be happening in the wrong order.");
                  }

                  ((Buffer)pixelBuffer).clear();
                  pixelBuffer.put(tilePixels);
                  ((Buffer)pixelBuffer).flip();
                  int tileId = pendingTiles.firstTileId + i;
                  int destinationX = tileId % 256 * TextureUtil.TEXTURE_WIDTH_AND_HEIGHT;
                  int destinationY = tileId / 256 * TextureUtil.TEXTURE_WIDTH_AND_HEIGHT;
                  this.textureAtlasWrapper
                     .writeToTexture(pixelBuffer, destinationX, destinationY, TextureUtil.TEXTURE_WIDTH_AND_HEIGHT, TextureUtil.TEXTURE_WIDTH_AND_HEIGHT);
               }

               this.textureAtlasWrapper.afterWriteToTexture();
            } catch (Throwable var11) {
               if (checkout != null) {
                  try {
                     checkout.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }
               }

               throw var11;
            }

            if (checkout != null) {
               checkout.close();
            }

            this.uploadedTileCount = pendingTiles.firstTileId + pendingTiles.tilePixels.length;
         }
      }
   }

   private void growAtlas(int minTileCount) {
      int newRowCount = Math.max(this.allocatedTileCount / 256, 16);

      while (newRowCount * 256 < minTileCount) {
         newRowCount *= 2;
      }

      int width = 256 * TextureUtil.TEXTURE_WIDTH_AND_HEIGHT;
      int height = newRowCount * TextureUtil.TEXTURE_WIDTH_AND_HEIGHT;
      this.textureAtlasWrapper.tryCreateOrResize(width, height);
      this.allocatedTileCount = newRowCount * 256;
      this.uploadedTileCount = 0;
      BlockRenderRegistry.INSTANCE.resetPendingUploads();
   }
}
