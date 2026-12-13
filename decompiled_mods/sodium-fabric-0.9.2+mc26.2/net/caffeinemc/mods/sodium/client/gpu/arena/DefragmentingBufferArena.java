package net.caffeinemc.mods.sodium.client.gpu.arena;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

public abstract class DefragmentingBufferArena extends BufferArena {
   private static final float DEFRAG_STOP_AFTER_FREE_SEEN_FRACTION = 0.95F;
   private static final float DEFRAG_MIN_FREE_FRACTION = 0.03F;
   private static final int MAX_DEFRAG_STEPS = 5;
   private static final int FRAGMENTATION_DEGREE_SAMPLES = 3;
   private static final int BEST_TARGET_SEARCH_COUNT = 5;
   private final SizedTreeMap<BufferSegment> freeSegmentsByLength = new SizedTreeMap<>();
   private boolean defragmentRight = true;

   protected DefragmentingBufferArena(ArenaAggregator parent, GpuBuffer initialBuffer, long capacity, int stride) {
      super(parent, initialBuffer, capacity, stride);
      this.addFreeSegment(this.head);
   }

   protected void addFreeSegment(BufferSegment segment) {
      if (this.freeSegmentsByLength.addSized(segment) != null) {
         CHECK_ASSERTIONS = true;
         this.checkAssertions();
         throw new IllegalStateException("Tried to add a free segment that was already registered as free");
      }

      this.checkSegmentAssertions(segment);
   }

   protected void removeFreeSegment(BufferSegment segment) {
      if (this.freeSegmentsByLength.removeSized(segment) == null) {
         CHECK_ASSERTIONS = true;
         this.checkAssertions();
         throw new IllegalStateException("Tried to remove a free segment that wasn't registered as free");
      }
   }

   public long getBiggestFreeSegmentSize() {
      return this.freeSegmentsByLength.getLargestSize();
   }

   private float calculateFragmentationDegree(Collection<BufferSegment> givenSegments) {
      long biggestFreeTotalSize = 0L;
      int count = 0;
      if (givenSegments == null) {
         givenSegments = this.freeSegmentsByLength.descendingMap().values();
      }

      for (BufferSegment segment : givenSegments) {
         biggestFreeTotalSize += segment.getLength();
         if (++count >= 3) {
            break;
         }
      }

      long totalFreeSize = this.capacity - this.used;
      return totalFreeSize == 0L ? 0.0F : (float)(totalFreeSize - biggestFreeTotalSize) / (float)this.capacity;
   }

   protected void defragmentIncremental(ArenaAggregator.DefragBudget budget) {
      if (this.freeSegmentsByLength.size() > 1) {
         long free = this.capacity - this.used;
         if (!((float)free / (float)this.capacity < 0.03F)) {
            Collection<BufferSegment> descendingFreeSegments = this.freeSegmentsByLength.descendingMap().values();
            long requiredSeenFreeSize = (long)((float)free * 0.95F);
            float fragmentationDegree = this.calculateFragmentationDegree(descendingFreeSegments);
            int defragmentationSteps = calculateDefragmentationSteps(fragmentationDegree);

            for (int i = 0; i < defragmentationSteps; i++) {
               this.defragmentationStep(descendingFreeSegments, requiredSeenFreeSize, budget);
               if (budget.isElementBudgetEmpty()) {
                  break;
               }
            }
         }
      }
   }

   private static int calculateDefragmentationSteps(float fragmentationDegree) {
      return Mth.lerpInt(fragmentationDegree, 1, 6);
   }

   private void defragmentationStep(Collection<BufferSegment> descendingFreeSegments, long requiredSeenFreeSize, ArenaAggregator.DefragBudget budget) {
      long seenFreeSize = 0L;

      for (BufferSegment segmentToMove : descendingFreeSegments) {
         seenFreeSize += segmentToMove.getLength();
         if (seenFreeSize >= requiredSeenFreeSize) {
            return;
         }

         if (this.defragmentDirectional(budget, segmentToMove, descendingFreeSegments)) {
            return;
         }
      }

      this.defragmentRight = !this.defragmentRight;
   }

