package net.caffeinemc.mods.sodium.client.gpu.arena;

import com.mojang.blaze3d.buffers.GpuBuffer;
import java.util.ArrayList;
import java.util.List;

public class SharedBufferArena extends DefragmentingBufferArena implements SizedTreeMap.Sized {
   private static final int TRANSFER_ABORTED = -1;
   final SizedTreeMap<RegionAllocatorHandle> ownersByUsed = new SizedTreeMap<>();
   private boolean isEmptying = false;
   private SharedBufferArena compactionPair = null;
   private final int identifier;
   private static int nextIdentifier = 1;

   protected SharedBufferArena(ArenaAggregator allocator, GpuBuffer initialBuffer, long capacity, int stride) {
      super(allocator, initialBuffer, capacity, stride);
      this.identifier = nextIdentifier++;
   }

   @Override
   public long getSize() {
      return this.getBiggestFreeSegmentSize();
   }

   @Override
   public long getIdentifier() {
      return this.identifier;
   }

   @Override
   public void deleteSingleOwner(RegionAllocatorHandle owner) {
      this.removeOwner(owner);
   }

   public void deleteShared() {
      this.arenaBuffer.close();
      if (this.compactionPair != null) {
         this.compactionPair.compactionPair = null;
         this.compactionPair = null;
      }
   }

   public long getUsed() {
      return this.used;
   }

   public long getCapacity() {
      return this.capacity;
   }

   public long getFree() {
      return this.capacity - this.used;
   }

   @Override
   public boolean isEmpty() {
      return this.ownersByUsed.isEmpty();
   }

   @Override
   boolean isOwnerEmpty(RegionAllocatorHandle owner) {
      return owner.used <= 0L;
   }

   public boolean isEmptying() {
      return this.isEmptying;
   }

   public void setEmptying(boolean emptying) {
      this.isEmptying = emptying;
      if (!emptying && this.compactionPair != null) {
         this.compactionPair.compactionPair = null;
         this.compactionPair = null;
      }
   }

   public boolean isCompactionTarget() {
      return this.compactionPair != null && !this.isEmptying;
   }

   public boolean isNotCompacting() {
      return this.compactionPair == null;
   }

   public void makeCompactionSource(SharedBufferArena targetArena) {
      if (this.compactionPair == null && targetArena.compactionPair == null) {
         this.isEmptying = true;
         this.compactionPair = targetArena;
         targetArena.compactionPair = this;
      } else {
         throw new IllegalStateException("One of the arenas is already part of a compaction pair");
      }
   }

   protected void addOwner(RegionAllocatorHandle owner) {
      if (this.ownersByUsed.addSized(owner) != null) {
         throw new IllegalStateException("Owner already exists in arena");
      }
   }

   protected void removeOwner(RegionAllocatorHandle owner) {
      if (this.ownersByUsed.removeSized(owner) == null) {
         throw new IllegalStateException("Owner does not exist in arena");
      }
   }

   @Override
   void updateUsed(long deltaUsed, RegionAllocatorHandle owner) {
      this.removeOwner(owner);
      int segmentDelta = Long.signum(deltaUsed);
      this.used += deltaUsed;
      owner.used += deltaUsed;
      this.usedSegments += segmentDelta;
      owner.usedSegments += segmentDelta;
      this.addOwner(owner);
   }

   @Override
   public void registerOwner(RegionAllocatorHandle regionAllocatorHandle) {
      super.registerOwner(regionAllocatorHandle);
      this.addOwner(regionAllocatorHandle);
   }

   public float getGlobalFreeFractionAfterEmptying(long totalCapacity, long totalUnfragmentedFree) {
      long otherUnfragmentedFree = totalUnfragmentedFree - this.getBiggestFreeSegmentSize();
      long remainingFreeAfterDealloc = otherUnfragmentedFree - this.used;
      long remainingCapacityAfterDealloc = totalCapacity - this.capacity;
      return (float)remainingFreeAfterDealloc / (float)remainingCapacityAfterDealloc;
   }

   public boolean continueEmptying(ArenaAggregator.DefragBudget budget) {
      if (!this.isEmptying) {
         throw new IllegalStateException("Arena is not emptying");
      }

      int copyCount = 0;

      while (copyCount == 0 && !this.isEmpty()) {
         RegionAllocatorHandle ownerToEvict = this.ownersByUsed.removeNext();
         if (ownerToEvict == null) {
            throw new IllegalStateException("No owner to evict found even though arena is not empty");
         }

         copyCount = this.estimateAndTransferOwner(ownerToEvict, false);
         if (copyCount == -1) {
            this.addOwner(ownerToEvict);
            this.isEmptying = false;
            break;
         }

         ownerToEvict.notifyBufferChanged();
         budget.consumeElementCopy(ownerToEvict.used, copyCount);
      }

      return this.isEmpty();
   }

