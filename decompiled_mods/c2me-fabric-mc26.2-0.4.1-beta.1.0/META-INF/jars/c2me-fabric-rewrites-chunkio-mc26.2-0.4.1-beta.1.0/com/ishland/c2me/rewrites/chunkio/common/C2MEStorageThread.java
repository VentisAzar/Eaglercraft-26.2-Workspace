package com.ishland.c2me.rewrites.chunkio.common;

import com.ibm.asyncutil.util.Either;
import com.ishland.c2me.base.common.GlobalExecutors;
import com.ishland.c2me.base.common.structs.RawByteArrayOutputStream;
import com.ishland.c2me.base.common.util.SneakyThrow;
import com.ishland.c2me.base.mixin.access.IRegionBasedStorage;
import com.ishland.c2me.base.mixin.access.IRegionFile;
import io.netty.util.internal.PlatformDependent;
import it.unimi.dsi.fastutil.longs.Long2ReferenceLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.Queue;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.function.LongFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class C2MEStorageThread extends Thread {
   private static final Logger LOGGER = LoggerFactory.getLogger("C2ME Storage");
   private static final AtomicLong SERIAL = new AtomicLong(0L);
   private final AtomicBoolean closing = new AtomicBoolean(false);
   private final CompletableFuture<Void> closeFuture = new CompletableFuture<>();
   private final RegionFileStorage storage;
   private final AtomicInteger taskSize = new AtomicInteger();
   private final Long2ReferenceLinkedOpenHashMap<CompletionStage<Either<CompoundTag, byte[]>>> writeBacklog = new Long2ReferenceLinkedOpenHashMap();
   private final Long2ReferenceLinkedOpenHashMap<CompletionStage<Either<CompoundTag, byte[]>>> cache = new Long2ReferenceLinkedOpenHashMap();
   private final Queue<Runnable> pendingTasks = PlatformDependent.newMpscQueue();
   private final LongFunction<Executor> backgroundExecutorSupplier;
   private final Executor executor = command -> {
      if (Thread.currentThread() == this) {
         command.run();
      } else {
         boolean empty = this.taskSize.getAndIncrement() == 0;
         this.pendingTasks.add(command);
         if (empty) {
            this.wakeUp();
         }
      }
   };
   private final ObjectArraySet<CompletableFuture<Void>> writeFutures = new ObjectArraySet();
   private final Object sync = new Object();

   public C2MEStorageThread(RegionStorageInfo arg, Path path, boolean dsync, LongFunction<Executor> backgroundExecutorSupplier) {
      this.storage = new RegionFileStorage(arg, path, dsync);
      if (backgroundExecutorSupplier != null) {
         this.backgroundExecutorSupplier = backgroundExecutorSupplier;
      } else {
         Executor executor1 = GlobalExecutors.prioritizedScheduler.executor(16);
         this.backgroundExecutorSupplier = unused -> executor1;
      }

      this.setName("C2ME Storage #%d".formatted(SERIAL.incrementAndGet()));
      this.setDaemon(true);
      this.setUncaughtExceptionHandler((t, e) -> LOGGER.error("Thread %s died".formatted(t), e));
      this.start();
   }

   @Override
   public void run() {
      while (true) {
         boolean hasWork = false;
         hasWork |= this.pollTasks();
         this.runWriteFutureGC();
         if (!hasWork) {
            if (this.closing.get()) {
               this.flush0(true);

               try {
                  this.storage.close();
               } catch (Throwable t) {
                  LOGGER.error("Error closing storage", t);
               }

               this.closeFuture.complete(null);
               LOGGER.info("Storage thread {} stopped", this);
               return;
            }

            synchronized (this.sync) {
               if (this.taskSize.get() == 0 && !this.closing.get()) {
                  try {
                     this.sync.wait();
                  } catch (InterruptedException var6) {
                  }
               }
            }
         }
      }
   }

   private boolean pollTasks() {
      boolean hasWork = false;
      hasWork = this.handleTasks() || hasWork;
      return this.writeBacklog() || hasWork;
   }

   private boolean hasPendingTasks() {
      return !this.pendingTasks.isEmpty() || !this.writeBacklog.isEmpty();
   }

   private void wakeUp() {
      synchronized (this.sync) {
         this.sync.notifyAll();
      }
   }

   public CompletableFuture<CompoundTag> getChunkData(long pos, StreamTagVisitor scanner) {
      CompletableFuture<CompoundTag> future = new CompletableFuture<>();
      if (this.closing.get()) {
         future.completeExceptionally(new CancellationException());
         return future.thenApply(Function.identity());
      } else {
         this.executor.execute(() -> this.read0(pos, future, scanner));
         return future.thenApply(Function.identity());
      }
   }

   public CompletableFuture<Void> setChunkData(long pos, @Nullable CompoundTag nbt) {
      CompletableFuture<Void> future = new CompletableFuture<>();
      this.executor.execute(() -> {
         this.write0(pos, CompletableFuture.completedFuture(nbt != null ? Either.left(nbt) : null));
         future.complete(null);
      });
      return future;
   }

   public CompletableFuture<Void> setChunkData(long pos, @Nullable byte[] data) {
      CompletableFuture<Void> future = new CompletableFuture<>();
      this.executor.execute(() -> {
         this.write0(pos, CompletableFuture.completedFuture(data != null ? Either.right(data) : null));
         future.complete(null);
      });
      return future;
   }

   public CompletableFuture<Void> setChunkData(long pos, CompletionStage<CompoundTag> nbtFuture) {
      CompletableFuture<Void> future = new CompletableFuture<>();
      this.executor.execute(() -> {
         this.write0(pos, nbtFuture.thenApply(nbt -> nbt != null ? Either.left(nbt) : null));
         future.complete(null);
      });
      return future;
   }

   public CompletableFuture<Void> setChunkDataRaw(long pos, CompletionStage<byte[]> dataFuture) {
      CompletableFuture<Void> future = new CompletableFuture<>();
      this.executor.execute(() -> {
         this.write0(pos, dataFuture.thenApply(data -> data != null ? Either.right(data) : null));
         future.complete(null);
      });
      return future;
   }

   public CompletableFuture<Void> flush(boolean sync) {
      return CompletableFuture.runAsync(() -> this.flush0(sync), this.executor);
   }

   private void flush0(boolean sync) {
      try {
         while (true) {
            this.runWriteFutureGC();
            if (!this.handleTasks() && !this.writeBacklog()) {
               this.flushBacklog();
               if (sync) {
                  this.storage.flush();
               }
               break;
            }
         }
      } catch (Throwable t) {
         LOGGER.error("Error flushing storage", t);
      }
   }

   public RegionStorageInfo getStorageKey() {
      return this.storage.info();
   }

   public CompletableFuture<Void> close() {
      this.closing.set(true);
      this.wakeUp();
      return this.closeFuture.thenApply(Function.identity());
   }

   private boolean handleTasks() {
      boolean hasWork = false;

      Runnable runnable;
      while ((runnable = this.pendingTasks.poll()) != null) {
         hasWork = true;
         this.taskSize.decrementAndGet();

         try {
            runnable.run();
         } catch (Throwable t) {
            LOGGER.error("Error while executing task", t);
         }
      }

      return hasWork;
   }

   private void write0(long pos, CompletionStage<Either<CompoundTag, byte[]>> nbt) {
      this.cache.put(pos, nbt);
      this.writeBacklog.put(pos, nbt);
   }

   private void read0(long pos, CompletableFuture<CompoundTag> future, StreamTagVisitor scanner) {
      if (this.cache.containsKey(pos)) {
         CompletionStage<Either<CompoundTag, byte[]>> cachedFuture = (CompletionStage<Either<CompoundTag, byte[]>>)this.cache.get(pos);
         if (cachedFuture == null) {
            future.complete(null);
         } else {
            cachedFuture.whenComplete((cached, throwable) -> {
               if (throwable != null) {
                  this.executor.execute(() -> {
                     LOGGER.warn("Retrying read of chunk {} because previous write to chunk threw an exception", ChunkPos.unpack(pos));
                     this.read0(pos, future, scanner);
                  });
               } else {
                  if (cached == null) {
                     future.complete(null);
                  } else if (cached.left().isPresent()) {
                     if (scanner != null) {
                        this.backgroundExecutorSupplier.apply(pos).execute(() -> {
                           try {
                              ((CompoundTag)cached.left().get()).acceptAsRoot(scanner);
                              future.complete(null);
                           } catch (Throwable t) {
                              future.completeExceptionally(t);
                           }
                        });
                     } else {
                        future.complete((CompoundTag)cached.left().get());
                     }
                  } else {
                     CompletableFuture.<CompoundTag>supplyAsync(() -> {
                        try {
                           DataInputStream input = new DataInputStream(new ByteArrayInputStream((byte[])cached.right().get()));
                           if (scanner != null) {
                              NbtIo.parse(input, scanner, NbtAccounter.unlimitedHeap());
                              return null;
                           } else {
                              return NbtIo.read(input);
                           }
                        } catch (IOException e) {
                           SneakyThrow.sneaky(e);
                           return null;
                        }
                     }, this.backgroundExecutorSupplier.apply(pos)).thenAccept(future::complete).exceptionally(throwable1 -> {
                        future.completeExceptionally(throwable1);
                        return null;
                     });
                  }
               }
            });
         }
      } else {
         this.scheduleChunkRead(pos, future, scanner);
      }
   }

   private boolean writeBacklog() {
      if (!this.writeBacklog.isEmpty()) {
         long pos = this.writeBacklog.firstLongKey();
         CompletionStage<Either<CompoundTag, byte[]>> nbtFuture = (CompletionStage<Either<CompoundTag, byte[]>>)this.writeBacklog.removeFirst();
         this.writeChunk(pos, nbtFuture);
         return true;
      } else {
         return false;
      }
   }

   private void runWriteFutureGC() {
      this.writeFutures.removeIf(CompletableFuture::isDone);
   }

   private void flushBacklog() {
      while (!this.writeFutures.isEmpty()) {
         while (this.writeBacklog()) {
         }

         this.runWriteFutureGC();
         CompletableFuture<Void> allFuture = CompletableFuture.allOf(
            this.writeFutures.stream().map(future -> future.exceptionally(unused -> null)).distinct().toArray(CompletableFuture[]::new)
         );

         while (!allFuture.isDone()) {
            this.handleTasks();
         }

         this.runWriteFutureGC();
      }
   }

   private void scheduleChunkRead(long pos, CompletableFuture<CompoundTag> future, StreamTagVisitor scanner) {
      try {
         ChunkPos pos1 = ChunkPos.unpack(pos);
         RegionFile regionFile = ((IRegionBasedStorage)this.storage).invokeGetRegionFile(pos1);
         DataInputStream chunkInputStream = regionFile.getChunkDataInputStream(pos1);
         if (chunkInputStream == null) {
            future.complete(null);
            return;
         }

         CompletableFuture.<CompoundTag>supplyAsync(() -> {
            try (DataInputStream inputStream = chunkInputStream) {
               if (scanner != null) {
                  NbtIo.parse(inputStream, scanner, NbtAccounter.unlimitedHeap());
                  return null;
               } else {
                  return NbtIo.read(inputStream);
               }
            } catch (Throwable t) {
               SneakyThrow.sneaky(tx);
               return null;
            }
         }, this.backgroundExecutorSupplier.apply(pos)).handle((compound, throwable) -> {
            if (throwable != null) {
               future.completeExceptionally(throwable);
            } else {
               future.complete(compound);
            }

            return null;
         });
      } catch (Throwable t) {
         future.completeExceptionally(t);
      }
   }

   private void writeChunk(long pos, CompletionStage<Either<CompoundTag, byte[]>> nbtFuture) {
      CompletionStage<Void> writeFuture1 = nbtFuture.thenAcceptAsync(nbt -> {
         if (nbt == null) {
            if (this.cache.get(pos) == nbtFuture) {
               try {
                  ChunkPos pos1 = ChunkPos.unpack(pos);
                  RegionFile regionFile = ((IRegionBasedStorage)this.storage).invokeGetRegionFile(pos1);
                  regionFile.clear(pos1);
               } catch (Throwable t) {
                  LOGGER.error("Error writing chunk %s".formatted(ChunkPos.unpack(pos)), t);
               }

               this.cache.remove(pos);
            }
         } else {
            ChunkPos pos1 = ChunkPos.unpack(pos);

            RegionFileVersion compressionFormat;
            try {
               RegionFile regionFile = ((IRegionBasedStorage)this.storage).invokeGetRegionFile(pos1);
               compressionFormat = ((IRegionFile)regionFile).getCompressionFormat();
            } catch (Throwable t) {
               LOGGER.warn("Failed to get compression format for chunk %s".formatted(pos1), t);
               compressionFormat = RegionFileVersion.getSelected();
            }

            RegionFileVersion finalCompressionFormat = compressionFormat;
            CompletableFuture<Void> future = CompletableFuture.<RawByteArrayOutputStream>supplyAsync(() -> {
               try {
                  RawByteArrayOutputStream out = new RawByteArrayOutputStream(8096);
                  out.write(0);
                  out.write(0);
                  out.write(0);
                  out.write(0);
                  out.write(finalCompressionFormat.getId());

                  try (DataOutputStream dataOutputStream = new DataOutputStream(finalCompressionFormat.wrap(out))) {
                     if (nbt.left().isPresent()) {
                        NbtIo.write((CompoundTag)nbt.left().get(), dataOutputStream);
                     } else {
                        dataOutputStream.write((byte[])nbt.right().get());
                     }
                  }

                  return out;
               } catch (Throwable t) {
                  SneakyThrow.sneaky(t);
                  return null;
               }
            }, GlobalExecutors.prioritizedScheduler.executor(16)).thenAcceptAsync(bytes -> {
               if (this.cache.remove(pos, nbtFuture)) {
                  try {
                     ChunkPos pos1x = ChunkPos.unpack(pos);
                     RegionFile regionFile = ((IRegionBasedStorage)this.storage).invokeGetRegionFile(pos1x);
                     ByteBuffer byteBuffer = bytes.asByteBuffer();
                     byteBuffer.putInt(0, bytes.size() - 5 + 1);
                     ((IRegionFile)regionFile).invokeWriteChunk(pos1x, byteBuffer);
                  } catch (Throwable t) {
                     SneakyThrow.sneaky(t);
                  }
               }
            }, this.executor).handleAsync((unused, throwable) -> {
               if (throwable != null) {
                  LOGGER.error("Error writing chunk %s".formatted(ChunkPos.unpack(pos)), throwable);
               }

               return null;
            }, this.executor);
            this.writeFutures.add(future);
         }
      }, this.executor);
      this.writeFutures.add(writeFuture1.toCompletableFuture());
   }

   private record ReadRequest(long pos, CompletableFuture<CompoundTag> future, @Nullable StreamTagVisitor scanner) {
   }

   private record WriteRequest(long pos, Either<CompoundTag, byte[]> nbt) {
   }
}
