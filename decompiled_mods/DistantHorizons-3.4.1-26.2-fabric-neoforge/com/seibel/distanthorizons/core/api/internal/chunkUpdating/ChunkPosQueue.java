package com.seibel.distanthorizons.core.api.internal.chunkUpdating;

import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.pos.DhChunkPosMutable;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPosMutable;
import java.util.Comparator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.PriorityBlockingQueue;
import org.jetbrains.annotations.Nullable;

public class ChunkPosQueue {
   private final PriorityBlockingQueue<DhChunkPos> closestQueue;
   private final PriorityBlockingQueue<DhChunkPos> furthestQueue;
   private final ConcurrentHashMap<DhChunkPos, ChunkUpdateData> updateDataByChunkPos;
   private final DhChunkPosMutable centerChunkPos = new DhChunkPosMutable(0, 0);
   private final DhChunkPosMutable compareChunkPos = new DhChunkPosMutable(0, 0);

   public ChunkPosQueue() {
      this.closestQueue = new PriorityBlockingQueue<>(500, Comparator.comparingDouble(this::squaredDistanceToCenter));
      this.furthestQueue = new PriorityBlockingQueue<>(500, Comparator.comparingDouble(this::squaredDistanceToCenter).reversed());
      this.updateDataByChunkPos = new ConcurrentHashMap<>();
   }

   public boolean contains(DhChunkPos pos) {
      return this.updateDataByChunkPos.containsKey(pos);
   }

   public void clear() {
      this.updateDataByChunkPos.clear();
      this.closestQueue.clear();
      this.furthestQueue.clear();
   }

   public void addItem(DhChunkPos pos, ChunkUpdateData updateData) {
      if (!this.updateDataByChunkPos.containsKey(pos)) {
         this.updateDataByChunkPos.put(pos, updateData);
         this.closestQueue.add(pos);
         this.furthestQueue.add(pos);
      }
   }

   public int getQueuedCount() {
      return this.updateDataByChunkPos.size();
   }

   public boolean isEmpty() {
      return this.updateDataByChunkPos.isEmpty();
   }

   public synchronized void setCenterChunkPos(DhBlockPosMutable newCenterBlockPos) {
      this.compareChunkPos.set(newCenterBlockPos);
      if (!this.compareChunkPos.equals(this.centerChunkPos)) {
         this.centerChunkPos.set(this.compareChunkPos);
         this.rebuildPriorityQueues();
      }
   }

   private void rebuildPriorityQueues() {
      this.closestQueue.clear();
      this.furthestQueue.clear();

      for (DhChunkPos pos : this.updateDataByChunkPos.keySet()) {
         this.closestQueue.add(pos);
         this.furthestQueue.add(pos);
      }
   }

   public ChunkUpdateData popClosest() {
      if (this.closestQueue.isEmpty()) {
         return null;
      }

      DhChunkPos closest = this.closestQueue.poll();
      if (closest == null) {
         return null;
      }

      this.furthestQueue.remove(closest);
      return this.updateDataByChunkPos.remove(closest);
   }

   @Nullable
   public ChunkUpdateData popFurthest() {
      if (this.furthestQueue.isEmpty()) {
         return null;
      }

      DhChunkPos furthest = this.furthestQueue.poll();
      if (furthest == null) {
         return null;
      }

      this.closestQueue.remove(furthest);
      return this.updateDataByChunkPos.remove(furthest);
   }

   @Nullable
   public ChunkUpdateData peekClosest() {
      DhChunkPos closest = this.closestQueue.peek();
      return closest == null ? null : this.updateDataByChunkPos.get(closest);
   }

   private double squaredDistanceToCenter(DhChunkPos pos) {
      return pos.squaredDistance(this.centerChunkPos);
   }
}