   private boolean defragmentDirectional(ArenaAggregator.DefragBudget budget, BufferSegment biggestFree, Collection<BufferSegment> biggestSegments) {
      BufferSegment next = biggestFree.getNext();
      BufferSegment prev = biggestFree.getPrev();
      if (next == null && prev == this.head) {
         throw new IllegalStateException("There cannot be multiple free segments if there's no next and the previous is the head");
      }

      boolean defragmentRightLocal = this.defragmentRight;
      long ownOffset = biggestFree.getOffset();
      long lowestDistance = Long.MAX_VALUE;
      int count = 0;

      for (BufferSegment candidate : biggestSegments) {
         if (candidate != biggestFree) {
            if (count++ >= 5) {
               break;
            }

            long candidateOffset = candidate.getOffset();
            boolean candidateIsRight = candidateOffset > ownOffset;
            long distance = candidateIsRight ? candidateOffset - biggestFree.getEnd() : ownOffset - candidate.getEnd();
            if (distance < lowestDistance) {
               lowestDistance = distance;
               defragmentRightLocal = candidateIsRight;
            }
         }
      }

      if (defragmentRightLocal) {
         if (next != null && this.defragmentRightwards(biggestFree, budget)) {
            this.checkAssertions();
            return true;
         }
      } else if (prev != this.head && biggestFree != this.head && this.defragmentLeftwards(biggestFree, budget)) {
         this.checkAssertions();
         return true;
      }

      return false;
   }

   private boolean defragmentRightwards(BufferSegment biggestFree, ArenaAggregator.DefragBudget budget) {
      long freeLength = biggestFree.getLength();
      long freeEnd = biggestFree.getEnd();
      long freeOffset = biggestFree.getOffset();
      long totalMoveLength = 0L;
      BufferSegment toMove = biggestFree.getNext();
      BufferSegment destinationPrev = biggestFree.getPrev();

      while (toMove != null && !toMove.isFree()) {
         long newTotalMoveLength = totalMoveLength + toMove.getLength();
         if (newTotalMoveLength > freeLength || totalMoveLength != 0L && budget.elementCopyExceedsBudget(newTotalMoveLength)) {
            break;
         }

         toMove.setOffset(freeOffset + totalMoveLength);
         totalMoveLength = newTotalMoveLength;
         toMove.notifyOwnerSegmentChanged();
         if (destinationPrev == null) {
            this.head = toMove;
         } else {
            destinationPrev.setNext(toMove);
         }

         toMove.setPrev(destinationPrev);
         destinationPrev = toMove;
         toMove = toMove.getNext();
      }

      if (totalMoveLength <= 0L) {
         return false;
      }

      long bytes = totalMoveLength * this.stride;
      RenderSystem.getDevice()
         .createCommandEncoder()
         .copyToBuffer(this.arenaBuffer.slice(freeEnd * this.stride, bytes), this.arenaBuffer.slice(freeOffset * this.stride, bytes));
      budget.consumeElementCopy(totalMoveLength, bytes);
      destinationPrev.setNext(biggestFree);
      biggestFree.setPrev(destinationPrev);
      this.removeFreeSegment(biggestFree);
      biggestFree.setOffset(freeOffset + totalMoveLength);
      if (toMove != null && toMove.isFree()) {
         this.removeFreeSegment(toMove);
         biggestFree.setLength(biggestFree.getLength() + toMove.getLength());
         biggestFree.setNext(toMove.getNext());
         if (toMove.getNext() != null) {
            toMove.getNext().setPrev(biggestFree);
         }
      } else {
         biggestFree.setNext(toMove);
         if (toMove != null) {
            toMove.setPrev(biggestFree);
         }
      }

      this.addFreeSegment(biggestFree);
      return true;
   }

   private boolean defragmentLeftwards(BufferSegment biggestFree, ArenaAggregator.DefragBudget budget) {
      long freeLength = biggestFree.getLength();
      long freeEnd = biggestFree.getEnd();
      long freeOffset = biggestFree.getOffset();
      long totalMoveLength = 0L;
      BufferSegment toMove = biggestFree.getPrev();
      BufferSegment destinationNext = biggestFree.getNext();

      while (toMove != this.head && !toMove.isFree()) {
         long newTotalMoveLength = totalMoveLength + toMove.getLength();
         if (newTotalMoveLength > freeLength || totalMoveLength != 0L && budget.elementCopyExceedsBudget(newTotalMoveLength)) {
            break;
         }

         totalMoveLength = newTotalMoveLength;
         toMove.setOffset(freeEnd - totalMoveLength);
         toMove.notifyOwnerSegmentChanged();
         if (destinationNext != null) {
            destinationNext.setPrev(toMove);
         }

         toMove.setNext(destinationNext);
         destinationNext = toMove;
         toMove = toMove.getPrev();
      }

      if (totalMoveLength > 0L) {
         long bytes = totalMoveLength * this.stride;
         RenderSystem.getDevice()
            .createCommandEncoder()
            .copyToBuffer(
               this.arenaBuffer.slice((freeOffset - totalMoveLength) * this.stride, bytes),
               this.arenaBuffer.slice((freeEnd - totalMoveLength) * this.stride, bytes)
            );
         budget.consumeElementCopy(totalMoveLength, bytes);
         destinationNext.setPrev(biggestFree);
         biggestFree.setNext(destinationNext);
         this.removeFreeSegment(biggestFree);
         if (freeOffset < totalMoveLength) {
            CHECK_ASSERTIONS = true;
            this.checkAssertions();
            throw new IllegalStateException("Invalid segments resulted in negative offset during defragmentation");
         }

         biggestFree.setOffset(freeOffset - totalMoveLength);
         if (toMove != null && toMove.isFree()) {
            this.removeFreeSegment(toMove);
            biggestFree.setOffset(toMove.getOffset());
            biggestFree.setLength(freeLength + toMove.getLength());
            biggestFree.setPrev(toMove.getPrev());
            if (toMove.getPrev() != null) {
               toMove.getPrev().setNext(biggestFree);
            } else {
               this.head = biggestFree;
            }
         } else {
            biggestFree.setPrev(toMove);
            if (toMove != null) {
               toMove.setNext(biggestFree);
            } else {
               this.head = biggestFree;
            }
         }

         this.addFreeSegment(biggestFree);
         return true;
      } else {
         return false;
      }
   }

