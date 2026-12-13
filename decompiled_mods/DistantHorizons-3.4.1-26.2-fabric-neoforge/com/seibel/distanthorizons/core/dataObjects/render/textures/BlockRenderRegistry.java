package com.seibel.distanthorizons.core.dataObjects.render.textures;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiBlockMaterial;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainVertexFormat;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateTextureAndModelProvider;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import com.seibel.distanthorizons.coreapi.util.TextureUtil;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;

public class BlockRenderRegistry {
   private static final IBlockStateTextureAndModelProvider TEXTURE_AND_MODEL_PROVIDER = SingletonInjector.INSTANCE
      .get(IBlockStateTextureAndModelProvider.class);
   public static final int TILE_BYTE_COUNT = TextureUtil.TEXTURE_WIDTH_AND_HEIGHT * TextureUtil.TEXTURE_WIDTH_AND_HEIGHT * 4;
   public static final int MAX_TILE_COUNT = 65536;
   public static final short UNTEXTURED_ID = 0;
   public static final short FLAT_SET_ID = 0;
   public static final int FLUID_FLOW_TILE_INDEX = 6;
   public static final int GRASS_SIDE_TILE_INDEX = 6;
   public static final int GRASS_OVERLAY_TILE_INDEX = 7;
   public static final BlockRenderRegistry INSTANCE = new BlockRenderRegistry();
   private final ArrayList<byte[]> tilePixelsById = new ArrayList<>();
   private final HashMap<BlockRenderRegistry.ContentKey, Short> tileIdByContent = new HashMap<>();
   private int firstTileIdPendingUpload = 0;
   private final ArrayList<BlockRenderSet> renderSetsById = new ArrayList<>();
   private final ConcurrentHashMap<IBlockStateWrapper, Short> setIdByBlockStateWrapper = new ConcurrentHashMap<>();
   private final HashMap<BlockRenderRegistry.ContentKey, Short> setIdByContent = new HashMap<>();

   private BlockRenderRegistry() {
      byte[] flatPixels = new byte[TILE_BYTE_COUNT];

      for (int i = 0; i < TILE_BYTE_COUNT; i += 4) {
         flatPixels[i] = -128;
         flatPixels[i + 1] = -128;
         flatPixels[i + 2] = -128;
         flatPixels[i + 3] = -1;
      }

      this.tilePixelsById.add(flatPixels);
      this.renderSetsById.add(new BlockRenderSet());
   }

   public short getOrRegisterBlockStateSetId(IBlockStateWrapper blockState, IClientLevelWrapper levelWrapper) {
      Short setId = this.setIdByBlockStateWrapper.get(blockState);
      if (setId == null) {
         setId = this.registerBlockState(blockState, levelWrapper);
      }

      return setId;
   }

   @Nullable
   public synchronized BlockRenderSet getRenderSet(int setId) {
      return setId > 0 && setId < this.renderSetsById.size() ? this.renderSetsById.get(setId) : null;
   }

