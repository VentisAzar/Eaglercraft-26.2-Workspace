package net.fabricmc.fabric.api.blockgetter.v2;

import org.jspecify.annotations.Nullable;

public interface RenderDataBlockEntity {
   default @Nullable Object getRenderData() {
      return null;
   }
}
