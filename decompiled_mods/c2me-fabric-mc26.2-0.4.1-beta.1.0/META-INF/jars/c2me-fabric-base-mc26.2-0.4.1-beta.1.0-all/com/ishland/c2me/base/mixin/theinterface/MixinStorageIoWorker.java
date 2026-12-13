package com.ishland.c2me.base.mixin.theinterface;

import com.ishland.c2me.base.common.theinterface.IDirectStorage;
import com.ishland.c2me.base.mixin.access.IRegionBasedStorage;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.SequencedMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.IOWorker;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;
import net.minecraft.world.level.chunk.storage.IOWorker.PendingStore;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(IOWorker.class)
public abstract class MixinStorageIoWorker implements IDirectStorage {
   @Shadow
   @Final
   private SequencedMap<ChunkPos, PendingStore> pendingWrites;
   @Shadow
   @Final
   private RegionFileStorage storage;

   @Shadow
   protected abstract <T> CompletableFuture<T> submitTask(Supplier<T> var1);

   @Override
   public CompletableFuture<Void> setRawChunkData(ChunkPos pos, byte[] data) {
      return this.<CompletableFuture<Void>>submitTask(() -> this.c2me$setRawChunkData0(pos, data)).thenCompose(Function.identity());
   }

   @Unique
   @NotNull
   private CompletableFuture<Void> c2me$setRawChunkData0(ChunkPos pos, byte[] data) {
      PendingStore result = this.pendingWrites.get(pos);

      try {
         RegionFile regionFile = ((IRegionBasedStorage)this.storage).invokeGetRegionFile(pos);

         try (DataOutputStream out = regionFile.getChunkDataOutputStream(pos)) {
            out.write(data);
         }

         if (result != null) {
            result.result.complete(null);
         }
      } catch (IOException e) {
         return CompletableFuture.failedFuture(e);
      }

      return CompletableFuture.completedFuture(null);
   }

   @Override
   public CompletableFuture<Void> setRawChunkData(ChunkPos pos, CompletableFuture<byte[]> data) {
      return this.<CompletableFuture<Void>>submitTask(() -> this.c2me$setRawChunkData0(pos, data.toCompletableFuture().join()))
         .thenCompose(Function.identity());
   }
}