   private static BlockRenderRegistry.ContentKey createSetContentKey(
      short[] faceTileIds, int[] faceColors, DhBlockModelQuad[] modelQuads, short[] modelQuadTileIds, int[] modelQuadColors, IBlockStateWrapper blockState
   ) {
      int byteCount = 17 + faceTileIds.length * 2 + faceColors.length * 4;

      for (DhBlockModelQuad quad : modelQuads) {
         byteCount += quad.cornerPositions.length * 4 + quad.cornerUvBytes.length + 3 + 4 + 4;
      }

      ByteBuffer buffer = ByteBuffer.allocate(byteCount);
      buffer.putInt(faceTileIds.length);
      buffer.putInt(modelQuads.length);
      buffer.put((byte)(blockState.isWaterlogged() ? 1 : 0));
      buffer.putFloat(blockState.getMaxHorizontalModelOffset());
      buffer.putFloat(blockState.getMaxVerticalModelOffset());

      for (short tileId : faceTileIds) {
         buffer.putShort(tileId);
      }

      for (int color : faceColors) {
         buffer.putInt(color);
      }

      for (int quadIndex = 0; quadIndex < modelQuads.length; quadIndex++) {
         DhBlockModelQuad quad = modelQuads[quadIndex];

         for (int position : quad.cornerPositions) {
            buffer.putInt(position);
         }

         buffer.put(quad.cornerUvBytes);
         buffer.put((byte)(quad.cullDirection != null ? quad.cullDirection.faceIndex : -1));
         buffer.put((byte)quad.shadeDirection.faceIndex);
         buffer.put((byte)(quad.ambientOcclusion ? 1 : 0));
         buffer.putShort(quad.packedNormal);
         buffer.putShort(modelQuadTileIds[quadIndex]);
         buffer.putInt(modelQuadColors[quadIndex]);
      }

      return new BlockRenderRegistry.ContentKey(buffer.array());
   }