   private int estimateAndTransferOwner(RegionAllocatorHandle ownerToEvict, boolean allowNewAllocation) {
      return this.estimateAndTransferUploadingOwner(ownerToEvict.usedSegments, ownerToEvict, ownerToEvict.used, allowNewAllocation);
   }

   private int estimateAndTransferUploadingOwner(int finalSegmentCount, RegionAllocatorHandle biggestUsageOwner, long finalUsage, boolean allowNewAllocation) {
      long newCapacity = BufferArena.estimateNewCapacity(finalSegmentCount, biggestUsageOwner.getFillFractionInv(), finalUsage);
      return this.evictOwner(biggestUsageOwner, newCapacity, allowNewAllocation);
   }

   @Override
   protected void handleResizeUploads(RegionAllocatorHandle uploadingOwner, List<PendingUpload> queue, long totalOwnerUsageAfterUploads) {
      boolean relocatedUploadingOwner = false;

      do {
         long biggestUsage = Long.MAX_VALUE;
         int biggestUsageSegmentCount = 0;
         RegionAllocatorHandle biggestUsageOwner = null;
         if (!relocatedUploadingOwner) {
            biggestUsage = totalOwnerUsageAfterUploads;
            biggestUsageSegmentCount = uploadingOwner.usedSegments + queue.size();
            biggestUsageOwner = uploadingOwner;
         }

         for (RegionAllocatorHandle otherOwner : this.ownersByUsed.reversed().values()) {
            if (otherOwner != uploadingOwner && otherOwner.used > biggestUsage) {
               biggestUsage = otherOwner.used;
               biggestUsageSegmentCount = otherOwner.usedSegments;
               biggestUsageOwner = otherOwner;
               break;
            }
         }

         if (biggestUsageOwner == uploadingOwner) {
            relocatedUploadingOwner = true;
         }

         if (biggestUsageOwner == null) {
            throw new IllegalStateException("No owner found to evict");
         }

         this.removeOwner(biggestUsageOwner);
         this.estimateAndTransferUploadingOwner(biggestUsageSegmentCount, biggestUsageOwner, biggestUsage, true);
         uploadingOwner.getBackingArena().tryUploads(uploadingOwner, queue);
      } while (!queue.isEmpty());
   }

   private int evictOwner(RegionAllocatorHandle owner, long newCapacity, boolean allowNewAllocation) {
      BufferArena targetArena = this.parent.getArenaFittingFor(newCapacity, this.stride, allowNewAllocation);
      return targetArena == null && !allowNewAllocation ? -1 : this.transferOwnerTo(owner, targetArena);
   }

   private int transferOwnerTo(RegionAllocatorHandle owner, BufferArena targetArena) {
      if (targetArena == this) {
         throw new IllegalStateException("Target arena is the same as the source arena");
      }

      owner.setBackingArena(targetArena);
      this.checkAssertions();
      List<BufferSegment> extractedSegments = this.extractAllSegmentsOwnedBy(owner, targetArena);
      this.checkAssertions();
      int copyCount = targetArena.receiveSegmentsFrom(extractedSegments, this.arenaBuffer, owner);
      owner.notifyBufferChanged();
      return copyCount;
   }

   @Override
   protected int receiveSegmentsFrom(List<BufferSegment> segments, GpuBuffer srcBufferObj, RegionAllocatorHandle owner) {
      this.used = this.used + owner.used;
      this.usedSegments = this.usedSegments + segments.size();
      if (this.used > this.capacity) {
         throw new UnsupportedOperationException("New capacity must be larger than used size");
      }

      this.addOwner(owner);
      if (segments.isEmpty()) {
         return 0;
      }

      BufferSegment targetSegment = this.takeFree(owner.used);
      if (targetSegment == null) {
         throw new IllegalStateException("No free segment large enough to receive transferred segments even though there should be one");
      }

      long endOfFreePrefix = targetSegment.getEnd() - owner.used;
      List<PendingBufferCopyCommand> pendingCopies = this.buildTransferList(segments, endOfFreePrefix);
      this.executeCopyCommands(pendingCopies, srcBufferObj, this.arenaBuffer);
      this.finalizeInsertedSegments(targetSegment, endOfFreePrefix, segments);
      return pendingCopies.size();
   }

