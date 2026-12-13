package com.seibel.distanthorizons.core.dataObjects.render;

import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.render.columnViews.ColumnRenderView;
import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockRenderRegistry;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.sql.dto.util.FullDataMinMaxPosUtil;
import com.seibel.distanthorizons.core.util.RenderDataPointAttributeUtil;
import com.seibel.distanthorizons.core.util.RenderDataPointUtil;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.AbstractPhantomArrayList;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListPool;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import org.jetbrains.annotations.Nullable;

public class ColumnRenderSource extends AbstractPhantomArrayList {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   public static final int WIDTH = 64;
   public static final PhantomArrayListPool ARRAY_LIST_POOL = new PhantomArrayListPool("Render Source");
   public int maxVerticalSliceCount;
   public long pos;
   public int yOffset;
   public final int minX;
   public final int maxX;
   public final int minZ;
   public final int maxZ;
   public final LongArrayList renderDataContainer;
   public final LongArrayList voidRenderDataContainer;
   private final ByteArrayList attributeContainer;
   private final ByteArrayList modelsDisabledByColumn;
   private final ShortArrayList setPalette = new ShortArrayList();
   private final Int2IntOpenHashMap paletteIndexBySetId = new Int2IntOpenHashMap();
   private final boolean storesSetIds;
   private final boolean usesTextures;
   private boolean isEmpty = true;

   public static ColumnRenderSource createEmpty(
      long pos, int maxVertSliceCount, int yOffset, AbstractDhApiRenderDefinition renderDefinition, @Nullable EDhDirection adjDirection
   ) {
      return new ColumnRenderSource(pos, maxVertSliceCount, yOffset, renderDefinition, adjDirection);
   }

   private ColumnRenderSource(long pos, int maxVertSliceCount, int yOffset, AbstractDhApiRenderDefinition renderDefinition, @Nullable EDhDirection adjDirection) {
      super(ARRAY_LIST_POOL, 2, 0, 2, 0, 0);
      this.pos = pos;
      this.yOffset = yOffset;
      this.maxVerticalSliceCount = maxVertSliceCount;
      if (adjDirection == null) {
         this.minX = 0;
         this.maxX = 64;
         this.minZ = 0;
         this.maxZ = 64;
      } else {
         long encodedMinMaxPos = FullDataMinMaxPosUtil.getEncodedMinMaxPos(adjDirection);
         this.minX = FullDataMinMaxPosUtil.getAdjMinX(encodedMinMaxPos);
         this.maxX = FullDataMinMaxPosUtil.getAdjMaxX(encodedMinMaxPos);
         this.minZ = FullDataMinMaxPosUtil.getAdjMinZ(encodedMinMaxPos);
         this.maxZ = FullDataMinMaxPosUtil.getAdjMaxZ(encodedMinMaxPos);
      }

      int columnCount = (this.maxX - this.minX) * (this.maxZ - this.minZ);
      int maxDatapointCount = columnCount * this.maxVerticalSliceCount;
      this.renderDataContainer = this.pooledArraysCheckout.getLongArray(0, maxDatapointCount);
      this.voidRenderDataContainer = this.pooledArraysCheckout.getLongArray(1, columnCount);
      this.usesTextures = texturedLodsEnabledAtDetailLevel(this.getDataDetailLevel());
      this.storesSetIds = this.usesTextures || BlockRenderRegistry.modelsDrawnAtDetailLevel(this.getDataDetailLevel(), renderDefinition);
      this.setPalette.add((short)0);
      this.paletteIndexBySetId.put(0, 0);
      this.attributeContainer = this.pooledArraysCheckout.getByteArray(0, maxDatapointCount * 3);
      this.modelsDisabledByColumn = this.pooledArraysCheckout.getByteArray(1, columnCount);
   }

   private static boolean texturedLodsEnabledAtDetailLevel(byte dataDetailLevel) {
      return Config.Client.Advanced.Graphics.Texture.enableTexturedLods.get()
         && dataDetailLevel <= Config.Client.Advanced.Graphics.Texture.maxTexturedLodDetailLevel.get();
   }

   public long getDataPoint(int posX, int posZ, int verticalIndex) {
      return this.renderDataContainer.getLong(this.getDatapointIndex(posX, posZ, verticalIndex));
   }

   public void populateColumnView(ColumnRenderView view, int posX, int posZ) throws IllegalArgumentException {
      int dataOffset = this.getDatapointIndex(posX, posZ, 0);
      int voidDataOffset = this.getColumnIndex(posX, posZ);
      if (posX < this.minX || posX >= this.maxX || posZ < this.minZ || posZ >= this.maxZ) {
         throw new IllegalArgumentException("Column View pos outside valid range [" + posX + "," + posZ + "].");
      }

      if (dataOffset >= this.renderDataContainer.size()) {
         throw new IllegalArgumentException(
            "Column Data View offset ["
               + dataOffset
               + "] greater than parent render data container ["
               + DhSectionPos.toString(this.pos)
               + "] size ["
               + this.renderDataContainer.size()
               + "]."
         );
      }

      if (voidDataOffset >= this.voidRenderDataContainer.size()) {
         throw new IllegalArgumentException(
            "Column Void View offset ["
               + voidDataOffset
               + "] greater than parent render data container ["
               + DhSectionPos.toString(this.pos)
               + "] size ["
               + this.voidRenderDataContainer.size()
               + "]."
         );
      }

      view.populate(this.renderDataContainer, this.voidRenderDataContainer, this.maxVerticalSliceCount, dataOffset, voidDataOffset, this.maxVerticalSliceCount);
   }

