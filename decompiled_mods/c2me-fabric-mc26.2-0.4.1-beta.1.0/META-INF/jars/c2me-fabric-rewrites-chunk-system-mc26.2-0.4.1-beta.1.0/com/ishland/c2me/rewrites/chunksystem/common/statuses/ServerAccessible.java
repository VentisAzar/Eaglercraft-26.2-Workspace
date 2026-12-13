package com.ishland.c2me.rewrites.chunksystem.common.statuses;

import com.google.common.base.Preconditions;
import com.ishland.c2me.base.common.config.ModStatuses;
import com.ishland.c2me.base.common.threadstate.ThreadInstrumentation;
import com.ishland.c2me.base.common.threadstate.ThreadState.WorkClosable;
import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorage;
import com.ishland.c2me.base.mixin.access.IWorldChunk;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkLoadingContext;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkState;
import com.ishland.c2me.rewrites.chunksystem.common.Config;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkHolderVanillaInterface;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkStatus;
import com.ishland.c2me.rewrites.chunksystem.common.compat.lithium.LithiumChunkStatusTrackerInvoker;
import com.ishland.c2me.rewrites.chunksystem.common.ducks.WorldChunkExtension;
import com.ishland.c2me.rewrites.chunksystem.common.fapi.LifecycleEventInvoker;
import com.ishland.c2me.rewrites.chunksystem.common.threadstate.ChunkTaskWork;
import com.ishland.flowsched.scheduler.Cancellable;
import com.ishland.flowsched.util.Assertions;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter.ScopedCollector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput.ValueInputList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ServerAccessible extends NewChunkStatus {
   private static final Logger LOGGER = LoggerFactory.getLogger(ServerAccessible.class);

   public ServerAccessible(int ordinal) {
      super(ordinal, ChunkStatus.FULL);
   }

   public Completable upgradeToThis(ChunkLoadingContext context, Cancellable cancellable) {
      ChunkAccess chunk = ((ChunkState)context.holder().getItem().get()).chunk();
      Preconditions.checkState(chunk instanceof ProtoChunk, "Chunk must be a proto chunk");
      ProtoChunk protoChunk = (ProtoChunk)chunk;
      if (Config.asyncSerialization) {
         ServerLevel serverWorld = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
         LevelChunk worldChunk = toFullChunk(protoChunk, serverWorld);
         ImposterProtoChunk wrapperProtoChunk = new ImposterProtoChunk(worldChunk, false);
         return Completable.fromRunnable(() -> this.upgrade0(context, protoChunk, worldChunk, wrapperProtoChunk))
            .subscribeOn(Schedulers.from(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor()));
      } else {
         return Completable.fromRunnable(() -> {
            ServerLevel serverWorldx = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
            LevelChunk worldChunkx = toFullChunk(protoChunk, serverWorldx);
            ImposterProtoChunk wrapperProtoChunkx = new ImposterProtoChunk(worldChunkx, false);
            this.upgrade0(context, protoChunk, worldChunkx, wrapperProtoChunkx);
         }).subscribeOn(Schedulers.from(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor()));
      }
   }

   private void upgrade0(ChunkLoadingContext context, ProtoChunk protoChunk, LevelChunk worldChunk, ImposterProtoChunk newProtoChunk) {
      Assertions.assertTrue(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor().isSameThread());
      WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, true));

      try {
         worldChunk.setFullStatus(((NewChunkHolderVanillaInterface)context.holder().getUserData().get())::getFullStatus);
         worldChunk.setUnsavedListener(((IThreadedAnvilChunkStorage)context.tacs()).getGenerationContext().unsavedListener());
         ((WorldChunkExtension)worldChunk).c2me$setBlockTicking(false);
         boolean wasFullChunk = protoChunk instanceof ImposterProtoChunk;
         context.holder().getItem().set(new ChunkState(worldChunk, newProtoChunk, ChunkStatus.FULL, wasFullChunk));
         if (!Config.delayFullChunkEvents) {
            invokeFullChunkEvents(context, worldChunk, wasFullChunk);
         }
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
   }

   public Completable postUpgradeToThis(ChunkLoadingContext context) {
      return !Config.delayFullChunkEvents ? Completable.complete() : Completable.fromRunnable(() -> {
         Assertions.assertTrue(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor().isSameThread());
         ChunkState chunkState = (ChunkState)context.holder().getItem().get();
         LevelChunk worldChunk = (LevelChunk)chunkState.chunk();
         invokeFullChunkEvents(context, worldChunk, chunkState.wasFullChunk());
      });
   }

   private static void invokeFullChunkEvents(ChunkLoadingContext context, LevelChunk worldChunk, boolean wasFullChunk) {
      ServerLevel serverWorld = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
      if (!((IWorldChunk)worldChunk).isLoadedToWorld()) {
         worldChunk.runPostLoad();
         worldChunk.setLoaded(true);
         worldChunk.registerAllBlockEntitiesAfterLevelLoad();
         worldChunk.registerTickContainerInLevel(serverWorld);
         if (ModStatuses.fabric_lifecycle_events_v1) {
            LifecycleEventInvoker.invokeChunkLoaded(serverWorld, worldChunk, !wasFullChunk);
         }
      }

      if (ModStatuses.fabric_lifecycle_events_v1) {
         LifecycleEventInvoker.invokeChunkLevelTypeChange(serverWorld, worldChunk, FullChunkStatus.INACCESSIBLE, FullChunkStatus.FULL);
      }

      ((IThreadedAnvilChunkStorage)context.tacs())
         .getCurrentChunkHolders()
         .put(((ChunkPos)context.holder().getKey()).pack(), (ChunkHolder)context.holder().getUserData().get());
      ((IThreadedAnvilChunkStorage)context.tacs()).setChunkHolderListDirty(true);
   }

   private static LevelChunk toFullChunk(ProtoChunk protoChunk, ServerLevel serverWorld) {
      LevelChunk worldChunk;
      if (protoChunk instanceof ImposterProtoChunk) {
         worldChunk = ((ImposterProtoChunk)protoChunk).getWrapped();
      } else {
         worldChunk = new LevelChunk(serverWorld, protoChunk, worldChunkx -> {
            ScopedCollector lv = new ScopedCollector(protoChunk.problemPath(), LOGGER);

            try {
               ValueInputList arg = TagValueInput.create(lv, serverWorld.registryAccess(), protoChunk.getEntities());
               if (!arg.isEmpty()) {
                  serverWorld.addWorldGenChunkEntities(EntityType.loadEntitiesRecursive(arg, serverWorld, EntitySpawnReason.LOAD));
               }
            } catch (Throwable t$) {
               try {
                  lv.close();
               } catch (Throwable x2) {
                  t$.addSuppressed(x2);
               }

               throw t$;
            }

            lv.close();
         });
      }

      return worldChunk;
   }

   public Completable preDowngradeFromThis(ChunkLoadingContext context, Cancellable cancellable) {
      return Completable.complete();
   }

   public Completable downgradeFromThis(ChunkLoadingContext context, Cancellable cancellable) {
      ChunkState state = (ChunkState)context.holder().getItem().get();
      ChunkAccess chunk = state.chunk();
      Preconditions.checkState(chunk instanceof LevelChunk, "Chunk must be a full chunk");
      return Completable.fromRunnable(
            () -> {
               Assertions.assertTrue(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor().isSameThread());
               WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, false));

               try {
                  ((IThreadedAnvilChunkStorage)context.tacs()).getCurrentChunkHolders().remove(((ChunkPos)context.holder().getKey()).pack());
                  ((IThreadedAnvilChunkStorage)context.tacs()).setChunkHolderListDirty(true);
                  LevelChunk worldChunk = (LevelChunk)chunk;
                  ServerLevel serverWorld = ((IThreadedAnvilChunkStorage)context.tacs()).getWorld();
                  if (ModStatuses.fabric_lifecycle_events_v1) {
                     LifecycleEventInvoker.invokeChunkLevelTypeChange(serverWorld, worldChunk, FullChunkStatus.FULL, FullChunkStatus.INACCESSIBLE);
                  }

                  LithiumChunkStatusTrackerInvoker.invokeOnChunkInaccessible(
                     ((IThreadedAnvilChunkStorage)context.tacs()).getWorld(), (ChunkPos)context.holder().getKey()
                  );
                  worldChunk.setFullStatus(null);
                  worldChunk.setUnsavedListener(pos -> {});
                  context.holder().getItem().set(new ChunkState(state.protoChunk(), state.protoChunk(), ChunkStatus.FULL, true));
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
            }
         )
         .subscribeOn(Schedulers.from(((IThreadedAnvilChunkStorage)context.tacs()).getMainThreadExecutor()));
   }

   @Override
   public String toString() {
      return "minecraft:full, Border";
   }
}
