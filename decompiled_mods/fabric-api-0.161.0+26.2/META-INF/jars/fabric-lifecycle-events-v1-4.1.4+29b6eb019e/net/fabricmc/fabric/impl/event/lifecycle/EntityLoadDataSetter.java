package net.fabricmc.fabric.impl.event.lifecycle;

import net.minecraft.world.entity.EntitySpawnReason;

public interface EntityLoadDataSetter {
   void fabric_setSpawnReason(EntitySpawnReason var1);

   void fabric_setLoadedFromDisk(boolean var1);
}
