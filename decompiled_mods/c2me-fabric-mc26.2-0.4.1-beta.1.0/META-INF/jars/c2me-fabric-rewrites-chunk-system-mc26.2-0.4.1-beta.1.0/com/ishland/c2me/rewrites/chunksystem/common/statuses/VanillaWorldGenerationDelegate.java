package com.ishland.c2me.rewrites.chunksystem.common.statuses;

import com.ishland.c2me.base.common.scheduler.LockTokenImpl;
import com.ishland.c2me.base.common.scheduler.ScheduledTask;
import com.ishland.c2me.base.common.scheduler.SchedulingManager;
import com.ishland.c2me.base.common.scheduler.LockTokenImpl.Usage;
import com.ishland.c2me.base.common.threadstate.ThreadInstrumentation;
import com.ishland.c2me.base.common.threadstate.ThreadState.WorkClosable;
import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorage;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkLoadingContext;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkState;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkStatus;
import com.ishland.c2me.rewrites.chunksystem.common.threadstate.ChunkTaskWork;
import com.ishland.flowsched.executor.LockToken;
import com.ishland.flowsched.scheduler.Cancellable;
import com.ishland.flowsched.scheduler.ItemHolder;
import com.ishland.flowsched.scheduler.KeyStatusPair;
import io.reactivex.rxjava3.core.Completable;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkDependencies;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VanillaWorldGenerationDelegate extends NewChunkStatus {
   private static final Logger LOGGER = LoggerFactory.getLogger("VanillaWorldGenerationDelegate");
   private final ChunkStatus status;
   private final KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] genDeps;
   private final KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] loadDeps;
   private final int genDepsRadius;
   private final int loadDepsRadius;
   @Nullable
   private final KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] toRemove;
   @Nullable
   private final KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] toAdd;

   private static KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] getDependencyFromStep(ChunkStep step) {
      ArrayList<KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>> deps = new ArrayList<>();
      ChunkDependencies directDependencies = step.directDependencies();

      for (int x = -directDependencies.getRadius(); x <= directDependencies.getRadius(); x++) {
         for (int z = -directDependencies.getRadius(); z <= directDependencies.getRadius(); z++) {
            if (x != 0 || z != 0) {
               KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext> dep = new KeyStatusPair(
                  new ChunkPos(x, z), fromVanillaStatus(directDependencies.get(Math.max(Math.abs(x), Math.abs(z))))
               );
               deps.add(dep);
            }
         }
      }

      return deps.toArray(KeyStatusPair[]::new);
   }

   public static <T> CompletableFuture<T> runTaskWithLockRadius(
      ChunkPos target, int radius, SchedulingManager schedulingManager, Supplier<CompletableFuture<T>> action
   ) {
      return runTaskWithLockArea(target.x() - radius, target.z() - radius, radius * 2 + 1, radius * 2 + 1, schedulingManager, action);
   }

   public static <T> CompletableFuture<T> runTaskWithLockArea(
      int baseChunkX, int baseChunkZ, int sizeX, int sizeZ, SchedulingManager schedulingManager, Supplier<CompletableFuture<T>> action
   ) {
      ObjectArrayList<LockToken> lockTargets = new ObjectArrayList(sizeX * sizeZ + 1);

      for (int dx = 0; dx < sizeX; dx++) {
         for (int dz = 0; dz < sizeZ; dz++) {
            lockTargets.add(new LockTokenImpl(schedulingManager.getId(), ChunkPos.pack(baseChunkX + dx, baseChunkZ + dz), Usage.WORLDGEN));
         }
      }

      ScheduledTask<T> task = new ScheduledTask(ChunkPos.pack(baseChunkX, baseChunkZ), action, (LockToken[])lockTargets.toArray(LockToken[]::new));
      schedulingManager.enqueue(task);
      return task.getFuture();
   }

   public VanillaWorldGenerationDelegate(int ordinal, ChunkStatus status) {
      super(ordinal, status);
      this.status = status;
      ChunkStep genStep = ChunkPyramid.GENERATION_PYRAMID.getStepTo(status);
      ChunkStep loadStep = ChunkPyramid.LOADING_PYRAMID.getStepTo(status);
      this.genDeps = getDependencyFromStep(genStep);
      this.loadDeps = getDependencyFromStep(loadStep);
      this.genDepsRadius = genStep.directDependencies().getRadius();
      this.loadDepsRadius = loadStep.directDependencies().getRadius();
      if (this.genDeps.length != this.loadDeps.length) {
         ObjectOpenHashSet<KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>> toRemove = new ObjectOpenHashSet(this.genDeps);
         toRemove.removeAll(List.of(this.loadDeps));
         this.toRemove = (KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[])toRemove.toArray(KeyStatusPair[]::new);
         ObjectOpenHashSet<KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>> toAdd = new ObjectOpenHashSet(this.loadDeps);
         toAdd.removeAll(List.of(this.genDeps));
         this.toAdd = (KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[])toAdd.toArray(KeyStatusPair[]::new);
      } else if (Arrays.equals(this.genDeps, this.loadDeps)) {
         this.toRemove = EMPTY_DEPENDENCIES;
         this.toAdd = EMPTY_DEPENDENCIES;
      } else {
         LOGGER.warn("VanillaWorldGenerationDelegate with status {} has the same dependencies length for generation and loading", status);
         this.toRemove = null;
         this.toAdd = null;
      }
   }

   public Completable upgradeToThis(ChunkLoadingContext context, Cancellable cancellable) {
      ChunkState state = (ChunkState)context.holder().getItem().get();
      if (state.reachedStatus().isOrAfter(this.status)) {
         return Completable.complete();
      }

      WorldGenContext chunkGenerationContext = ((IThreadedAnvilChunkStorage)context.tacs()).getGenerationContext();
      ChunkAccess chunk = state.chunk();
      if (chunk.getPersistedStatus().isOrAfter(this.status)) {
         StaticCache2D<GenerationChunkHolder> boundedRegionArray = StaticCache2D.create(
            chunk.getPos().x(),
            chunk.getPos().z(),
            this.loadDepsRadius,
            (x, z) -> (GenerationChunkHolder)context.theChunkSystem().getHolder(new ChunkPos(x, z)).getUserData().get()
         );
         WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, true));

         Completable var14;
         try {
            var14 = Completable.defer(
               () -> Completable.fromCompletionStage(
                  ChunkPyramid.LOADING_PYRAMID
                     .getStepTo(this.status)
                     .apply(((IThreadedAnvilChunkStorage)context.tacs()).getGenerationContext(), boundedRegionArray, chunk)
                     .whenComplete((chunk1, throwable) -> {
                        if (chunk1 != null) {
                           context.holder().getItem().set(new ChunkState(chunk1, (ProtoChunk)chunk1, this.status, chunk1 instanceof ImposterProtoChunk));
                        }
                     })
               )
            );
         } catch (Throwable var11) {
            if (ignored != null) {
               try {
                  ignored.close();
               } catch (Throwable var10) {
                  var11.addSuppressed(var10);
               }
            }

            throw var11;
         }

         if (ignored != null) {
            ignored.close();
         }

         return var14;
      } else {
         ChunkStep step = ChunkPyramid.GENERATION_PYRAMID.getStepTo(this.status);
         StaticCache2D<GenerationChunkHolder> boundedRegionArray = StaticCache2D.create(
            chunk.getPos().x(),
            chunk.getPos().z(),
            this.genDepsRadius,
            (x, z) -> (GenerationChunkHolder)context.theChunkSystem().getHolder(new ChunkPos(x, z)).getUserData().get()
         );
         int radius = Math.max(0, step.blockStateWriteRadius());
         return Completable.defer(() -> Completable.fromCompletionStage(runTaskWithLockRadius(chunk.getPos(), radius, context.schedulingManager(), () -> {
            WorkClosable ignored = ThreadInstrumentation.getCurrent().begin(new ChunkTaskWork(context, this, true));

            CompletableFuture t$;
            try {
               t$ = step.apply(chunkGenerationContext, boundedRegionArray, chunk).whenComplete((chunk1, throwable) -> {
                  if (chunk1 != null) {
                     context.holder().getItem().set(new ChunkState(chunk1, (ProtoChunk)chunk1, this.status, chunk1 instanceof ImposterProtoChunk));
                  }
               }).thenAccept(__ -> {});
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
         })));
      }
   }

   public Completable postUpgradeToThis(ChunkLoadingContext context) {
      return Completable.complete();
   }

   public Completable preDowngradeFromThis(ChunkLoadingContext context, Cancellable cancellable) {
      return Completable.complete();
   }

   public Completable downgradeFromThis(ChunkLoadingContext context, Cancellable cancellable) {
      return Completable.complete();
   }

   @Override
   public KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] getDependencies(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder) {
      ChunkAccess chunk = ((ChunkState)holder.getItem().get()).chunk();
      if (chunk == null) {
         return this.genDeps;
      } else {
         return chunk.getPersistedStatus().isOrAfter(this.status)
            ? relativeToAbsoluteDependencies(holder, this.loadDeps)
            : relativeToAbsoluteDependencies(holder, this.genDeps);
      }
   }

   public KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] getDependenciesToRemove(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder) {
      if (this.toRemove == null) {
         return super.getDependenciesToRemove(holder);
      }

      int curDepLen = this.getCurDepLen(holder);
      if (curDepLen == this.loadDeps.length) {
         return EMPTY_DEPENDENCIES;
      }

      if (curDepLen == this.genDeps.length) {
         ChunkAccess chunk = ((ChunkState)holder.getItem().get()).chunk();
         if (chunk == null) {
            return EMPTY_DEPENDENCIES;
         } else {
            return !chunk.getPersistedStatus().isOrAfter(this.status) ? EMPTY_DEPENDENCIES : relativeToAbsoluteDependencies(holder, this.toRemove);
         }
      } else {
         LOGGER.warn("Suspicious dependencies length for VanillaWorldGenerationDelegate with status {} on holder {}", this.status, holder.getKey());
         return super.getDependenciesToRemove(holder);
      }
   }

   public KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] getDependenciesToAdd(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder) {
      if (this.toAdd == null) {
         return super.getDependenciesToAdd(holder);
      }

      int curDepLen = this.getCurDepLen(holder);
      if (curDepLen == this.loadDeps.length) {
         return EMPTY_DEPENDENCIES;
      }

      if (curDepLen == this.genDeps.length) {
         ChunkAccess chunk = ((ChunkState)holder.getItem().get()).chunk();
         if (chunk == null) {
            return EMPTY_DEPENDENCIES;
         } else {
            return !chunk.getPersistedStatus().isOrAfter(this.status) ? EMPTY_DEPENDENCIES : relativeToAbsoluteDependencies(holder, this.toAdd);
         }
      } else {
         LOGGER.warn("Suspicious dependencies length for VanillaWorldGenerationDelegate with status {} on holder {}", this.status, holder.getKey());
         return super.getDependenciesToAdd(holder);
      }
   }

   private int getCurDepLen(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder) {
      KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] curDep = holder.getDependencies(this);
      return curDep.length;
   }

   @Override
   public String toString() {
      return this.status.toString();
   }
}
