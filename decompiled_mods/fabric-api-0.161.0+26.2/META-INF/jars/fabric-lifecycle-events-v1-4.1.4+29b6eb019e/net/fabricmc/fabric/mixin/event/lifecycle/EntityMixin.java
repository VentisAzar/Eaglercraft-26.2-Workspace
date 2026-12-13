package net.fabricmc.fabric.mixin.event.lifecycle;

import net.fabricmc.fabric.api.event.lifecycle.v1.EntityLoadData;
import net.fabricmc.fabric.impl.event.lifecycle.EntityLoadDataSetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
abstract class EntityMixin implements EntityLoadDataSetter, EntityLoadData {
   @Unique
   private @Nullable EntitySpawnReason fabric_spawnReason = null;
   @Unique
   private boolean fabric_isLoadedFromDisk = false;

   @Unique
   @Override
   public void fabric_setSpawnReason(EntitySpawnReason spawnReason) {
      this.fabric_spawnReason = spawnReason;
   }

   @Unique
   @Override
   public void fabric_setLoadedFromDisk(boolean isLoadedFromDisk) {
      this.fabric_isLoadedFromDisk = isLoadedFromDisk;
   }

   @Unique
   @Override
   public @Nullable EntitySpawnReason spawnReason() {
      return this.fabric_spawnReason;
   }

   @Unique
   @Override
   public boolean isLoadedFromDisk() {
      return this.fabric_isLoadedFromDisk;
   }
}
