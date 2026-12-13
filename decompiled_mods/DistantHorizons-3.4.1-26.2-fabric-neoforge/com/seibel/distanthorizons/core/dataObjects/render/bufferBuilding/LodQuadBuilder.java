package com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding;

import com.seibel.distanthorizons.api.enums.config.EDhApiGrassSideRendering;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiBlockMaterial;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiDebugRendering;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainVertexFormat;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockRenderSet;
import com.seibel.distanthorizons.core.dataObjects.render.textures.DhBlockModelQuad;
import com.seibel.distanthorizons.core.dataObjects.render.textures.SideShape;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.ByteBufferCheckoutWrapper;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListCheckout;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListPool;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import it.unimi.dsi.fastutil.longs.LongArrays;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Objects;
import org.jetbrains.annotations.Nullable;

public class LodQuadBuilder implements AutoCloseable {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final ThreadLocal<LodQuadBuilder> THREAD_LOCAL = ThreadLocal.withInitial(LodQuadBuilder::new);
   public static final PhantomArrayListPool ARRAY_LIST_POOL = new PhantomArrayListPool("LodQuadBuilder");
   public static final int BYTES_PER_VERTEX = EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE.bytesPerVertex;
   public static final int BYTES_PER_QUAD = BYTES_PER_VERTEX * 4;
   private static final byte VERTEX_UV_FLAG = 1;
   private static final byte BOX_FACE_UV_FLAG = 0;
   private static final byte FLAT_NEAR_SIDE_FLAG = 2;
   public static final int[][][] DIRECTION_VERTEX_IBO_QUAD = new int[][][]{
      {{1, 0}, {1, 1}, {0, 1}, {0, 0}},
      {{0, 0}, {0, 1}, {1, 1}, {1, 0}},
      {{0, 0}, {0, 1}, {1, 1}, {1, 0}},
      {{1, 0}, {1, 1}, {0, 1}, {0, 0}},
      {{0, 0}, {1, 0}, {1, 1}, {0, 1}},
      {{0, 1}, {1, 1}, {1, 0}, {0, 0}}
   };
   private final ArrayList<BufferQuad>[] opaqueQuads = new ArrayList[6];
   private final ArrayList<BufferQuad>[] transparentQuads = new ArrayList[6];
   private final ArrayList<BufferQuad> opaqueModelQuads = new ArrayList<>();
   private final ArrayList<BufferQuad> transparentModelQuads = new ArrayList<>();
   private final ArrayList<BufferQuad> modelQuadsWithoutSsao = new ArrayList<>();
   private static final ArrayList<BufferQuad>[] NO_BOX_QUADS = new ArrayList[0];
   private final ArrayList<BufferQuad> bufferQuadCacheList = new ArrayList<>();
   private boolean doTransparency;
   private IClientLevelWrapper clientLevelWrapper;
   private final float[] shadeByFaceIndex = new float[6];
   private EDhApiDebugRendering debugRenderingMode;
   private EDhApiGrassSideRendering grassSideRenderingMode;
   private int premergeCount = 0;
   private EDhApiTerrainVertexFormat vertexFormat;
   private static int maxBufferByteSize = -1;

   private LodQuadBuilder() {
      for (int i = 0; i < 6; i++) {
         this.opaqueQuads[i] = new ArrayList<>();
         this.transparentQuads[i] = new ArrayList<>();
      }
   }

   public static LodQuadBuilder getBuilder(boolean doTransparency, IClientLevelWrapper clientLevelWrapper, AbstractDhApiRenderDefinition renderDefinition) {
      LodQuadBuilder builder = THREAD_LOCAL.get();
      builder.set(doTransparency, clientLevelWrapper, renderDefinition);
      return builder;
   }

   private void set(boolean doTransparency, IClientLevelWrapper clientLevelWrapper, AbstractDhApiRenderDefinition renderDefinition) {
      this.doTransparency = doTransparency;
      this.clientLevelWrapper = clientLevelWrapper;

      for (EDhDirection direction : EDhDirection.ALL) {
         this.shadeByFaceIndex[direction.faceIndex] = clientLevelWrapper.getShade(direction);
      }

      this.debugRenderingMode = Config.Client.Advanced.Debugging.debugRenderingColors.get();
      this.grassSideRenderingMode = Config.Client.Advanced.Graphics.Quality.grassSideRendering.get();
      this.vertexFormat = renderDefinition.getTerrainVertexFormat();
      this.premergeCount = 0;
   }

