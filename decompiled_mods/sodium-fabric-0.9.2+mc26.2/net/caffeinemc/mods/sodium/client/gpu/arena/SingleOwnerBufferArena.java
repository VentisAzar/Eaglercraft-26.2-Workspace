package net.caffeinemc.mods.sodium.client.gpu.arena;

import com.mojang.blaze3d.buffers.GpuBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class SingleOwnerBufferArena extends BufferArena {
   protected SingleOwnerBufferArena(ArenaAggregator parent, GpuBuffer initialBuffer, long capacity, int stride) {
      super(parent, initialBuffer, capacity, stride);
   }

   @Override
   public void deleteSingleOwner(RegionAllocatorHandle owner) {
      this.arenaBuffer.close();
   }

   @Override
   boolean isOwnerEmpty(RegionAllocatorHandle owner) {
      return this.isEmpty();
   }

   @Override
   protected void handleResizeUploads(RegionAllocatorHandle owner, List<PendingUpload> queue, long totalUploadBytes) {
      this.resize(this.estimateNewCapacityAfterUpload(owner.getFillFractionInv(), queue));
      this.tryUploads(owner, queue);
      if (!queue.isEmpty()) {
         throw new RuntimeException("Failed to upload all buffers");
      }
   }

   @Override
   protected int receiveSegmentsFrom(List<BufferSegment> segments, GpuBuffer srcBufferObj, RegionAllocatorHandle owner) {
      this.used = owner.used;
      this.usedSegments = segments.size();
      if (this.used > this.capacity) {
         throw new UnsupportedOperationException("New capacity must be larger than used size");
      }

      long endOfFreeHead = this.capacity - this.used;
      List<PendingBufferCopyCommand> pendingCopies = this.buildTransferList(segments, endOfFreeHead);
      long bufferSize = this.capacity * this.stride;
      if (bufferSize >= 4294967296L) {
         throw new IllegalArgumentException("Maximum arena buffer size is 4 GiB");
      }

      this.executeCopyCommands(pendingCopies, srcBufferObj, this.arenaBuffer);
      this.finalizeCompactedSegments(endOfFreeHead, segments);
      return pendingCopies.size();
   }

   private void resize(long newCapacity) {
      if (this.used > newCapacity) {
         throw new UnsupportedOperationException("New capacity must be larger than used size");
      }

      this.checkAssertions();
      long endOfFreeHead = newCapacity - this.used;
      List<BufferSegment> usedSegments = this.getUsedSegments();
      List<PendingBufferCopyCommand> pendingCopies = this.buildTransferList(usedSegments, endOfFreeHead);
      this.transferSegments(pendingCopies, newCapacity);
      this.finalizeCompactedSegments(endOfFreeHead, usedSegments);
   }

   private ArrayList<BufferSegment> getUsedSegments() {
      ArrayList<BufferSegment> used = new ArrayList<>();
      BufferSegment seg = this.head;

      while (seg != null) {
         BufferSegment next = seg.getNext();
         if (!seg.isFree()) {
            used.add(seg);
         }

         seg = next;
      }

      return used;
   }

   private void transferSegments(Collection<PendingBufferCopyCommand> list, long capacity) {
      long bufferSize = capacity * this.stride;
      if (bufferSize >= 4294967296L) {
         throw new IllegalArgumentException("Maximum arena buffer size is 4 GiB");
      }

      GpuBuffer srcBufferObj = this.arenaBuffer;
      GpuBuffer dstBufferObj = this.parent.getBufferOfSizeAtLeast(bufferSize);
      this.executeCopyCommands(list, srcBufferObj, dstBufferObj);
      this.parent.releaseBufferForReuse(srcBufferObj);
      this.arenaBuffer = dstBufferObj;
      this.capacity = this.arenaBuffer.size() / this.stride;
   }

   private void finalizeCompactedSegments(long tail, List<BufferSegment> usedSegments) {
      this.head = BufferSegment.createFreeSegment(this, 0L, tail);
      if (usedSegments.isEmpty()) {
         throw new IllegalStateException("No used segments after compaction");
      }

      this.head.setNext(usedSegments.getFirst());
      this.head.getNext().setPrev(this.head);
      this.checkAssertions();
   }
}
