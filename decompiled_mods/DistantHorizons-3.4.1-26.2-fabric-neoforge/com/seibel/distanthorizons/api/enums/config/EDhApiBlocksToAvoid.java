package com.seibel.distanthorizons.api.enums.config;

public enum EDhApiBlocksToAvoid {
   NONE(false),
   NON_COLLIDING(true);

   public final boolean noCollision;

   EDhApiBlocksToAvoid(boolean noCollision) {
      this.noCollision = noCollision;
   }
}