   private short registerBlockState(IBlockStateWrapper blockState, IClientLevelWrapper levelWrapper) {
      short[] faceTileIds = new short[6];
      int[] faceColors = new int[6];
      int upAverageColor = 0;
      boolean isFluidBlock = blockState.isLiquid() && !blockState.isWaterlogged();
      boolean needPostTinting = levelWrapper.getBlockNeedsPostTinting(blockState);
      boolean useApiColor = blockState.allowApiColorOverride();
      boolean anyFaceTextured = false;

      for (EDhDirection direction : EDhDirection.ALL) {
         int faceIndex = direction.faceIndex;
         BlockFaceTexture faceTexture = TEXTURE_AND_MODEL_PROVIDER.getFaceTexture(blockState, direction);
         if (faceTexture != null) {
            int averageColor = calculateAverageVisibleColor(faceTexture);
            if (blockState.getMaterialId() == EDhApiBlockMaterial.LEAVES.index && blockState.isFullBlock()) {
               faceTexture = faceTexture.createWithDarkClearPixels();
            }

            faceTileIds[faceIndex] = this.getOrCreateTileId(faceTexture, averageColor);
            boolean faceUsesLodColor = useApiColor || needPostTinting && TEXTURE_AND_MODEL_PROVIDER.isFaceTinted(blockState, direction);
            faceColors[faceIndex] = faceUsesLodColor ? 0 : averageColor;
            if (direction == EDhDirection.UP) {
               upAverageColor = averageColor;
            }
         }

         int upIndex = EDhDirection.UP.faceIndex;
         if (faceTileIds[faceIndex] == 0 && faceTileIds[upIndex] != 0 && direction != EDhDirection.UP && direction != EDhDirection.DOWN) {
            faceTileIds[faceIndex] = faceTileIds[upIndex];
            faceColors[faceIndex] = faceColors[upIndex];
         }

         anyFaceTextured |= faceTileIds[faceIndex] != 0;
      }

      if (!blockState.isRotatedPillar()) {
         faceColors[EDhDirection.UP.faceIndex] = 0;
      }

      BlockFaceTexture flowTexture = isFluidBlock ? TEXTURE_AND_MODEL_PROVIDER.getFaceTexture(blockState, EDhDirection.UP) : null;
      if (flowTexture != null) {
         short sideTileId = this.getOrCreateTileId(flowTexture.createWithQuarterTurns(1), upAverageColor);

         for (EDhDirection direction : EDhDirection.CARDINAL_COMPASS) {
            faceTileIds[direction.faceIndex] = sideTileId;
         }

         faceTileIds = Arrays.copyOf(faceTileIds, 6 + EDhDirection.CARDINAL_COMPASS.length);

         for (EDhDirection direction : EDhDirection.CARDINAL_COMPASS) {
            BlockFaceTexture turnedTexture = flowTexture.createWithQuarterTurns(getFlowQuarterTurns(direction));
            faceTileIds[6 + direction.compassIndex] = this.getOrCreateTileId(turnedTexture, upAverageColor);
         }
      }

      if (blockState.getMaterialId() == EDhApiBlockMaterial.GRASS.index
         || blockState.getMaterialId() == EDhApiBlockMaterial.NETHER_STONE.index && blockState.useBottomTextureForSides()) {
         faceTileIds = Arrays.copyOf(faceTileIds, 8);
         BlockFaceTexture sideTexture = null;
         BlockFaceTexture overlayTexture = null;

         for (DhBlockModelQuad quad : TEXTURE_AND_MODEL_PROVIDER.getModel(blockState)) {
            if (quad.cullDirection == EDhDirection.NORTH) {
               BlockFaceTexture texture = BlockFaceTexture.createTexture(quad.texture.width, quad.texture.height, (int[])quad.texture.argbPixels.clone());
               if (quad.tinted) {
                  overlayTexture = texture;
               } else {
                  sideTexture = texture;
               }
            }
         }

         if (sideTexture != null) {
            int sideColor = ColorUtil.WHITE;
            if (overlayTexture != null) {
               for (int i = 0; i < overlayTexture.argbPixels.length; i++) {
                  if (ColorUtil.getAlpha(overlayTexture.argbPixels[i]) == 0) {
                     overlayTexture.argbPixels[i] = ColorUtil.setAlpha(upAverageColor, 0);
                  }
               }

               faceTileIds[7] = this.getOrCreateTileId(overlayTexture, upAverageColor);
               if (faceTileIds[7] != 0) {
                  for (int i = 0; i < sideTexture.argbPixels.length; i++) {
                     int sideAlpha = ColorUtil.getAlpha(overlayTexture.argbPixels[i]) != 0 ? 0 : 255;
                     sideTexture.argbPixels[i] = ColorUtil.setAlpha(sideTexture.argbPixels[i], sideAlpha);
                  }

                  sideColor = levelWrapper.getDirtBlockColor();
               }
            }

            faceTileIds[6] = this.getOrCreateTileId(sideTexture, sideColor);
         }
      }

      boolean drawModel = Config.Client.Advanced.Graphics.Model.enableBlockModels.get() && usesModel(blockState);
      DhBlockModelQuad[] modelQuads = drawModel ? TEXTURE_AND_MODEL_PROVIDER.getModel(blockState) : new DhBlockModelQuad[0];
      short[] modelQuadTileIds = new short[modelQuads.length];
      int[] modelQuadColors = new int[modelQuads.length];

      for (int quadIndex = 0; quadIndex < modelQuads.length; quadIndex++) {
         BlockFaceTexture quadTexture = modelQuads[quadIndex].texture;
         int averageColor = calculateAverageVisibleColor(quadTexture);
         modelQuadTileIds[quadIndex] = this.getOrCreateTileId(quadTexture, averageColor);
         boolean quadUsesLodColor = useApiColor || needPostTinting && modelQuads[quadIndex].tinted;
         modelQuadColors[quadIndex] = quadUsesLodColor ? 0 : averageColor;
      }

      short setId;
      if (!anyFaceTextured && modelQuads.length == 0) {
         setId = 0;
      } else {
         BlockRenderRegistry.ContentKey contentKey = createSetContentKey(faceTileIds, faceColors, modelQuads, modelQuadTileIds, modelQuadColors, blockState);
         synchronized (this) {
            Short sameContentSetId = this.setIdByContent.get(contentKey);
            if (sameContentSetId != null) {
               setId = sameContentSetId;
            } else if (this.renderSetsById.size() >= 65536) {
               setId = 0;
            } else {
               setId = (short)this.renderSetsById.size();
               this.renderSetsById.add(new BlockRenderSet(faceTileIds, faceColors, modelQuads, modelQuadTileIds, modelQuadColors, blockState));
               this.setIdByContent.put(contentKey, setId);
            }
         }
      }

      Short existingSetId = this.setIdByBlockStateWrapper.putIfAbsent(blockState, setId);
      return existingSetId != null ? existingSetId : setId;
   }

