package com.seibel.distanthorizons.api.enums.config;

public enum EDhApiWorldCompressionMode {
   MERGE_SAME_BLOCKS(0),
   VISUALLY_EQUAL(1);

   public final byte value;

   EDhApiWorldCompressionMode(int value) {
      this.value = (byte)value;
   }

   public static EDhApiWorldCompressionMode getFromValue(byte value) {
      EDhApiWorldCompressionMode[] enumList = values();

      for (int i = 0; i < enumList.length; i++) {
         if (enumList[i].value == value) {
            return enumList[i];
         }
      }

      throw new IllegalArgumentException("No lossy compression mode with the value [" + value + "]");
   }
}
