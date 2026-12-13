package com.ishland.c2me.notickvd.common;

import com.ishland.c2me.base.mixin.access.IChunkLevelManager;
import com.ishland.c2me.notickvd.common.iterators.ChunkIterator;
import com.ishland.c2me.notickvd.common.iterators.SpiralIterator;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkLoadingContext;
import com.ishland.c2me.rewrites.chunksystem.common.ChunkState;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkHolderVanillaInterface;
import com.ishland.c2me.rewrites.chunksystem.common.NewChunkStatus;
import com.ishland.c2me.rewrites.chunksystem.common.ducks.IChunkSystemAccess;
import com.ishland.flowsched.scheduler.ItemHolder;
import com.ishland.flowsched.scheduler.ItemTicket.TicketType;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ReferenceLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.LongFunction;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;

public class PlayerNoTickLoader {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final TicketType TICKET_TYPE = new TicketType("c2me:notickvd");
   public static final net.minecraft.server.level.TicketType VANILLA_TICKET_TYPE = new net.minecraft.server.level.TicketType(0L, 2);
   private final ChunkMap tacs;
   private final NoTickSystem noTickSystem;
   private final Long2ReferenceLinkedOpenHashMap<ChunkIterator> iterators = new Long2ReferenceLinkedOpenHashMap();
   private final LongSet managedChunks = new LongLinkedOpenHashSet();
   private final LongFunction<ChunkIterator> createFunction = pos -> new SpiralIterator(ChunkPos.getX(pos), ChunkPos.getZ(pos), this.viewDistance);
   private final ReferenceArrayList<CompletableFuture<Void>> chunkLoadFutures = new ReferenceArrayList();
   private final AtomicBoolean closing = new AtomicBoolean(false);
   private int viewDistance = 12;
   private boolean dirtyManagedChunks = false;
   private boolean recreateIterators = false;
   private volatile long pendingLoadsCountSnapshot = 0L;

   public PlayerNoTickLoader(ChunkMap tacs, NoTickSystem noTickSystem) {
      this.tacs = tacs;
      this.noTickSystem = noTickSystem;
   }

   public void addSource(ChunkPos chunkPos) {
      this.iterators.computeIfAbsent(chunkPos.pack(), this.createFunction);
   }

   public void removeSource(ChunkPos chunkPos) {
      this.iterators.remove(chunkPos.pack());
      this.dirtyManagedChunks = true;
   }

   public void setViewDistance(int viewDistance) {
      this.viewDistance = viewDistance;
      this.recreateIterators = true;
   }

   public void tick() {
      if (this.closing.get()) {
         this.clearTickets();
      } else {
         if (this.recreateIterators) {
            this.dirtyManagedChunks = true;
            ObjectBidirectionalIterator<Entry<ChunkIterator>> iterator = this.iterators.long2ReferenceEntrySet().fastIterator();

            while (iterator.hasNext()) {
               Entry<ChunkIterator> entry = (Entry<ChunkIterator>)iterator.next();
               entry.setValue(this.createFunction.apply(entry.getLongKey()));
            }

            this.recreateIterators = false;
         }

         if (this.dirtyManagedChunks) {
            LongIterator chunkIterator = this.managedChunks.iterator();
            ObjectBidirectionalIterator<Entry<ChunkIterator>> iteratorIterator = this.iterators.long2ReferenceEntrySet().fastIterator();

            while (chunkIterator.hasNext()) {
               long pos = chunkIterator.nextLong();
               int packedX = ChunkPos.getX(pos);
               int packedZ = ChunkPos.getZ(pos);
               boolean isUsed = false;
               if (iteratorIterator.hasNext()) {
                  while (iteratorIterator.hasNext()) {
                     Entry<ChunkIterator> entry = (Entry<ChunkIterator>)iteratorIterator.next();
                     isUsed |= ((ChunkIterator)entry.getValue()).isInRange(packedX, packedZ);
                  }
               } else if (iteratorIterator.hasPrevious()) {
                  while (iteratorIterator.hasPrevious()) {
                     Entry<ChunkIterator> entry = (Entry<ChunkIterator>)iteratorIterator.previous();
                     isUsed |= ((ChunkIterator)entry.getValue()).isInRange(packedX, packedZ);
                  }
               }

               if (!isUsed) {
                  this.removeTicket0(packedX, packedZ);
                  chunkIterator.remove();
               }
            }

            this.dirtyManagedChunks = false;
         }

         this.tickFutures();
      }
   }

