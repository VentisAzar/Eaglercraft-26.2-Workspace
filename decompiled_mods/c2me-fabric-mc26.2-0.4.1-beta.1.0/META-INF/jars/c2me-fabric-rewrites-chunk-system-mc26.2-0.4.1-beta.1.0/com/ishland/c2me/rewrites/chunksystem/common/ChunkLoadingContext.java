package com.ishland.c2me.rewrites.chunksystem.common;

import com.ishland.c2me.base.common.scheduler.SchedulingManager;
import com.ishland.flowsched.scheduler.ItemHolder;
import com.ishland.flowsched.scheduler.KeyStatusPair;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;

public record ChunkLoadingContext(
   ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder,
   ChunkMap tacs,
   SchedulingManager schedulingManager,
   TheChunkSystem theChunkSystem,
   KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] dependencies
) {
}