   @Override
   BufferSegment takeFree(long size) {
      return this.freeSegmentsByLength.removeFirstOfSizeAtLeast(size);
   }

   @Override
   BufferSegment alloc(long size, RegionAllocatorHandle owner, int ownerIndex) {
      this.checkAssertions();
      BufferSegment free = this.takeFree(size);
      if (free == null) {
         return null;
      }

      BufferSegment result;
      if (free.getLength() == size) {
         free.setOwner(owner, ownerIndex);
         result = free;
      } else {
         if (free.getLength() < size) {
            CHECK_ASSERTIONS = true;
            this.checkAssertions();
            throw new IllegalStateException("Free segment is smaller than requested size");
         }

         result = new BufferSegment(this, owner, ownerIndex, free.getEnd() - size, size);
         result.setNext(free.getNext());
         result.setPrev(free);
         if (result.getNext() != null) {
            result.getNext().setPrev(result);
         }

         free.setLength(free.getLength() - size);
         free.setNext(result);
         this.addFreeSegment(free);
      }

      this.updateUsed(result.getLength(), owner);
      this.checkAssertions();
      return result;
   }

   @Override
   public void free(BufferSegment entry) {
      if (entry.isFree()) {
         throw new IllegalStateException("Already freed");
      }

      RegionAllocatorHandle owner = entry.getOwner();
      entry.setFree();
      this.updateUsed(-entry.getLength(), owner);
      BufferSegment next = entry.getNext();
      boolean nextFree = next != null && next.isFree();
      BufferSegment prev = entry.getPrev();
      boolean prevFree = prev != null && prev.isFree();
      if (nextFree && prevFree) {
         this.removeFreeSegment(prev);
         this.removeFreeSegment(next);
         prev.setLength(prev.getLength() + entry.getLength() + next.getLength());
         prev.setNext(next.getNext());
         if (next.getNext() != null) {
            next.getNext().setPrev(prev);
         }

         this.addFreeSegment(prev);
      } else if (nextFree) {
         this.removeFreeSegment(next);
         entry.setLength(entry.getLength() + next.getLength());
         entry.setNext(next.getNext());
         if (next.getNext() != null) {
            next.getNext().setPrev(entry);
         }

         this.addFreeSegment(entry);
      } else if (prevFree) {
         this.removeFreeSegment(prev);
         prev.setLength(prev.getLength() + entry.getLength());
         prev.setNext(entry.getNext());
         if (entry.getNext() != null) {
            entry.getNext().setPrev(prev);
         }

         this.addFreeSegment(prev);
      } else {
         this.addFreeSegment(entry);
      }

      this.checkAssertions();
   }

   @Override
   public void renderDebugMap(GuiGraphicsExtractor graphics, int x, int y, int drawWidth, int drawHeight) {
      super.renderDebugMap(graphics, x, y, drawWidth, drawHeight);
      float fragmentationDegree = this.calculateFragmentationDegree(null);
      int defragmentationSteps = calculateDefragmentationSteps(fragmentationDegree);
      int barLength = (int)(drawHeight * fragmentationDegree);
      int thickness = 3;
      graphics.fill(x, y, x + thickness, y + barLength, -805306369);
      graphics.text(Minecraft.getInstance().font, Integer.toString(defragmentationSteps), x, y, -1);
   }
}
