package com.ishland.c2me.rewrites.chunksystem.common.threadstate;

import com.ishland.c2me.base.common.threadstate.RunningWork;
import com.ishland.c2me.base.common.util.TimeUtil;
import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorage;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkLoadingContext;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

public record ChunkTaskWork(ServerLevel world, ChunkPos chunkPos, NewChunkStatus status, boolean isUpgrade, long startTime) implements RunningWork {
   public ChunkTaskWork(ChunkLoadingContext context, NewChunkStatus status, boolean isUpgrade) {
      this(((IThreadedAnvilChunkStorage)context.tacs()).getWorld(), (ChunkPos)context.holder().getKey(), status, isUpgrade, System.nanoTime());
   }

   @Override
   public String toString() {
      return this.isUpgrade
         ? String.format(
            "Upgrading chunk %s to %s in world %s (%s elapsed)",
            this.chunkPos,
            this.status,
            this.world.dimension().identifier(),
            TimeUtil.formatElapsedTime(System.nanoTime() - this.startTime)
         )
         : String.format(
            "Downgrading chunk %s from %s in world %s (%s elapsed)",
            this.chunkPos,
            this.status,
            this.world.dimension().identifier(),
            TimeUtil.formatElapsedTime(System.nanoTime() - this.startTime)
         );
   }
}