   public void addQuadAdj(
      EDhDirection dir,
      short x,
      short y,
      short z,
      short width,
      short height,
      int color,
      short faceTextureId,
      byte irisBlockMaterialId,
      byte skyLight,
      byte blockLight,
      short topDrops,
      @Nullable BlockRenderSet waterloggedModelSet,
      boolean cutOut
   ) {
      if (dir == EDhDirection.DOWN) {
         throw new IllegalArgumentException("addQuadAdj() is only for adj direction! Not UP or Down!");
      }

      ArrayList<BufferQuad> quadList;
      if (this.doTransparency && ColorUtil.getAlpha(color) < 255) {
         quadList = this.transparentQuads[dir.faceIndex];
      } else {
         quadList = this.opaqueQuads[dir.faceIndex];
      }

      SideShape modelSideShape = waterloggedModelSet != null ? waterloggedModelSet.getSideShape(dir) : null;
      if (modelSideShape != null) {
         if (modelSideShape.uncoveredFacePiece != null) {
            short blockX = dir == EDhDirection.EAST ? (short)(x - width) : x;
            short blockZ = dir == EDhDirection.SOUTH ? (short)(z - width) : z;

            for (int blockY = y; blockY < y + height; blockY++) {
               BufferQuad pieceQuad = this.getOrCreateBufferQuad();
               pieceQuad.set(blockX, (short)blockY, blockZ, (short)1, (short)1, color, faceTextureId, irisBlockMaterialId, skyLight, blockLight, dir);
               pieceQuad.modelQuad = modelSideShape.uncoveredFacePiece;
               pieceQuad.topDrops = blockY == y + height - 1 ? topDrops : 0;
               quadList.add(pieceQuad);
            }
         }
      } else {
         BufferQuad quad = this.getOrCreateBufferQuad();
         quad.set(x, y, z, width, height, color, faceTextureId, irisBlockMaterialId, skyLight, blockLight, dir);
         quad.topDrops = topDrops;
         quad.cutOut = cutOut;
         if (quadList.isEmpty()
            || !quadList.get(quadList.size() - 1).tryMerge(quad, BufferMergeDirectionEnum.EastWest)
               && !quadList.get(quadList.size() - 1).tryMerge(quad, BufferMergeDirectionEnum.NorthSouthOrUpDown)) {
            quadList.add(quad);
         } else {
            this.premergeCount++;
         }
      }
   }

   public void addQuadUp(
      short minX,
      short maxY,
      short minZ,
      short blockWidth,
      int color,
      short faceTextureId,
      byte irisBlockMaterialId,
      byte skylight,
      byte blocklight,
      short topDrops
   ) {
      boolean isTransparent = this.doTransparency && ColorUtil.getAlpha(color) < 255;
      ArrayList<BufferQuad> quadList = isTransparent ? this.transparentQuads[EDhDirection.UP.faceIndex] : this.opaqueQuads[EDhDirection.UP.faceIndex];
      BufferQuad quad = this.getOrCreateBufferQuad();
      quad.set(minX, maxY, minZ, blockWidth, blockWidth, color, faceTextureId, irisBlockMaterialId, skylight, blocklight, EDhDirection.UP);
      quad.topDrops = topDrops;
      quadList.add(quad);
   }

   public void addQuadDown(
      short x, short y, short z, short blockWidth, int color, short faceTextureId, byte irisBlockMaterialId, byte skylight, byte blocklight
   ) {
      ArrayList<BufferQuad> quadArray = this.doTransparency && ColorUtil.getAlpha(color) < 255
         ? this.transparentQuads[EDhDirection.DOWN.faceIndex]
         : this.opaqueQuads[EDhDirection.DOWN.faceIndex];
      BufferQuad quad = this.getOrCreateBufferQuad();
      quad.set(x, y, z, blockWidth, blockWidth, color, faceTextureId, irisBlockMaterialId, skylight, blocklight, EDhDirection.DOWN);
      quadArray.add(quad);
   }

