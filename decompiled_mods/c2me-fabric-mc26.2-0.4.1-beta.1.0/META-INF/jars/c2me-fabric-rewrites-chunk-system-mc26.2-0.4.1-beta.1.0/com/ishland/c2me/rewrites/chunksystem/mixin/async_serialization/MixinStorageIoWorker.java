package com.ishland.c2me.rewrites.chunksystem.mixin.async_serialization;

import com.ishland.c2me.rewrites.chunksystem.common.async_chunkio.ChunkIoThreadingExecutorUtils;
import java.util.BitSet;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.LockSupport;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.visitors.CollectFields;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.IOWorker;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IOWorker.class)
public abstract class MixinStorageIoWorker {
   @Shadow
   @Final
   private static Logger LOGGER;
   private ExecutorService threadExecutor;

   @Shadow
   public abstract CompletableFuture<Optional<CompoundTag>> loadAsync(ChunkPos var1);

   @Shadow
   protected abstract boolean isOldChunk(CompoundTag var1);

   @Shadow
   public abstract CompletableFuture<Void> scanChunk(ChunkPos var1, StreamTagVisitor var2);

   @ModifyArg(
      method = "<init>",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/thread/PriorityConsecutiveExecutor;<init>(ILjava/util/concurrent/Executor;Ljava/lang/String;)V")
   )
   private Executor redirectIoWorkerExecutor(Executor executor) {
      return this.threadExecutor = Executors.newSingleThreadExecutor(ChunkIoThreadingExecutorUtils.ioWorkerFactory);
   }

   @Inject(method = "close", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/thread/PriorityConsecutiveExecutor;close()V", shift = Shift.AFTER))
   private void onClose(CallbackInfo ci) {
      this.threadExecutor.shutdown();

      while (!this.threadExecutor.isTerminated()) {
         LockSupport.parkNanos("Waiting for thread executor termination", 100000L);
      }
   }

   @Overwrite
   private CompletableFuture<BitSet> createOldDataForRegion(int chunkX, int chunkZ) {
      ChunkPos chunkPos = ChunkPos.minFromRegion(chunkX, chunkZ);
      ChunkPos chunkPos2 = ChunkPos.maxFromRegion(chunkX, chunkZ);
      BitSet bitSet = new BitSet();
      CompletableFuture[] futures = ChunkPos.rangeClosed(chunkPos, chunkPos2)
         .map(
            chunkPosx -> {
               CollectFields selectiveNbtCollector = new CollectFields(
                  new FieldSelector[]{new FieldSelector(IntTag.TYPE, "DataVersion"), new FieldSelector(CompoundTag.TYPE, "blending_data")}
               );
               return this.scanChunk(chunkPosx, selectiveNbtCollector).thenRun(() -> {
                  if (selectiveNbtCollector.getResult() instanceof CompoundTag nbtCompound && this.isOldChunk(nbtCompound)) {
                     int i = chunkPosx.getRegionLocalZ() * 32 + chunkPosx.getRegionLocalX();
                     synchronized (bitSet) {
                        bitSet.set(i);
                     }
                  }
               }).exceptionally(throwable -> {
                  LOGGER.warn("Failed to scan chunk {}", chunkPosx, throwable);
                  return null;
               });
            }
         )
         .toArray(CompletableFuture[]::new);
      return CompletableFuture.allOf(futures).thenApply(unused -> bitSet);
   }
}
