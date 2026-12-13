package com.ishland.c2me.rewrites.chunk_serializer.mixin;

import com.ishland.c2me.base.common.scheduler.IVanillaChunkManager;
import com.ishland.c2me.base.common.theinterface.IDirectStorage;
import com.ishland.c2me.base.mixin.access.IVersionedChunkStorage;
import com.ishland.c2me.rewrites.chunk_serializer.common.ChunkDataSerializer;
import com.ishland.c2me.rewrites.chunk_serializer.common.NbtWriter;
import com.ishland.c2me.rewrites.chunk_serializer.common.utils.ValidationUtils;
import com.mojang.datafixers.DataFixer;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = ChunkMap.class, priority = 1099)
public abstract class MixinThreadedAnvilChunkStorage extends SimpleRegionStorage {
   @Final
   @Shadow
   private static Logger LOGGER;
   @Final
   @Shadow
   private PoiManager poiManager;
   @Final
   @Shadow
   ServerLevel level;
   @Shadow
   @Final
   private AtomicInteger activeChunkWrites;

   public MixinThreadedAnvilChunkStorage(RegionStorageInfo storageKey, Path path, DataFixer dataFixer, boolean bl, DataFixTypes dataFixTypes) {
      super(storageKey, path, dataFixer, bl, dataFixTypes);
   }

   @Shadow
   private native boolean isExistingChunkFull(ChunkPos var1);

   @Shadow
   private native byte markPosition(ChunkPos var1, ChunkType var2);

   @Shadow
   @Nullable
   protected abstract ChunkHolder getUpdatingChunkIfPresent(long var1);

   @Overwrite
   private boolean save(ChunkAccess chunk) {
      this.poiManager.flush(chunk.getPos());
      if (!chunk.tryMarkSaved()) {
         return false;
      }

      ChunkPos chunkPos = chunk.getPos();

      try {
         ChunkStatus chunkStatus = chunk.getPersistedStatus();
         if (chunkStatus.getChunkType() != ChunkType.LEVELCHUNK) {
            if (this.isExistingChunkFull(chunkPos)) {
               return false;
            }

            if (chunkStatus == ChunkStatus.EMPTY && chunk.getAllStarts().values().stream().noneMatch(StructureStart::isValid)) {
               return false;
            }
         }

         Profiler.get().incrementCounter("chunkSave");
         this.activeChunkWrites.incrementAndGet();
         SerializableChunkData chunkSerializer = SerializableChunkData.copyOf(this.level, chunk);
         CompletableFuture<byte[]> serializationFuture = CompletableFuture.supplyAsync(() -> {
            NbtWriter nbtWriter = new NbtWriter();

            try {
               nbtWriter.start((byte)10);
               ChunkDataSerializer.write(chunkSerializer, nbtWriter);
               nbtWriter.finishCompound();
               byte[] byteArray = nbtWriter.toByteArray();
               ValidationUtils.validateNbt(byteArray);
               return byteArray;
            } finally {
               nbtWriter.release();
            }
         }, ((IVanillaChunkManager)this).c2me$getSchedulingManager().positionedExecutor(chunk.getPos().pack()));
         CompletableFuture<Void> saveFuture = ((IDirectStorage)((IVersionedChunkStorage)this).getWorker()).setRawChunkData(chunkPos, serializationFuture);
         saveFuture.handle((void_, exceptionx) -> {
            if (exceptionx != null) {
               this.level.getServer().reportChunkSaveFailure(exceptionx, this.storageInfo(), chunkPos);
            }

            this.activeChunkWrites.decrementAndGet();
            return null;
         });
         this.markPosition(chunkPos, chunkStatus.getChunkType());
         return true;
      } catch (Exception var5) {
         LOGGER.error("Failed to save chunk {},{}", new Object[]{chunkPos.x(), chunkPos.z(), var5});
         return false;
      }
   }
}
