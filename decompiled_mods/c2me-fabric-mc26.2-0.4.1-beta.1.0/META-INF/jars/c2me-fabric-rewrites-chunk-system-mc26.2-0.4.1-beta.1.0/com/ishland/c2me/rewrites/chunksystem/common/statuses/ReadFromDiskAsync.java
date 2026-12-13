package com.ishland.c2me.rewrites.chunksystem.common.statuses;

import com.ishland.c2me.base.common.threadstate.ThreadInstrumentation;
import com.ishland.c2me.base.common.threadstate.ThreadState.WorkClosable;
import com.ishland.c2me.base.common.util.RxJavaUtils;
import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorage;
import com.ishland.c2me.base.mixin.access.IVersionedChunkStorage;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkLoadingContext;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkState;
import com.ishland.c2me.rewrites.chunksystem.common.async_chunkio.ChunkIoMainThreadTaskUtils;
import com.ishland.c2me.rewrites.chunksystem.common.threadstate.ChunkTaskWork;
import com.ishland.flowsched.scheduler.Cancellable;
import com.ishland.flowsched.scheduler.ItemHolder;
import com.ishland.flowsched.scheduler.KeyStatusPair;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ReadFromDiskAsync extends ReadFromDisk {
   private static final Logger LOGGER = LoggerFactory.getLogger("ReadFromDiskAsync");

   public ReadFromDiskAsync(int ordinal) {
      super(ordinal);
   }

   @Override
   public Completable upgradeToThis(ChunkLoadingContext context, Cancellable cancellable) {
      Single<ProtoChunk> single = this.invokeAsyncLoad(context)
         .retryWhen(RxJavaUtils.retryWithExponentialBackoff(3, 200L, new Throwable[0]))
         .onErrorResumeNext(
            throwable -> {
               LOGGER.error("Failed to load chunk {} fully asynchronously, falling back to normal loading", context.holder().getKey(), throwable);
               return this.invokeVanillaLoad(context)
                  .retryWhen(
                     RxJavaUtils.retryWithExponentialBackoff(
                        3, 200L, new Throwable[]{new RuntimeException("Failed to load chunk fully asynchronously, falling back to normal loading", throwable)}
                     )
                  );
            }
         );
      return this.finalizeLoading(context, single);
   }

   @NonNull
   protected Single<ProtoChunk> invokeAsyncLoad(ChunkLoadingContext context) {
      return this.invokeInitialChunkRead(context)
         .map(
            chunkSerializer -> {
               WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, true));

               Pair var13;
               label78: {
                  try {
                     ReferenceArrayList<Runnable> mainThreadQueue = new ReferenceArrayList();
                     if (chunkSerializer.isPresent()) {
                        ChunkIoMainThreadTaskUtils.push(mainThreadQueue);

                        try {
                           var13 = Pair.of(
                              ((SerializableChunkData)chunkSerializer.get())
                                 .read(
                                    ((IThreadedAnvilChunkStorage)context.tacs()).getWorld(),
                                    ((IThreadedAnvilChunkStorage)context.tacs()).getPointOfInterestStorage(),
                                    ((IVersionedChunkStorage)context.tacs()).invokeGetStorageKey(),
                                    (ChunkPos)context.holder().getKey()
                                 ),
                              mainThreadQueue
                           );
                           break label78;
                        } finally {
                           ChunkIoMainThreadTaskUtils.pop(mainThreadQueue);
                        }
                     }

                     var13 = Pair.of(this.createEmptyProtoChunk(context), mainThreadQueue);
                  } catch (Throwable t$) {
                     if (ignored != null) {
                        try {
                           ignored.close();
                        } catch (Throwable x2) {
                           t$.addSuppressed(x2);
                        }
                     }

                     throw t$;
                  }

                  if (ignored != null) {
                     ignored.close();
                  }

                  return var13;
               }

               if (ignored != null) {
                  ignored.close();
               }

               return var13;
            }
         )
         .flatMap(pair -> this.postChunkLoading(context, (ProtoChunk)pair.first()).toSingleDefault(pair))
         .observeOn(Schedulers.from(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor()))
         .map(pair -> {
            WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, true));

            try {
               ChunkIoMainThreadTaskUtils.drainQueue((ReferenceArrayList<Runnable>)pair.second());
            } catch (Throwable t$) {
               if (ignored != null) {
                  try {
                     ignored.close();
                  } catch (Throwable x2) {
                     t$.addSuppressed(x2);
                  }
               }

               throw t$;
            }

            if (ignored != null) {
               ignored.close();
            }

            return (ProtoChunk)pair.first();
         });
   }

   @Override
   public KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] getDependenciesToRemove(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder) {
      return EMPTY_DEPENDENCIES;
   }

   @Override
   public KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] getDependenciesToAdd(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder) {
      return EMPTY_DEPENDENCIES;
   }
}
