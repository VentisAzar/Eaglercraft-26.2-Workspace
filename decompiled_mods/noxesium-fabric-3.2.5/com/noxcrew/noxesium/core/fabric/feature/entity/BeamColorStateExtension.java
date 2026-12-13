package com.noxcrew.noxesium.core.fabric.feature.entity;

public interface BeamColorStateExtension {
   default Integer noxesium$getBeamColor() {
      throw new UnsupportedOperationException("Unimplemented");
   }

   default Integer noxesium$getBeamColorFade() {
      throw new UnsupportedOperationException("Unimplemented");
   }

   default void noxesium$setBeamColor(Integer color, Integer fade) {
   }
}
