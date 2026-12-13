package net.fabricmc.fabric.api.client.model.loading.v1;

import org.jspecify.annotations.Nullable;

public interface FabricModelManager {
   default <T> @Nullable T getModel(ExtraModelKey<T> key) {
      throw new UnsupportedOperationException("Implemented via mixin.");
   }
}
