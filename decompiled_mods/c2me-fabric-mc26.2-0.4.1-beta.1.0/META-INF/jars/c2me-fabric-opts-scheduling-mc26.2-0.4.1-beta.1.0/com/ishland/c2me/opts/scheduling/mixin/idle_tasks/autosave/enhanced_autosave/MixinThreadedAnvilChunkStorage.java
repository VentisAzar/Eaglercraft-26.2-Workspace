package com.ishland.c2me.opts.scheduling.mixin.idle_tasks.autosave.enhanced_autosave;

import com.ishland.c2me.opts.scheduling.common.idle_tasks.IThreadedAnvilChunkStorage;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ConcurrentModificationException;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.util.thread.BlockableEventLoop;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ChunkMap.class)
public abstract class MixinThreadedAnvilChunkStorage implements IThreadedAnvilChunkStorage {
   @Shadow
   @Final
   private Long2ObjectLinkedOpenHashMap<ChunkHolder> updatingChunkMap;
   @Shadow
   private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> visibleChunkMap;
   @Shadow
   @Final
   private BlockableEventLoop<Runnable> mainThreadExecutor;
   @Shadow
   @Final
   private ServerLevel level;
   @Shadow
   @Final
   private AtomicInteger activeChunkWrites;
   @Shadow
   @Final
   private LongSet chunksToEagerlySave;
   @Unique
   private static final int c2me$maxSearchPerCall = 256;
   @Unique
   private static final int c2me$maxConcurrentSaving = 256;

   @Shadow
   protected abstract boolean saveChunkIfNeeded(ChunkHolder var1, long var2);

   @Shadow
   @Nullable
   protected abstract ChunkHolder getVisibleChunkIfPresent(long var1);

   @Unique
   @Override
   public boolean c2me$runOneChunkAutoSave() {
      if (!this.mainThreadExecutor.isSameThread()) {
         throw new ConcurrentModificationException("runOneChunkAutoSave called async");
      }

      if (this.level.noSave()) {
         return false;
      }

      LongIterator iterator = this.chunksToEagerlySave.iterator();
      long measuringTimeMs = Util.getMillis();
      int i = 0;

      while (iterator.hasNext() && i++ < 256 && this.activeChunkWrites.get() < 256) {
         long pos = iterator.nextLong();
         ChunkHolder chunkHolder = (ChunkHolder)this.updatingChunkMap.get(pos);
         if (chunkHolder != null && this.saveChunkIfNeeded(chunkHolder, measuringTimeMs)) {
            return true;
         }
      }

      return false;
   }
}
