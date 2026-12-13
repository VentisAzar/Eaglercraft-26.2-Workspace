package net.fabricmc.fabric.impl.event.lifecycle;

import net.minecraft.server.level.FullChunkStatus;

public interface FullChunkStatusEventTracker {
   void fabric_setCurrentEventFullChunkStatus(FullChunkStatus var1);

   FullChunkStatus fabric_getCurrentEventFullChunkStatus();
}
