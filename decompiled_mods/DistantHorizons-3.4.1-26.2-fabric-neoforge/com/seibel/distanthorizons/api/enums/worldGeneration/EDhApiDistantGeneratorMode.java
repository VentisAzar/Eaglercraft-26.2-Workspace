package com.seibel.distanthorizons.api.enums.worldGeneration;

import com.seibel.distanthorizons.api.enums.config.DisallowSelectingViaConfigGui;

public enum EDhApiDistantGeneratorMode {
   PRE_EXISTING_ONLY((byte)1),
   @DisallowSelectingViaConfigGui
   SURFACE((byte)4),
   FEATURES((byte)5),
   INTERNAL_SERVER((byte)6);

   public final byte complexity;

   EDhApiDistantGeneratorMode(byte complexity) {
      this.complexity = complexity;
   }
}
