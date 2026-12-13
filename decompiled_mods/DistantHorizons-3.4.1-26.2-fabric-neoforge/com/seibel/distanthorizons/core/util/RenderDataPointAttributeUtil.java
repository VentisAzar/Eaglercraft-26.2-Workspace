package com.seibel.distanthorizons.core.util;

import it.unimi.dsi.fastutil.bytes.ByteArrayList;

public class RenderDataPointAttributeUtil {
   public static final int RECORD_SIZE_IN_BYTES = 3;
   private static final byte WATERLOGGED_FLUID_AMOUNT = 9;

   public static void setRecord(ByteArrayList data, int offset, int setPaletteIndex, int fluidAmount, boolean waterlogged) {
      data.set(offset, (byte)(setPaletteIndex >> 8));
      data.set(offset + 1, (byte)setPaletteIndex);
      data.set(offset + 2, waterlogged ? 9 : (byte)fluidAmount);
   }

   public static int getSetPaletteIndex(ByteArrayList data, int offset) {
      return (data.getByte(offset) & 0xFF) << 8 | data.getByte(offset + 1) & 0xFF;
   }

   public static int getFluidAmount(ByteArrayList data, int offset) {
      return Math.min(data.getByte(offset + 2), 8);
   }

   public static boolean isWaterlogged(ByteArrayList data, int offset) {
      return data.getByte(offset + 2) == 9;
   }
}
