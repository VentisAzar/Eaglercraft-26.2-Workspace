package com.ishland.c2me.rewrites.chunkio.common;

import com.google.common.base.Preconditions;
import com.ishland.c2me.base.common.theinterface.IDirectStorage;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.LongFunction;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.IOWorker;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import org.jetbrains.annotations.Nullable;

public class C2MEStorageVanillaInterface extends IOWorker implements IDirectStorage {
   private final C2MEStorageThread backend;

   public C2MEStorageVanillaInterface(RegionStorageInfo arg, Path path, boolean dsync, LongFunction<Executor> backgroundExecutorSupplier) {
      super(arg, path, dsync);
      this.backend = new C2MEStorageThread(arg, path, dsync, backgroundExecutorSupplier);
   }

   public CompletableFuture<Void> store(ChunkPos pos, @Nullable CompoundTag nbt) {
      return this.backend.setChunkData(pos.pack(), nbt).thenApply(Function.identity());
   }

   public CompletableFuture<Void> store(ChunkPos pos, Supplier<CompoundTag> nbtSupplier) {
      return this.backend.setChunkData(pos.pack(), CompletableFuture.supplyAsync(nbtSupplier, Thread::startVirtualThread));
   }

   public CompletableFuture<Optional<CompoundTag>> loadAsync(ChunkPos pos) {
      return this.backend.getChunkData(pos.pack(), null).thenApply(Optional::ofNullable);
   }

   public CompletableFuture<Void> setRawChunkData(ChunkPos pos, CompletableFuture<byte[]> data) {
      return this.backend.setChunkDataRaw(pos.pack(), data);
   }

   public CompletableFuture<Void> synchronize(boolean sync) {
      return this.backend.flush(true);
   }

   public CompletableFuture<Void> scanChunk(ChunkPos pos, StreamTagVisitor scanner) {
      Preconditions.checkNotNull(scanner, "scanner");
      return this.backend.getChunkData(pos.pack(), scanner).thenApply(unused -> null);
   }

   public void close() {
      this.backend.close().join();
   }

   public boolean isOldChunkAround(ChunkPos chunkPos, int i) {
      return super.isOldChunkAround(chunkPos, i);
   }

   public CompletableFuture<Void> setRawChunkData(ChunkPos pos, byte[] data) {
      this.backend.setChunkData(pos.pack(), data);
      return CompletableFuture.completedFuture(null);
   }

   public RegionStorageInfo storageInfo() {
      return this.backend.getStorageKey();
   }
}