   public void addModelQuad(
      DhBlockModelQuad modelQuad,
      short x,
      short y,
      short z,
      int offsetX256,
      int offsetY256,
      int offsetZ256,
      int color,
      short textureTileId,
      byte irisBlockMaterialId,
      byte skylight,
      byte blocklight,
      boolean isFlatNearSide
   ) {
      ArrayList<BufferQuad> quadList;
      if (this.doTransparency && ColorUtil.getAlpha(color) < 255) {
         quadList = this.transparentModelQuads;
      } else {
         quadList = modelQuad.ambientOcclusion ? this.opaqueModelQuads : this.modelQuadsWithoutSsao;
      }

      BufferQuad quad = this.getOrCreateBufferQuad();
      quad.set(x, y, z, (short)1, (short)1, color, textureTileId, irisBlockMaterialId, skylight, blocklight, modelQuad.shadeDirection);
      quad.modelQuad = modelQuad;
      quad.modelOffsetX256 = offsetX256;
      quad.modelOffsetY256 = offsetY256;
      quad.modelOffsetZ256 = offsetZ256;
      quad.isFlatNearSide = isFlatNearSide;
      quadList.add(quad);
   }

   public void mergeQuads() {
      long mergeCount = 0L;
      long preQuadsCount = this.getCurrentOpaqueQuadsCount() + this.getCurrentTransparentQuadsCount();
      if (preQuadsCount > 1L) {
         for (int directionIndex = 0; directionIndex < 6; directionIndex++) {
            mergeCount += mergeQuadsInternal(this.opaqueQuads, directionIndex, BufferMergeDirectionEnum.EastWest);
            if (this.doTransparency) {
               mergeCount += mergeQuadsInternal(this.transparentQuads, directionIndex, BufferMergeDirectionEnum.EastWest);
            }

            if (directionIndex == EDhDirection.UP.faceIndex || directionIndex == EDhDirection.DOWN.faceIndex) {
               mergeCount += mergeQuadsInternal(this.opaqueQuads, directionIndex, BufferMergeDirectionEnum.NorthSouthOrUpDown);
               if (this.doTransparency) {
                  mergeCount += mergeQuadsInternal(this.transparentQuads, directionIndex, BufferMergeDirectionEnum.NorthSouthOrUpDown);
               }
            }
         }
      }
   }

   private static void sortQuads(ArrayList<BufferQuad> quads, BufferMergeDirectionEnum mergeDirection) {
      BufferQuad[] unsortedQuads = quads.toArray(new BufferQuad[0]);
      long[] sortKeys = new long[unsortedQuads.length];
      int[] sortedOrder = new int[unsortedQuads.length];

      for (int i = 0; i < unsortedQuads.length; sortedOrder[i] = i++) {
         sortKeys[i] = mergeDirection == BufferMergeDirectionEnum.EastWest ? unsortedQuads[i].sortKeyEastWest : unsortedQuads[i].sortKeyNorthSouth;
      }

      LongArrays.radixSortIndirect(sortedOrder, sortKeys, true);

      for (int i = 0; i < unsortedQuads.length; i++) {
         quads.set(i, unsortedQuads[sortedOrder[i]]);
      }
   }

   private static long mergeQuadsInternal(ArrayList<BufferQuad>[] list, int directionIndex, BufferMergeDirectionEnum mergeDirection) {
      if (list[directionIndex].size() <= 1) {
         return 0L;
      }

      sortQuads(list[directionIndex], mergeDirection);
      long mergeCount = 0L;
      ListIterator<BufferQuad> iter = list[directionIndex].listIterator();
      BufferQuad currentQuad = iter.next();

      while (iter.hasNext()) {
         BufferQuad nextQuad = iter.next();
         if (currentQuad.tryMerge(nextQuad, mergeDirection)) {
            mergeCount++;
            iter.set(null);
         } else {
            currentQuad = nextQuad;
         }
      }

      list[directionIndex].removeIf(Objects::isNull);
      return mergeCount;
   }

   public ArrayList<ByteBuffer> makeOpaqueVertexBuffers(PhantomArrayListCheckout checkout) {
      return this.makeVertexBuffers(checkout, this.opaqueQuads, this.opaqueModelQuads);
   }

   public ArrayList<ByteBuffer> makeTransparentVertexBuffers(PhantomArrayListCheckout checkout) {
      return this.makeVertexBuffers(checkout, this.transparentQuads, this.transparentModelQuads);
   }

   public ArrayList<ByteBuffer> makeWithoutSsaoVertexBuffers(PhantomArrayListCheckout checkout) {
      return this.makeVertexBuffers(checkout, NO_BOX_QUADS, this.modelQuadsWithoutSsao);
   }

