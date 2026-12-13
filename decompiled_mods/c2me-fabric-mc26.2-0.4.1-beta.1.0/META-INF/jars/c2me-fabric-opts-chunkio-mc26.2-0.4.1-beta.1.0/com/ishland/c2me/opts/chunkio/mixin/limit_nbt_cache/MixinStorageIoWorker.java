package com.ishland.c2me.opts.chunkio.mixin.limit_nbt_cache;

import com.ishland.c2me.opts.chunkio.common.Config;
import java.util.Iterator;
import java.util.SequencedMap;
import java.util.Map.Entry;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.IOWorker;
import net.minecraft.world.level.chunk.storage.IOWorker.PendingStore;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = IOWorker.class, priority = 990)
public abstract class MixinStorageIoWorker {
   @Shadow
   @Final
   private SequencedMap<ChunkPos, PendingStore> pendingWrites;
   @Shadow
   @Final
   private static Logger LOGGER;

   @Shadow
   protected abstract void runStore(ChunkPos var1, PendingStore var2);

   @Shadow
   protected abstract void tellStorePending();

   @Inject(method = "lambda$submitTask$0", at = @At("HEAD"))
   private void preTask(CallbackInfo ci) {
      this.checkHardLimit();
   }

   @Inject(method = "storePendingChunk", at = @At("HEAD"))
   private void onWriteResult(CallbackInfo ci) {
      if (!this.pendingWrites.isEmpty()) {
         this.checkHardLimit();
         if (this.pendingWrites.size() >= Config.chunkDataCacheSoftLimit) {
            int writeFrequency = Math.min(1, (this.pendingWrites.size() - (int)Config.chunkDataCacheSoftLimit) / 16);

            for (int i = 0; i < writeFrequency; i++) {
               this.writeResult0();
            }
         }
      }
   }

   @Unique
   private void checkHardLimit() {
      if (this.pendingWrites.size() >= Config.chunkDataCacheLimit) {
         LOGGER.warn(
            "Chunk data cache size exceeded hard limit ({} >= {}), forcing writes to disk (you can increase chunkDataCacheLimit in c2me.toml)",
            this.pendingWrites.size(),
            Config.chunkDataCacheLimit
         );

         while (this.pendingWrites.size() >= Config.chunkDataCacheSoftLimit * 0.75) {
            this.writeResult0();
         }
      }
   }

   @Unique
   private void writeResult0() {
      Iterator<Entry<ChunkPos, PendingStore>> iterator = this.pendingWrites.entrySet().iterator();
      if (iterator.hasNext()) {
         Entry<ChunkPos, PendingStore> entry = iterator.next();
         iterator.remove();
         this.runStore(entry.getKey(), entry.getValue());
      }
   }
}