   private void clearTickets() {
      LongIterator iterator = this.managedChunks.iterator();

      while (iterator.hasNext()) {
         long pos = iterator.nextLong();
         this.removeTicket0(ChunkPos.getX(pos), ChunkPos.getZ(pos));
         iterator.remove();
      }
   }

   void tickFutures() {
      this.chunkLoadFutures.removeIf(CompletableFuture::isDone);
      if (!this.closing.get()) {
         while (this.chunkLoadFutures.size() < Config.maxConcurrentChunkLoads && this.addOneTicket()) {
         }

         long pendingLoadsCount = 0L;
         ObjectBidirectionalIterator<Entry<ChunkIterator>> iterator = this.iterators.long2ReferenceEntrySet().fastIterator();

         while (iterator.hasNext()) {
            Entry<ChunkIterator> entry = (Entry<ChunkIterator>)iterator.next();
            pendingLoadsCount += ((ChunkIterator)entry.getValue()).remaining();
         }

         this.pendingLoadsCountSnapshot = pendingLoadsCount;
      }
   }

   private boolean addOneTicket() {
      ObjectBidirectionalIterator<Entry<ChunkIterator>> iteratorIterator = this.iterators.long2ReferenceEntrySet().fastIterator();

      while (iteratorIterator.hasNext()) {
         Entry<ChunkIterator> entry = (Entry<ChunkIterator>)iteratorIterator.next();
         ChunkIterator iterator = (ChunkIterator)entry.getValue();

         while (iterator.hasNext()) {
            ChunkPos pos = iterator.next();
            if (this.managedChunks.add(pos.pack())) {
               this.chunkLoadFutures.add(this.loadChunk(pos.x(), pos.z()));
               this.iterators.getAndMoveToLast(entry.getLongKey());
               return true;
            }
         }
      }

      return false;
   }

   private CompletableFuture<Void> loadChunk(int x, int z) {
      CompletableFuture<Void> future = this.loadChunk0(x, z);
      future.whenCompleteAsync((unused, throwable) -> {
         try {
            this.chunkLoadFutures.remove(future);
            this.tickFutures();
         } catch (Throwable t) {
            LOGGER.error("Error while loading chunk [{}, {}]", new Object[]{x, z, t});
         }
      }, this.noTickSystem.executor);
      return future;
   }

   private CompletableFuture<Void> loadChunk0(int x, int z) {
      ChunkPos pos = new ChunkPos(x, z);
      ItemHolder<ChunkPos, ChunkState, ChunkLoadingContext, NewChunkHolderVanillaInterface> holder = ((IChunkSystemAccess)this.tacs)
         .c2me$getTheChunkSystem()
         .addTicket(pos, TICKET_TYPE, pos, NewChunkStatus.SERVER_ACCESSIBLE_CHUNK_SENDING, null);
      this.noTickSystem
         .mainBeforeTicketTicks
         .add(() -> ((IChunkLevelManager)this.tacs.getDistanceManager()).getTicketManager().addTicketWithRadius(VANILLA_TICKET_TYPE, pos, 0));
      return holder.getFutureForStatus(NewChunkStatus.SERVER_ACCESSIBLE);
   }

   private void removeTicket0(int x, int z) {
      ChunkPos pos = new ChunkPos(x, z);
      ((IChunkSystemAccess)this.tacs).c2me$getTheChunkSystem().removeTicket(pos, TICKET_TYPE, pos, NewChunkStatus.SERVER_ACCESSIBLE_CHUNK_SENDING);
      this.noTickSystem
         .mainBeforeTicketTicks
         .add(() -> ((IChunkLevelManager)this.tacs.getDistanceManager()).getTicketManager().removeTicketWithRadius(VANILLA_TICKET_TYPE, pos, 0));
   }

   public long getPendingLoadsCount() {
      return this.pendingLoadsCountSnapshot;
   }

   public void close() {
      this.closing.set(true);
   }
}