   private ArrayList<ByteBuffer> makeVertexBuffers(PhantomArrayListCheckout checkout, ArrayList<BufferQuad>[] quadList, ArrayList<BufferQuad> modelQuadList) {
      ArrayList<ByteBuffer> byteBufferList = new ArrayList<>(3);
      int byteBufferSize = getMaxBufferByteSize();
      ByteBuffer buffer = null;

      for (int listIndex = 0; listIndex <= quadList.length; listIndex++) {
         ArrayList<BufferQuad> quads = listIndex < quadList.length ? quadList[listIndex] : modelQuadList;
         if (!quads.isEmpty()) {
            for (int quadIndex = 0; quadIndex < quads.size(); quadIndex++) {
               if (buffer == null || buffer.remaining() < this.vertexFormat.bytesPerVertex * 4) {
                  if (byteBufferList.size() + 1 > checkout.getByteBufferWrapperCount()) {
                     ByteBufferCheckoutWrapper wrapper = new ByteBufferCheckoutWrapper(byteBufferSize);
                     checkout.addByteBufferWrapper(wrapper);
                     buffer = wrapper.buffer;
                  } else {
                     buffer = checkout.getByteBuffer(byteBufferList.size(), byteBufferSize);
                  }

                  byteBufferList.add(buffer);
               }

               this.putQuad(buffer, quads.get(quadIndex));
            }
         }
      }

      for (int i = 0; i < byteBufferList.size(); i++) {
         buffer = byteBufferList.get(i);
         ((Buffer)buffer).limit(buffer.position());
         ((Buffer)buffer).rewind();
      }

      return byteBufferList;
   }

   private void putModelQuad(ByteBuffer bb, BufferQuad quad) {
      int[] corners = quad.modelQuad.cornerPositions;
      byte[] uvs = quad.modelQuad.cornerUvBytes;
      int unitsPerBlock = 256;
      byte flags = 1;
      if (quad.isFlatNearSide) {
         flags = (byte)(flags | 2);
      }

      for (int i = 0; i < 4; i++) {
         int x256 = corners[i * 3] + quad.modelOffsetX256;
         int y256 = corners[i * 3 + 1] + quad.modelOffsetY256;
         int z256 = corners[i * 3 + 2] + quad.modelOffsetZ256;
         if (quad.topDrops != 0) {
            float drop = FluidSurfaceUtil.getDropAt(quad.topDrops, (float)x256 / unitsPerBlock, (float)z256 / unitsPerBlock);
            y256 = Math.min(y256, Math.round((1.0F - drop) * unitsPerBlock));
         }

         this.putVertex(
            bb,
            (short)(quad.x + Math.floorDiv(x256, unitsPerBlock)),
            (short)(quad.y + Math.floorDiv(y256, unitsPerBlock)),
            (short)(quad.z + Math.floorDiv(z256, unitsPerBlock)),
            quad.color,
            (byte)quad.direction.faceIndex,
            quad.irisBlockMaterialId,
            quad.skyLight,
            quad.blockLight,
            quad.textureTileId,
            0,
            0,
            0,
            (byte)Math.floorMod(x256, unitsPerBlock),
            (byte)Math.floorMod(y256, unitsPerBlock),
            (byte)Math.floorMod(z256, unitsPerBlock),
            flags,
            uvs[i * 2],
            uvs[i * 2 + 1],
            quad.modelQuad.packedNormal
         );
      }
   }