   private int getAttributeOffset(int posX, int posZ, int verticalIndex) {
      return this.getDatapointIndex(posX, posZ, verticalIndex) * 3;
   }

   public boolean hasSetIds() {
      return this.storesSetIds;
   }

   public boolean usesTextures() {
      return this.usesTextures;
   }

   public void disableModelsInColumn(int posX, int posZ) {
      this.modelsDisabledByColumn.set(this.getColumnIndex(posX, posZ), (byte)1);
   }

   public boolean columnDrawsModels(int posX, int posZ) {
      return this.modelsDisabledByColumn.getByte(this.getColumnIndex(posX, posZ)) == 0;
   }

   public int getPaletteSize() {
      return this.setPalette.size();
   }

   public int getPaletteSetId(int paletteIndex) {
      return this.setPalette.getShort(paletteIndex) & 65535;
   }

   public void setDataPointAttributes(int posX, int posZ, int verticalIndex, short setId, int fluidAmount, boolean waterlogged) {
      int paletteIndex = this.getOrAddPaletteIndex(setId);
      RenderDataPointAttributeUtil.setRecord(
         this.attributeContainer, this.getAttributeOffset(posX, posZ, verticalIndex), paletteIndex, fluidAmount, waterlogged
      );
   }

   public int getDataPointPaletteIndex(int posX, int posZ, int verticalIndex) {
      return RenderDataPointAttributeUtil.getSetPaletteIndex(this.attributeContainer, this.getAttributeOffset(posX, posZ, verticalIndex));
   }

   public int getDataPointFluidAmount(int posX, int posZ, int verticalIndex) {
      return RenderDataPointAttributeUtil.getFluidAmount(this.attributeContainer, this.getAttributeOffset(posX, posZ, verticalIndex));
   }

   public boolean isDataPointWaterlogged(int posX, int posZ, int verticalIndex) {
      return RenderDataPointAttributeUtil.isWaterlogged(this.attributeContainer, this.getAttributeOffset(posX, posZ, verticalIndex));
   }

   private int getOrAddPaletteIndex(short setId) {
      int paletteIndex = this.paletteIndexBySetId.getOrDefault(setId, -1);
      if (paletteIndex == -1) {
         paletteIndex = this.setPalette.size();
         this.setPalette.add(setId);
         this.paletteIndexBySetId.put(setId, paletteIndex);
      }

      return paletteIndex;
   }

   public byte getDataDetailLevel() {
      return (byte)(DhSectionPos.getDetailLevel(this.pos) - 6);
   }

   public boolean isEmpty() {
      return this.isEmpty;
   }

   public void markNotEmpty() {
      this.isEmpty = false;
   }

   public boolean hasNonVoidDataPoints() {
      if (this.isEmpty) {
         return false;
      }

      ColumnRenderView columnView = ColumnRenderView.getPooled();

      boolean var7;
      label69: {
         try {
            for (int x = this.minX; x < this.maxX; x++) {
               for (int z = this.minZ; z < this.maxZ; z++) {
                  this.populateColumnView(columnView, x, z);

                  for (int i = 0; i < columnView.size; i++) {
                     long dataPoint = columnView.get(i);
                     if (!RenderDataPointUtil.hasZeroHeight(dataPoint)) {
                        var7 = true;
                        break label69;
                     }
                  }
               }
            }
         } catch (Throwable var9) {
            if (columnView != null) {
               try {
                  columnView.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }
            }

            throw var9;
         }

         if (columnView != null) {
            columnView.close();
         }

         return false;
      }

      if (columnView != null) {
         columnView.close();
      }

      return var7;
   }

   private int getDatapointIndex(int posX, int posZ, int verticalIndex) {
      return this.getColumnIndex(posX, posZ) * this.maxVerticalSliceCount + verticalIndex;
   }

   private int getColumnIndex(int posX, int posZ) {
      return (posX - this.minX) * (this.maxZ - this.minZ) + (posZ - this.minZ);
   }

   @Override
   public String toString() {
      String LINE_DELIMITER = "\n";
      String DATA_DELIMITER = " ";
      String SUBDATA_DELIMITER = ",";
      StringBuilder stringBuilder = new StringBuilder();
      stringBuilder.append(DhSectionPos.toString(this.pos));
      stringBuilder.append(LINE_DELIMITER);
      int size = 1;

      for (int z = 0; z < size; z++) {
         for (int x = 0; x < size; x++) {
            for (int y = 0; y < this.maxVerticalSliceCount; y++) {
               stringBuilder.append(Long.toHexString(this.getDataPoint(this.minX + x, this.minZ + z, y)));
               if (y != this.maxVerticalSliceCount - 1) {
                  stringBuilder.append(SUBDATA_DELIMITER);
               }
            }

            if (x != size - 1) {
               stringBuilder.append(DATA_DELIMITER);
            }
         }

         if (z != size - 1) {
            stringBuilder.append(LINE_DELIMITER);
         }
      }

      return stringBuilder.toString();
   }
}