   private static int getFlowQuarterTurns(EDhDirection flowDirection) {
      switch (flowDirection) {
         case SOUTH:
            return 1;
         case EAST:
            return 2;
         case NORTH:
            return 3;
         default:
            return 0;
      }
   }

   public static boolean usesModel(IBlockStateWrapper blockState) {
      return (!blockState.isFullBlock() || blockState.allowApiModelOverride())
         && (!blockState.isLiquid() || blockState.isWaterlogged())
         && (blockState.isSolid() || Config.Client.Advanced.Graphics.Model.enableNonCollidingBlockModels.get())
         && blockState.renderModel()
         && TEXTURE_AND_MODEL_PROVIDER.getModel(blockState).length != 0;
   }

   public static boolean modelsDrawnAtDetailLevel(byte dataDetailLevel, AbstractDhApiRenderDefinition renderDefinition) {
      return Config.Client.Advanced.Graphics.Model.enableBlockModels.get()
         && dataDetailLevel == 0
         && renderDefinition.getTerrainVertexFormat() == EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE_OFFSET;
   }

   private synchronized short getOrCreateTileId(BlockFaceTexture faceTexture, int averageColor) {
      byte[] ratioPixels = convertColorsToDifferenceRatios(faceTexture, averageColor);
      if (ratioPixels == null) {
         return 0;
      }

      BlockRenderRegistry.ContentKey key = new BlockRenderRegistry.ContentKey(ratioPixels);
      Short existingId = this.tileIdByContent.get(key);
      if (existingId != null) {
         return existingId;
      }

      if (this.tilePixelsById.size() >= 65536) {
         return 0;
      }

      short newId = (short)this.tilePixelsById.size();
      this.tilePixelsById.add(ratioPixels);
      this.tileIdByContent.put(key, newId);
      return newId;
   }

   public static int calculateAverageVisibleColor(BlockFaceTexture faceTexture) {
      int[] argbPixels = faceTexture.argbPixels;
      long redSum = 0L;
      long greenSum = 0L;
      long blueSum = 0L;
      int visibleCount = 0;

      for (int i = 0; i < argbPixels.length; i++) {
         if (ColorUtil.getAlpha(argbPixels[i]) != 0) {
            redSum += ColorUtil.getRed(argbPixels[i]);
            greenSum += ColorUtil.getGreen(argbPixels[i]);
            blueSum += ColorUtil.getBlue(argbPixels[i]);
            visibleCount++;
         }
      }

      return visibleCount == 0
         ? ColorUtil.INVISIBLE
         : ColorUtil.rgbToInt((int)(redSum / visibleCount), (int)(greenSum / visibleCount), (int)(blueSum / visibleCount));
   }