   private void putQuad(ByteBuffer bb, BufferQuad quad) {
      if (quad.modelQuad != null) {
         this.putModelQuad(bb, quad);
      } else {
         int[][] quadBase = DIRECTION_VERTEX_IBO_QUAD[quad.direction.faceIndex];
         short widthEastWest = quad.widthEastWest;
         short widthNorthSouth = quad.widthNorthSouthOrHeight;
         byte normalIndex = (byte)quad.direction.faceIndex;
         EDhDirection.Axis axis = quad.direction.axis;

         for (int i = 0; i < quadBase.length; i++) {
            short dx;
            short dy;
            short dz;
            int mx;
            int my;
            int mz;
            switch (axis) {
               case X:
                  dx = 0;
                  dy = quadBase[i][1] == 1 ? widthNorthSouth : 0;
                  dz = quadBase[i][0] == 1 ? widthEastWest : 0;
                  mx = 0;
                  my = quadBase[i][1] == 1 ? 1 : -1;
                  mz = quadBase[i][0] == 1 ? 1 : -1;
                  break;
               case Y:
                  dx = quadBase[i][0] == 1 ? widthEastWest : 0;
                  dy = 0;
                  dz = quadBase[i][1] == 1 ? widthNorthSouth : 0;
                  mx = quadBase[i][0] == 1 ? 1 : -1;
                  my = 0;
                  mz = quadBase[i][1] == 1 ? 1 : -1;
                  break;
               case Z:
                  dx = quadBase[i][0] == 1 ? widthEastWest : 0;
                  dy = quadBase[i][1] == 1 ? widthNorthSouth : 0;
                  dz = 0;
                  mx = quadBase[i][0] == 1 ? 1 : -1;
                  my = quadBase[i][1] == 1 ? 1 : -1;
                  mz = 0;
                  break;
               default:
                  throw new IllegalArgumentException("Invalid Axis enum: " + axis);
            }

            int color = quad.color;
            int drop = 0;
            if (quad.topDrops != 0 && (quad.direction == EDhDirection.UP || dy > 0)) {
               boolean isMaxX = quad.direction == EDhDirection.EAST || dx > 0;
               boolean isMaxZ = quad.direction == EDhDirection.SOUTH || dz > 0;
               drop = FluidSurfaceUtil.getCornerDrop(quad.topDrops, isMaxX, isMaxZ);
            }

            if (quad.irisBlockMaterialId == EDhApiBlockMaterial.GRASS.index
               && this.debugRenderingMode == EDhApiDebugRendering.OFF
               && this.grassSideRenderingMode != EDhApiGrassSideRendering.AS_GRASS
               && (quad.direction.axis.isHorizontal() || quad.direction == EDhDirection.DOWN)
               && (
                  this.grassSideRenderingMode == EDhApiGrassSideRendering.AS_DIRT
                     || (
                           this.grassSideRenderingMode == EDhApiGrassSideRendering.FADE_TO_DIRT
                              || this.grassSideRenderingMode == EDhApiGrassSideRendering.GRASS_TOP_BLOCK
                        )
                        && quadBase[i][1] == 0
                     || quad.direction == EDhDirection.DOWN
               )) {
               color = this.clientLevelWrapper.getDirtBlockColor();
               color = ColorUtil.applyShade(color, this.getShade(quad.direction));
            }

            short vertexY = (short)(quad.y + dy);
            byte subY = 0;
            if (drop != 0 && this.vertexFormat == EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE_OFFSET) {
               vertexY--;
               subY = (byte)((16 - drop) * 16);
            }

            byte uvFlag = 0;
            byte u = 0;
            byte v = 0;
            if (quad.cutOut) {
               uvFlag = 1;
               if (quad.direction != EDhDirection.NORTH && quad.direction != EDhDirection.EAST) {
                  u = (byte)(quadBase[i][0] == 1 ? 255 : 0);
               } else {
                  u = (byte)(quadBase[i][0] == 1 ? 0 : 255);
               }

               v = (byte)(dy > 0 ? 0 : 255);
            }

            this.putVertex(
               bb,
               (short)(quad.x + dx),
               vertexY,
               (short)(quad.z + dz),
               quad.hasError ? ColorUtil.RED : color,
               quad.hasError ? 0 : normalIndex,
               quad.hasError ? 0 : quad.irisBlockMaterialId,
               quad.hasError ? 15 : quad.skyLight,
               quad.hasError ? 15 : quad.blockLight,
               quad.hasError ? 0 : quad.textureTileId,
               mx,
               my,
               mz,
               (byte)0,
               subY,
               (byte)0,
               uvFlag,
               u,
               v,
               (short)0
            );
         }
      }
   }

