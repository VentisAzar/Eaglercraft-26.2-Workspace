package com.seibel.distanthorizons.api.enums.config;

public enum EDhApiDatabaseSyncMode {
   FULL(2),
   NORMAL(1),
   OFF(0);

   public final byte value;

   EDhApiDatabaseSyncMode(int value) {
      this.value = (byte)value;
   }

   public static EDhApiDatabaseSyncMode getFromValue(byte value) {
      EDhApiDatabaseSyncMode[] enumList = values();

      for (int i = 0; i < enumList.length; i++) {
         if (enumList[i].value == value) {
            return enumList[i];
         }
      }

      throw new IllegalArgumentException("No sync mode with the value [" + value + "]");
   }
}
