package com.ishland.c2me.rewrites.chunksystem.common;

import com.ishland.c2me.rewrites.chunksystem.common.compat.internal_api.NewStatusHook;
import com.ishland.c2me.rewrites.chunksystem.common.statuses.Deferred;
import com.ishland.c2me.rewrites.chunksystem.common.statuses.ReadFromDisk;
import com.ishland.c2me.rewrites.chunksystem.common.statuses.ReadFromDiskAsync;
import com.ishland.c2me.rewrites.chunksystem.common.statuses.ServerAccessible;
import com.ishland.c2me.rewrites.chunksystem.common.statuses.ServerAccessibleChunkSending;
import com.ishland.c2me.rewrites.chunksystem.common.statuses.ServerBlockTicking;
import com.ishland.c2me.rewrites.chunksystem.common.statuses.ServerEntityTicking;
import com.ishland.c2me.rewrites.chunksystem.common.statuses.VanillaWorldGenerationDelegate;
import com.ishland.flowsched.scheduler.Cancellable;
import com.ishland.flowsched.scheduler.ItemHolder;
import com.ishland.flowsched.scheduler.ItemStatus;
import com.ishland.flowsched.scheduler.KeyStatusPair;
import io.reactivex.rxjava3.core.Completable;
import java.util.ArrayList;
import java.util.stream.IntStream;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public abstract class NewChunkStatus implements ItemStatus<ChunkPos, ChunkState, ChunkLoadingContext> {
   public static final NewChunkStatus[] ALL_STATUSES;
   public static final NewChunkStatus NEW;
   public static final NewChunkStatus DEFERRED;
   public static final NewChunkStatus DISK;
   private static final NewChunkStatus[] VANILLA_WORLDGEN_PIPELINE = new NewChunkStatus[ChunkStatus.FULL.getIndex() + 1];
   public static final NewChunkStatus SERVER_ACCESSIBLE;
   public static final NewChunkStatus SERVER_ACCESSIBLE_CHUNK_SENDING;
   public static final NewChunkStatus BLOCK_TICKING;
   public static final NewChunkStatus ENTITY_TICKING;
   public static final NewChunkStatus[] vanillaLevelToStatus;
   private final int ordinal;
   private final ChunkStatus effectiveVanillaStatus;

   private static NewChunkStatus fromVanillaStatus0(int level) {
      return switch (ChunkLevel.fullStatus(level)) {
         case INACCESSIBLE -> {
            ChunkStatus vanillaStatus = ChunkLevel.generationStatus(level);
            yield vanillaStatus != null && vanillaStatus != ChunkStatus.EMPTY
               ? VANILLA_WORLDGEN_PIPELINE[vanillaStatus.getIndex()]
               : (level > ChunkLevel.MAX_LEVEL ? NEW : DISK);
         }
         case FULL -> SERVER_ACCESSIBLE;
         case BLOCK_TICKING -> BLOCK_TICKING;
         case ENTITY_TICKING -> ENTITY_TICKING;
         default -> throw new MatchException(null, null);
      };
   }

   public static NewChunkStatus fromVanillaLevel(int level) {
      return vanillaLevelToStatus == null ? fromVanillaStatus0(level) : vanillaLevelToStatus[Mth.clamp(level, 0, vanillaLevelToStatus.length - 1)];
   }

   public static NewChunkStatus fromVanillaStatus(ChunkStatus status) {
      return status == null ? NEW : VANILLA_WORLDGEN_PIPELINE[status.getIndex()];
   }

   protected NewChunkStatus(int ordinal, ChunkStatus effectiveVanillaStatus) {
      this.ordinal = ordinal;
      this.effectiveVanillaStatus = effectiveVanillaStatus;
   }

   public ItemStatus<ChunkPos, ChunkState, ChunkLoadingContext>[] getAllStatuses() {
      return ALL_STATUSES;
   }

   public int ordinal() {
      return this.ordinal;
   }

   public ChunkStatus getEffectiveVanillaStatus() {
      return this.effectiveVanillaStatus;
   }

   public FullChunkStatus toChunkLevelType() {
      if (this.ordinal() < SERVER_ACCESSIBLE.ordinal()) {
         return FullChunkStatus.INACCESSIBLE;
      } else if (this.ordinal() <= SERVER_ACCESSIBLE.ordinal()) {
         return FullChunkStatus.FULL;
      } else if (this.ordinal() <= BLOCK_TICKING.ordinal()) {
         return FullChunkStatus.BLOCK_TICKING;
      } else if (this.ordinal() <= ENTITY_TICKING.ordinal()) {
         return FullChunkStatus.ENTITY_TICKING;
      } else {
         throw new IncompatibleClassChangeError();
      }
   }

   public int toVanillaLevel() {
      FullChunkStatus chunkLevelType = this.toChunkLevelType();
      return chunkLevelType == FullChunkStatus.INACCESSIBLE ? ChunkLevel.byStatus(this.getEffectiveVanillaStatus()) : ChunkLevel.byStatus(chunkLevelType);
   }

   public KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] getDependencies(ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder) {
      return EMPTY_DEPENDENCIES;
   }

   protected static KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] relativeToAbsoluteDependencies(
      ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, ?> holder, KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] relativeDependencies
   ) {
      if (relativeDependencies.length == 0) {
         return EMPTY_DEPENDENCIES;
      }

      KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext>[] dependencies = new KeyStatusPair[relativeDependencies.length];

      for (int i = 0; i < relativeDependencies.length; i++) {
         KeyStatusPair<ChunkPos, ChunkState, ChunkLoadingContext> pair = relativeDependencies[i];
         dependencies[i] = new KeyStatusPair(
            new ChunkPos(((ChunkPos)pair.key()).x() + ((ChunkPos)holder.getKey()).x(), ((ChunkPos)pair.key()).z() + ((ChunkPos)holder.getKey()).z()),
            pair.status()
         );
      }

      return dependencies;
   }

   static {
      ArrayList<NewChunkStatus> statuses = new ArrayList<>();
      NEW = new NewChunkStatus(statuses.size(), ChunkStatus.EMPTY) {
         public Completable upgradeToThis(ChunkLoadingContext context, Cancellable cancellable) {
            throw new UnsupportedOperationException();
         }

         public Completable postUpgradeToThis(ChunkLoadingContext context) {
            return Completable.complete();
         }

         public Completable preDowngradeFromThis(ChunkLoadingContext context, Cancellable cancellable) {
            return Completable.complete();
         }

         public Completable downgradeFromThis(ChunkLoadingContext context, Cancellable cancellable) {
            throw new UnsupportedOperationException();
         }

         @Override
         public int toVanillaLevel() {
            return ChunkLevel.MAX_LEVEL + 1;
         }

         @Override
         public String toString() {
            return "unloaded";
         }
      };
      statuses.add(NEW);
      DEFERRED = new Deferred(statuses.size());
      statuses.add(DEFERRED);
      DISK = Config.asyncSerialization ? new ReadFromDiskAsync(statuses.size()) : new ReadFromDisk(statuses.size());
      statuses.add(DISK);

      for (ChunkStatus status : ChunkStatus.getStatusList()) {
         if (status == ChunkStatus.EMPTY) {
            VANILLA_WORLDGEN_PIPELINE[status.getIndex()] = DISK;
         } else if (status != ChunkStatus.FULL) {
            NewStatusHook.beforeVanillaStatusRegister(statuses, status);
            NewChunkStatus newChunkStatus = new VanillaWorldGenerationDelegate(statuses.size(), status);
            statuses.add(newChunkStatus);
            VANILLA_WORLDGEN_PIPELINE[status.getIndex()] = newChunkStatus;
         }
      }

      SERVER_ACCESSIBLE = new ServerAccessible(statuses.size());
      statuses.add(SERVER_ACCESSIBLE);
      VANILLA_WORLDGEN_PIPELINE[ChunkStatus.FULL.getIndex()] = SERVER_ACCESSIBLE;
      SERVER_ACCESSIBLE_CHUNK_SENDING = new ServerAccessibleChunkSending(statuses.size());
      statuses.add(SERVER_ACCESSIBLE_CHUNK_SENDING);
      BLOCK_TICKING = new ServerBlockTicking(statuses.size());
      statuses.add(BLOCK_TICKING);
      ENTITY_TICKING = new ServerEntityTicking(statuses.size());
      statuses.add(ENTITY_TICKING);
      vanillaLevelToStatus = IntStream.range(0, ChunkLevel.MAX_LEVEL + 2).mapToObj(NewChunkStatus::fromVanillaStatus0).toArray(NewChunkStatus[]::new);
      ALL_STATUSES = statuses.toArray(NewChunkStatus[]::new);
   }
}