   private void putVertex(
      ByteBuffer bb,
      short x,
      short y,
      short z,
      int color,
      byte normalIndex,
      byte irisBlockMaterialId,
      byte skylight,
      byte blocklight,
      short textureTileId,
      int mx,
      int my,
      int mz,
      byte subX,
      byte subY,
      byte subZ,
      byte flags,
      byte u,
      byte v,
      short normal
   ) {
      bb.putShort(x);
      bb.putShort(y);
      bb.putShort(z);
      short meta = 0;
      skylight = (byte)(skylight % 16);
      blocklight = (byte)(blocklight % 16);
      meta = (short)(meta | (short)(skylight | blocklight << 4));
      byte mircoOffset = 0;
      if (mx != 0) {
         mircoOffset |= (byte)(mx > 0 ? 1 : 3);
      }

      if (my != 0) {
         mircoOffset |= (byte)(my > 0 ? 4 : 12);
      }

      if (mz != 0) {
         mircoOffset |= (byte)(mz > 0 ? 16 : 48);
      }

      meta = (short)(meta | (short)(mircoOffset << 8));
      bb.putShort(meta);
      mircoOffset = (byte)ColorUtil.getRed(color);
      byte g = (byte)ColorUtil.getGreen(color);
      byte b = (byte)ColorUtil.getBlue(color);
      byte a = this.doTransparency ? (byte)ColorUtil.getAlpha(color) : -1;
      bb.put(mircoOffset);
      bb.put(g);
      bb.put(b);
      bb.put(a);
      bb.put(irisBlockMaterialId);
      bb.put(normalIndex);
      bb.putShort(textureTileId);
      if (this.vertexFormat == EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE_OFFSET) {
         bb.put(subX);
         bb.put(subY);
         bb.put(subZ);
         bb.put(flags);
         bb.put(u);
         bb.put(v);
         bb.putShort(normal);
      }
   }

   public EDhApiTerrainVertexFormat getVertexFormat() {
      return this.vertexFormat;
   }

   public boolean doesTransparency() {
      return this.doTransparency;
   }

   public float getShade(EDhDirection direction) {
      return this.shadeByFaceIndex[direction.faceIndex];
   }

   public boolean drawsGrassTopBlock() {
      return this.grassSideRenderingMode == EDhApiGrassSideRendering.GRASS_TOP_BLOCK
         && this.debugRenderingMode == EDhApiDebugRendering.OFF
         && this.vertexFormat == EDhApiTerrainVertexFormat.POS_META_COLOR_MATERIAL_NORMAL_TEXTURE_OFFSET;
   }

   public int getCurrentOpaqueQuadsCount() {
      int i = 0;

      for (ArrayList<BufferQuad> quadList : this.opaqueQuads) {
         i += quadList.size();
      }

      return i;
   }

   public int getCurrentTransparentQuadsCount() {
      if (!this.doTransparency) {
         return 0;
      }

      int i = 0;

      for (ArrayList<BufferQuad> quadList : this.transparentQuads) {
         i += quadList.size();
      }

      return i;
   }

   public static int getMaxBufferByteSize() {
      if (maxBufferByteSize != -1) {
         return maxBufferByteSize;
      }

      int maxVboByteSize = 2097152;
      int maxQuadsPerBuffer = maxVboByteSize / BYTES_PER_QUAD;
      int fullSizedBuffer = maxQuadsPerBuffer * BYTES_PER_QUAD;
      maxBufferByteSize = fullSizedBuffer;
      return fullSizedBuffer;
   }

   private BufferQuad getOrCreateBufferQuad() {
      int index = this.bufferQuadCacheList.size() - 1;
      if (index < 0) {
         return new BufferQuad();
      }

      BufferQuad quad = this.bufferQuadCacheList.remove(index);
      return quad != null ? quad : new BufferQuad();
   }

   private static void returnQuadsToCache(ArrayList<BufferQuad> quadCache, ArrayList<BufferQuad>[] quadsToReturn) {
      for (int i = 0; i < quadsToReturn.length; i++) {
         returnQuadsToCache(quadCache, quadsToReturn[i]);
      }
   }

   private static void returnQuadsToCache(ArrayList<BufferQuad> quadCache, ArrayList<BufferQuad> quadsToReturn) {
      for (int i = 0; i < quadsToReturn.size(); i++) {
         quadCache.add(quadsToReturn.get(i));
      }

      quadsToReturn.clear();
   }

   @Override
   public void close() {
      returnQuadsToCache(this.bufferQuadCacheList, this.opaqueQuads);
      returnQuadsToCache(this.bufferQuadCacheList, this.transparentQuads);
      returnQuadsToCache(this.bufferQuadCacheList, this.opaqueModelQuads);
      returnQuadsToCache(this.bufferQuadCacheList, this.transparentModelQuads);
      returnQuadsToCache(this.bufferQuadCacheList, this.modelQuadsWithoutSsao);
   }
}
