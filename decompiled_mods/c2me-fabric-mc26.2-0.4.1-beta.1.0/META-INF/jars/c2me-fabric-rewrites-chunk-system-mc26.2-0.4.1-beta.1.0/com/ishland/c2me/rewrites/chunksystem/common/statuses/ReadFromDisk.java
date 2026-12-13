package com.ishland.c2me.rewrites.chunksystem.common.statuses;

import com.ibm.asyncutil.util.Either;
import com.ishland.c2me.base.common.GlobalExecutors;
import com.ishland.c2me.base.common.config.ModStatuses;
import com.ishland.c2me.base.common.registry.SerializerAccess;
import com.ishland.c2me.base.common.theinterface.IDirectStorage;
import com.ishland.c2me.base.common.threadstate.ThreadInstrumentation;
import com.ishland.c2me.base.common.threadstate.ThreadState.WorkClosable;
import com.ishland.c2me.base.common.util.RxJavaUtils;
import com.ishland.c2me.base.mixin.access.IServerLightingProvider;
import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorage;
import com.ishland.c2me.base.mixin.access.IVersionedChunkStorage;
import com.ishland.c2me.base.mixin.access.IWorldChunk;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkLoadingContext;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkState;
import com.ishland.c2me.rewrites.chunksystem.common.Config;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkHolderVanillaInterface;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkStatus;
import com.ishland.c2me.rewrites.chunksystem.common.async_chunkio.AsyncSerializationUtil;
import com.ishland.c2me.rewrites.chunksystem.common.async_chunkio.BlendingInfoUtil;
import com.ishland.c2me.rewrites.chunksystem.common.async_chunkio.ProtoChunkExtension;
import com.ishland.c2me.rewrites.chunksystem.common.ducks.IPOIUnloading;
import com.ishland.c2me.rewrites.chunksystem.common.fapi.LifecycleEventInvoker;
import com.ishland.c2me.rewrites.chunksystem.common.threadstate.ChunkTaskWork;
import com.ishland.flowsched.scheduler.Cancellable;
import com.ishland.flowsched.scheduler.ItemHolder;
import com.ishland.flowsched.scheduler.KeyStatusPair;
import com.ishland.flowsched.util.Assertions;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ReadFromDisk extends NewChunkStatus {
   private static final Logger LOGGER = LoggerFactory.getLogger("ReadFromDisk");

   public ReadFromDisk(int ordinal) {
      super(ordinal, ChunkStatus.EMPTY);
   }

   public Completable upgradeToThis(ChunkLoadingContext context, Cancellable cancellable) {
      Single<ProtoChunk> single = this.invokeVanillaLoad(context).retryWhen(RxJavaUtils.retryWithExponentialBackoff(5, 100L, new Throwable[0]));
      return this.finalizeLoading(context, single);
   }

   @NotNull
   protected Completable finalizeLoading(ChunkLoadingContext context, Single<ProtoChunk> single) {
      return single.doOnError(
            throwable -> {
               MinecraftServer server = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld().getServer();
               server.execute(
                  () -> server.reportChunkLoadFailure(
                     throwable, ((IVersionedChunkStorage)context.tacs()).invokeGetStorageKey(), (ChunkPos)context.holder().getKey()
                  )
               );
            }
         )
         .onErrorResumeNext(throwable -> Config.recoverFromErrors ? Single.just(this.createEmptyProtoChunk(context)) : Single.error(throwable))
         .doOnSuccess(chunk -> {
            context.holder().getItem().set(new ChunkState(chunk, chunk, ChunkStatus.EMPTY, chunk instanceof ImposterProtoChunk));
            if (!Config.lowMemoryMode) {
               ((NewChunkHolderVanillaInterface)context.holder().getUserData().get()).triggerDeferredLoad(NewChunkStatus.DISK);
            }
         })
         .ignoreElement()
         .cache();
   }

   @NonNull
   protected Single<ProtoChunk> invokeVanillaLoad(ChunkLoadingContext context) {
      return this.invokeInitialChunkRead(context)
         .observeOn(Schedulers.from(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor()))
         .map(
            chunkSerializer -> {
               Assertions.assertTrue(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor().isSameThread());
               WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, true));

               ProtoChunk var8;
               label43: {
                  try {
                     if (chunkSerializer.isPresent()) {
                        var8 = ((SerializableChunkData)chunkSerializer.get())
                           .read(
                              ((IThreadedAnvilChunkStorage)context.tacs()).getWorld(),
                              ((IThreadedAnvilChunkStorage)context.tacs()).getPointOfInterestStorage(),
                              ((IVersionedChunkStorage)context.tacs()).invokeGetStorageKey(),
                              (ChunkPos)context.holder().getKey()
                           );
                        break label43;
                     }

                     var8 = this.createEmptyProtoChunk(context);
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

                  return var8;
               }

               if (ignored != null) {
                  ignored.close();
               }

               return var8;
            }
         )
         .flatMap(protoChunk -> this.postChunkLoading(context, protoChunk).toSingleDefault(protoChunk));
   }

   @NotNull
   protected Completable postChunkLoading(ChunkLoadingContext context, ProtoChunk protoChunk) {
      WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, true));

      Completable var11;
      label50: {
         Completable var7;
         try {
            ServerLevel world = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
            ChunkPos pos = (ChunkPos)context.holder().getKey();
            protoChunk = protoChunk != null ? protoChunk : new ProtoChunk(pos, UpgradeData.EMPTY, world, world.palettedContainerFactory(), null);
            if (protoChunk.getBelowZeroRetrogen() == null && protoChunk.getPersistedStatus().getChunkType() != ChunkType.PROTOCHUNK) {
               var11 = Completable.complete();
               break label50;
            }

            ProtoChunk finalProtoChunk = protoChunk;
            var7 = Single.defer(() -> Single.fromCompletionStage(BlendingInfoUtil.getBlendingInfos(((IVersionedChunkStorage)context.tacs()).getWorker(), pos)))
               .doOnSuccess(bitSets -> ((ProtoChunkExtension)finalProtoChunk).setBlendingInfo(pos, bitSets))
               .ignoreElement();
         } catch (Throwable var9) {
            if (ignored != null) {
               try {
                  ignored.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }
            }

            throw var9;
         }

         if (ignored != null) {
            ignored.close();
         }

         return var7;
      }

      if (ignored != null) {
         ignored.close();
      }

      return var11;
   }

   @NotNull
   protected Single<Optional<SerializableChunkData>> invokeInitialChunkRead(ChunkLoadingContext context) {
      return Single.defer(
            () -> Single.fromCompletionStage(((IThreadedAnvilChunkStorage)context.tacs()).invokeGetUpdatedChunkNbt((ChunkPos)context.holder().getKey()))
         )
         .map(optional -> optional.map(nbtCompound -> {
            WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, true));

            SerializableChunkData var6;
            try {
               ServerLevel world = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
               SerializableChunkData chunkSerializer = SerializableChunkData.parse(world, world.palettedContainerFactory(), nbtCompound);
               if (chunkSerializer == null) {
                  LOGGER.error("Chunk file at {} is missing level data, skipping", context.holder().getKey());
               }

               var6 = chunkSerializer;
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

            return var6;
         }))
         .zipWith(
            Completable.defer(
                  () -> Completable.fromCompletionStage(
                     ((IThreadedAnvilChunkStorage)context.tacs()).getPointOfInterestStorage().prefetch((ChunkPos)context.holder().getKey())
                  )
               )
               .toSingleDefault(ReadFromDisk.class),
            (chunkSerializer, o) -> chunkSerializer
         );
   }

   @NotNull
   protected ProtoChunk createEmptyProtoChunk(ChunkLoadingContext context) {
      WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, true));

      ProtoChunk var4;
      try {
         ServerLevel world = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
         var4 = new ProtoChunk((ChunkPos)context.holder().getKey(), UpgradeData.EMPTY, world, world.palettedContainerFactory(), null);
      } catch (Throwable var6) {
         if (ignored != null) {
            try {
               ignored.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }
         }

         throw var6;
      }

      if (ignored != null) {
         ignored.close();
      }

      return var4;
   }

   public Completable postUpgradeToThis(ChunkLoadingContext context) {
      return Completable.complete();
   }

   public Completable preDowngradeFromThis(ChunkLoadingContext context, Cancellable cancellable) {
      return Completable.defer(() -> Completable.fromCompletionStage(this.syncWithLightEngine(context)))
         .observeOn(Schedulers.from(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor()))
         .andThen(observer -> {
            if (context.holder().getTargetStatus().ordinal() > this.ordinal()) {
               cancellable.cancel();
               observer.onError(new CancellationException());
            } else {
               observer.onComplete();
            }
         });
   }

   public Completable downgradeFromThis(ChunkLoadingContext context, Cancellable cancellable) {
      AtomicBoolean loadedToWorld = new AtomicBoolean(false);
      return Completable.defer(() -> {
         Assertions.assertTrue(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor().isSameThread());
         WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, false));

         Completable var13;
         try {
            ChunkState chunkState = (ChunkState)context.holder().getItem().get();
            ChunkAccess chunk = chunkState.chunk();
            if (chunk instanceof ImposterProtoChunk protoChunk) {
               chunk = protoChunk.getWrapped();
            }

            if (chunk instanceof LevelChunk worldChunk) {
               loadedToWorld.set(((IWorldChunk)worldChunk).isLoadedToWorld());
               worldChunk.setLoaded(false);
            }

            if (loadedToWorld.get() && ModStatuses.fabric_lifecycle_events_v1 && chunk instanceof LevelChunk worldChunk) {
               LifecycleEventInvoker.invokeChunkUnload(((IThreadedAnvilChunkStorage)context.tacs()).getWorld(), worldChunk);
            }

            Completable asyncSaveFuture;
            if ((context.holder().getFlags() & 2) != 0 && chunk instanceof ProtoChunk) {
               LOGGER.warn("Not saving partially generated broken chunk {}", context.holder().getKey());
               asyncSaveFuture = Completable.complete();
            } else if (chunk instanceof LevelChunk && !chunkState.reachedStatus().isOrAfter(ChunkStatus.FULL)) {
               asyncSaveFuture = Completable.complete();
            } else {
               asyncSaveFuture = this.asyncSave(context, chunk);
            }

            if (loadedToWorld.get() && chunk instanceof LevelChunk worldChunk) {
               ((IThreadedAnvilChunkStorage)context.tacs()).getWorld().unload(worldChunk);
            }

            ((IServerLightingProvider)((IThreadedAnvilChunkStorage)context.tacs()).getLightingProvider()).invokeUpdateChunkStatus(chunk.getPos());
            ((IThreadedAnvilChunkStorage)context.tacs()).getLightingProvider().tryScheduleUpdate();
            ((IThreadedAnvilChunkStorage)context.tacs()).getChunkToNextSaveTimeMs().remove(chunk.getPos().pack());
            ((IPOIUnloading)((IThreadedAnvilChunkStorage)context.tacs()).getPointOfInterestStorage()).c2me$unloadPoi((ChunkPos)context.holder().getKey());
            context.holder().getItem().set(new ChunkState(null, null, null, false));
            var13 = asyncSaveFuture;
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
      });
   }

   private Completable asyncSave(ChunkLoadingContext context, ChunkAccess chunk) {
      ((IThreadedAnvilChunkStorage)context.tacs()).getPointOfInterestStorage().flush(chunk.getPos());
      if (!chunk.tryMarkSaved()) {
         return Completable.complete();
      }

      ChunkPos chunkPos = chunk.getPos();
      SerializableChunkData serializer;
      if (Config.asyncSerialization) {
         serializer = ScopedValue.where(AsyncSerializationUtil.duringUnloadSerialization, null)
            .call(() -> SerializableChunkData.copyOf(((IThreadedAnvilChunkStorage)context.tacs()).getWorld(), chunk));
      } else {
         serializer = SerializableChunkData.copyOf(((IThreadedAnvilChunkStorage)context.tacs()).getWorld(), chunk);
      }

      return Single.fromCallable(() -> {
            WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, false));

            Either t$;
            try {
               t$ = SerializerAccess.getSerializer().serialize(serializer);
            } catch (Throwable t$x) {
               if (ignored != null) {
                  try {
                     ignored.close();
                  } catch (Throwable x2) {
                     t$x.addSuppressed(x2);
                  }
               }

               throw t$x;
            }

            if (ignored != null) {
               ignored.close();
            }

            return t$;
         })
         .subscribeOn(Schedulers.from(GlobalExecutors.prioritizedScheduler.executor(16)))
         .flatMapCompletable(
            either -> {
               if (either.left().isPresent()) {
                  CompoundTag nbtCompound = (CompoundTag)either.left().get();
                  return Completable.fromCompletionStage(context.tacs().write(chunkPos, () -> nbtCompound));
               } else {
                  return Completable.fromCompletionStage(
                     ((IDirectStorage)((IVersionedChunkStorage)context.tacs()).getWorker()).setRawChunkData(chunkPos, (byte[])either.right().get())
                  );
               }
            }
         );
   }

   protected CompletionStage<?> syncWithLightEngine(ChunkLoadingContext context) {
      return ((IThreadedAnvilChunkStorage)context.tacs())
         .getLightingProvider()
         .waitForPendingTasks(((ChunkPos)context.holder().getKey()).x(), ((ChunkPos)context.holder().getKey()).z());
   }

   @Override
   public String toString() {
      return "minecraft:empty";
   }

   public KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] getDependenciesToRemove(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder) {
      return EMPTY_DEPENDENCIES;
   }

   public KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] getDependenciesToAdd(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder) {
      return EMPTY_DEPENDENCIES;
   }
}
