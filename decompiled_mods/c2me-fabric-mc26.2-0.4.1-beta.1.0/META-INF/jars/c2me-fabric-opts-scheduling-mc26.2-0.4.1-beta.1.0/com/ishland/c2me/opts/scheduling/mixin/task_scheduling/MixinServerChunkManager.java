package com.ishland.c2me.opts.scheduling.mixin.task_scheduling;

import com.ishland.c2me.opts.scheduling.common.DuckChunkHolder;
import java.util.Set;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerChunkCache.MainThreadExecutor;
import net.minecraft.world.level.LightLayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerChunkCache.class)
public abstract class MixinServerChunkManager {
   @Shadow
   @Final
   private MainThreadExecutor mainThreadProcessor;
   @Shadow
   @Final
   private Set<ChunkHolder> chunkHoldersToBroadcast;

   @Shadow
   @Nullable
   protected abstract ChunkHolder getVisibleChunkIfPresent(long var1);

   @Overwrite
   public void onLightUpdate(LightLayer type, SectionPos pos) {
      ChunkHolder chunkHolder = this.getVisibleChunkIfPresent(pos.chunk().pack());
      if (chunkHolder != null) {
         ((DuckChunkHolder)chunkHolder).c2me$queueLightSectionDirty(type, pos.y());
         if (((DuckChunkHolder)chunkHolder).c2me$shouldScheduleUndirty()) {
            this.mainThreadProcessor.execute(() -> {
               if (((DuckChunkHolder)chunkHolder).c2me$undirtyLight()) {
                  this.chunkHoldersToBroadcast.add(chunkHolder);
               }
            });
         }
      }
   }
}
