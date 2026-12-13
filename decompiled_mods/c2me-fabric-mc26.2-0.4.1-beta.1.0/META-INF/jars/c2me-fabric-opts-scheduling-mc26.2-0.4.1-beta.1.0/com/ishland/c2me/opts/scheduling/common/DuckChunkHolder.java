package com.ishland.c2me.opts.scheduling.common;

import net.minecraft.world.level.LightLayer;

public interface DuckChunkHolder {
   void c2me$queueLightSectionDirty(LightLayer var1, int var2);

   boolean c2me$shouldScheduleUndirty();

   boolean c2me$undirtyLight();
}
