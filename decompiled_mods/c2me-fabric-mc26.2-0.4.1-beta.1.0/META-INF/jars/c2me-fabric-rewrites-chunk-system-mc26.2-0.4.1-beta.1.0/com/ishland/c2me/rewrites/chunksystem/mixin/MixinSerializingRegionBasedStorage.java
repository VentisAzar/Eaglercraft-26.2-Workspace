package com.ishland.c2me.rewrites.chunksystem.mixin;

import com.ishland.c2me.rewrites.chunksystem.common.Config;
import com.ishland.c2me.rewrites.chunksystem.common.ducks.IPOIUnloading;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.storage.SectionStorage;
import net.minecraft.world.level.chunk.storage.SectionStorage.PackedChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SectionStorage.class)
public abstract class MixinSerializingRegionBasedStorage<R, P> implements IPOIUnloading {
   @Shadow
   @Final
   protected LevelHeightAccessor levelHeightAccessor;
   @Shadow
   @Final
   private Long2ObjectMap<Optional<R>> storage;
   @Shadow
   @Final
   private Object loadLock;
   @Shadow
   @Final
   private LongSet loadedChunks;
   @Shadow
   @Final
   private Long2ObjectMap<CompletableFuture<Optional<PackedChunk<P>>>> pendingLoads;

   @Shadow
   public abstract void flush(ChunkPos var1);

   @Override
   public void c2me$unloadPoi(ChunkPos pos) {
      if (Config.allowPOIUnloading) {
         if (this.c2me$shouldUnloadPoi(pos)) {
            this.flush(pos);

            for (int i = this.levelHeightAccessor.getMinSectionY(); i <= this.levelHeightAccessor.getMaxSectionY(); i++) {
               this.storage.remove(SectionPos.asLong(pos.x(), i, pos.z()));
            }

            synchronized (this.loadLock) {
               this.loadedChunks.remove(pos.pack());
               this.pendingLoads.remove(pos.pack());
            }
         }
      }
   }
}