   private void finalizeInsertedSegments(BufferSegment targetSegment, long endOfFreePrefix, List<BufferSegment> segments) {
      if (!segments.isEmpty()) {
         BufferSegment targetPrev = targetSegment.getPrev();
         BufferSegment targetNext = targetSegment.getNext();
         BufferSegment firstInserted = segments.getFirst();
         BufferSegment lastInserted = segments.getLast();
         lastInserted.setNext(targetNext);
         if (targetNext != null) {
            targetNext.setPrev(lastInserted);
         }

         if (endOfFreePrefix > targetSegment.getOffset()) {
            targetSegment.setLength(endOfFreePrefix - targetSegment.getOffset());
            firstInserted.setPrev(targetSegment);
            targetSegment.setNext(firstInserted);
            this.addFreeSegment(targetSegment);
         } else {
            firstInserted.setPrev(targetPrev);
            if (targetPrev != null) {
               targetPrev.setNext(firstInserted);
            } else {
               this.head = firstInserted;
            }
         }

         this.checkAssertions();
      }
   }

   private List<BufferSegment> extractAllSegmentsOwnedBy(RegionAllocatorHandle owner, AllocatorBase newAllocator) {
      ArrayList<BufferSegment> extractedSegments = new ArrayList<>();
      BufferSegment previousExtracted = null;
      BufferSegment current = this.head;
      this.checkAssertions();

      while (current != null) {
         BufferSegment next = current.getNext();
         if (current.getOwner() == owner) {
            this.extractSegment(current, next);
            extractedSegments.add(current);
            current.setAllocator(newAllocator);
            this.used = this.used - current.getLength();
            this.usedSegments--;
            this.checkAssertions();
            if (previousExtracted != null) {
               previousExtracted.setNext(current);
               current.setPrev(previousExtracted);
            } else {
               current.setPrev(null);
            }

            previousExtracted = current;
         }

         current = next;
      }

      this.checkAssertions();
      return extractedSegments;
   }

   private void extractSegment(BufferSegment current, BufferSegment next) {
      BufferSegment prev = current.getPrev();
      if (current == this.head) {
         if (next == null) {
            this.head = BufferSegment.createFreeSegment(this, 0L, current.getLength());
            this.addFreeSegment(this.head);
         } else if (next.isFree()) {
            this.removeFreeSegment(next);
            this.head = next;
            next.setOffset(0L);
            next.setLength(next.getLength() + current.getLength());
            next.setPrev(null);
            this.addFreeSegment(next);
         } else {
            this.head = BufferSegment.createFreeSegment(this, 0L, current.getLength());
            this.head.setNext(next);
            next.setPrev(this.head);
            this.addFreeSegment(this.head);
         }
      } else if (next == null) {
         if (prev.isFree()) {
            this.removeFreeSegment(prev);
            prev.setLength(prev.getLength() + current.getLength());
            prev.setNext(null);
            this.addFreeSegment(prev);
         } else {
            BufferSegment newFreeTail = BufferSegment.createFreeSegment(this, current.getOffset(), current.getLength());
            prev.setNext(newFreeTail);
            newFreeTail.setPrev(prev);
            this.addFreeSegment(newFreeTail);
         }
      } else if (prev.isFree() && next.isFree()) {
         this.removeFreeSegment(prev);
         this.removeFreeSegment(next);
         prev.setLength(prev.getLength() + current.getLength() + next.getLength());
         prev.setNext(next.getNext());
         if (next.getNext() != null) {
            next.getNext().setPrev(prev);
         }

         this.addFreeSegment(prev);
      } else if (prev.isFree()) {
         this.removeFreeSegment(prev);
         prev.setLength(prev.getLength() + current.getLength());
         prev.setNext(next);
         next.setPrev(prev);
         this.addFreeSegment(prev);
      } else if (next.isFree()) {
         this.removeFreeSegment(next);
         next.setOffset(current.getOffset());
         next.setLength(next.getLength() + current.getLength());
         next.setPrev(prev);
         prev.setNext(next);
         this.addFreeSegment(next);
      } else {
         BufferSegment newFreeSegment = BufferSegment.createFreeSegment(this, current.getOffset(), current.getLength());
         prev.setNext(newFreeSegment);
         newFreeSegment.setPrev(prev);
         newFreeSegment.setNext(next);
         next.setPrev(newFreeSegment);
         this.addFreeSegment(newFreeSegment);
      }
   }
}
