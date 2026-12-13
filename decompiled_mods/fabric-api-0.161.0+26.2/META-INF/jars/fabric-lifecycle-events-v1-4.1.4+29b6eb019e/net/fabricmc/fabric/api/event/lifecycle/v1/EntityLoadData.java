package net.fabricmc.fabric.api.event.lifecycle.v1;

import net.minecraft.world.entity.EntitySpawnReason;
import org.jspecify.annotations.Nullable;

public interface EntityLoadData {
   default @Nullable EntitySpawnReason spawnReason() {
      throw new UnsupportedOperationException("Implemented via mixin!");
   }

   default boolean isLoadedFromDisk() {
      throw new UnsupportedOperationException("Implemented via mixin!");
   }
}
