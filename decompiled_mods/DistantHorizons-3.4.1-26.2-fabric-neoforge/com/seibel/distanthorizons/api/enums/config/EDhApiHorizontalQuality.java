package com.seibel.distanthorizons.api.enums.config;

public enum EDhApiHorizontalQuality {
   LOWEST(2.0, 4),
   LOW(2.0, 8),
   MEDIUM(2.0, 12),
   HIGH(2.2F, 16),
   EXTREME(2.2F, 20);

   public final double quadraticBase;
   public final int distanceUnitInBlocks;

   EDhApiHorizontalQuality(double quadraticBase, int distanceUnitInBlocks) {
      this.quadraticBase = quadraticBase;
      this.distanceUnitInBlocks = distanceUnitInBlocks;
   }
}