   private static byte[] convertColorsToDifferenceRatios(BlockFaceTexture faceTexture, int averageColor) {
      int[] argbPixels = faceTexture.argbPixels;
      if (ColorUtil.getAlpha(averageColor) == 0) {
         return null;
      }

      float averageRed = Math.max(ColorUtil.getRed(averageColor), 1.0F);
      float averageGreen = Math.max(ColorUtil.getGreen(averageColor), 1.0F);
      float averageBlue = Math.max(ColorUtil.getBlue(averageColor), 1.0F);
      byte[] uploadPixels = new byte[TILE_BYTE_COUNT];
      boolean anyPixelDiffersFromAverage = false;

      for (int v = 0; v < TextureUtil.TEXTURE_WIDTH_AND_HEIGHT; v++) {
         for (int u = 0; u < TextureUtil.TEXTURE_WIDTH_AND_HEIGHT; u++) {
            int sourceIndex = v * faceTexture.height / TextureUtil.TEXTURE_WIDTH_AND_HEIGHT * faceTexture.width
               + u * faceTexture.width / TextureUtil.TEXTURE_WIDTH_AND_HEIGHT;
            int argb = argbPixels[sourceIndex];
            byte red;
            byte green;
            byte blue;
            byte alpha;
            if (faceTexture.uploadAsColorRatio) {
               red = encodeRatio(ColorUtil.getRed(argb), averageRed);
               green = encodeRatio(ColorUtil.getGreen(argb), averageGreen);
               blue = encodeRatio(ColorUtil.getBlue(argb), averageBlue);
               alpha = (byte)ColorUtil.getAlpha(argb);
            } else {
               red = (byte)ColorUtil.getRed(argb);
               green = (byte)ColorUtil.getGreen(argb);
               blue = (byte)ColorUtil.getBlue(argb);
               alpha = (byte)ColorUtil.getAlpha(argb);
            }

            int outIndex = TextureUtil.getPixelIndex(u, v) * 4;
            uploadPixels[outIndex] = red;
            uploadPixels[outIndex + 1] = green;
            uploadPixels[outIndex + 2] = blue;
            uploadPixels[outIndex + 3] = alpha;
            if (alpha != 0) {
               byte averageGray = -128;
               anyPixelDiffersFromAverage |= red != averageGray || green != averageGray || blue != averageGray;
            } else {
               anyPixelDiffersFromAverage = true;
            }
         }
      }

      return anyPixelDiffersFromAverage ? uploadPixels : null;
   }

   private static byte encodeRatio(int channel, float average) {
      int encoded = Math.round(channel / average * 127.5F);
      return (byte)Math.min(encoded, 255);
   }

   public synchronized BlockRenderRegistry.PendingTiles getAndClearPendingUploadTiles() {
      int firstId = this.firstTileIdPendingUpload;
      int tileCount = this.tilePixelsById.size() - firstId;
      if (tileCount <= 0) {
         return null;
      }

      byte[][] pixelArrays = new byte[tileCount][];

      for (int i = 0; i < tileCount; i++) {
         pixelArrays[i] = this.tilePixelsById.get(firstId + i);
      }

      this.firstTileIdPendingUpload = this.tilePixelsById.size();
      return new BlockRenderRegistry.PendingTiles(firstId, pixelArrays);
   }

   public synchronized int getTileCount() {
      return this.tilePixelsById.size();
   }

   public synchronized void resetPendingUploads() {
      this.firstTileIdPendingUpload = 0;
   }

   public synchronized void clear() {
      this.setIdByBlockStateWrapper.clear();
      BlockRenderSet flatSet = this.renderSetsById.get(0);
      this.renderSetsById.clear();
      this.renderSetsById.add(flatSet);
      this.setIdByContent.clear();
      this.tileIdByContent.clear();
      byte[] flatTile = this.tilePixelsById.get(0);
      this.tilePixelsById.clear();
      this.tilePixelsById.add(flatTile);
      this.firstTileIdPendingUpload = 0;
      IBlockStateTextureAndModelProvider textureAndModelProvider = SingletonInjector.INSTANCE.get(IBlockStateTextureAndModelProvider.class);
      if (textureAndModelProvider != null) {
         textureAndModelProvider.clear();
      }
   }

   static class ContentKey {
      private final byte[] content;
      private final int hash;

      public ContentKey(byte[] content) {
         this.content = content;
         this.hash = Arrays.hashCode(content);
      }

      @Override
      public int hashCode() {
         return this.hash;
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else {
            return !(obj instanceof BlockRenderRegistry.ContentKey) ? false : Arrays.equals(this.content, ((BlockRenderRegistry.ContentKey)obj).content);
         }
      }
   }

   public static class PendingTiles {
      public final int firstTileId;
      public final byte[][] tilePixels;

      public PendingTiles(int firstTileId, byte[][] tilePixels) {
         this.firstTileId = firstTileId;
         this.tilePixels = tilePixels;
      }
   }
}
