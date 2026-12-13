package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicReferenceArray;
import org.jctools.queues.MessagePassingQueue;
import org.jctools.queues.atomic.AtomicQueueUtil;
import org.jctools.util.Pow2;
import org.jctools.util.RangeUtil;
import org.jctools.util.SpscLookAheadUtil;

public class SpscGrowableAtomicUnpaddedArrayQueue<E> extends BaseSpscLinkedAtomicUnpaddedArrayQueue<E> {
   private final int maxQueueCapacity;
   private long lookAheadStep;

   public SpscGrowableAtomicUnpaddedArrayQueue(int capacity) {
      this(Math.max(8, Pow2.roundToPowerOfTwo(capacity / 8)), capacity);
   }

   public SpscGrowableAtomicUnpaddedArrayQueue(int chunkSize, int capacity) {
      RangeUtil.checkGreaterThanOrEqual(capacity, 16, "capacity");
      RangeUtil.checkGreaterThanOrEqual(chunkSize, 8, "chunkSize");
      this.maxQueueCapacity = Pow2.roundToPowerOfTwo(capacity);
      int chunkCapacity = Pow2.roundToPowerOfTwo(chunkSize);
      RangeUtil.checkLessThan(chunkCapacity, this.maxQueueCapacity, "chunkCapacity");
      long mask = chunkCapacity - 1;
      AtomicReferenceArray<E> buffer = AtomicQueueUtil.allocateRefArray(chunkCapacity + 1);
      this.producerBuffer = buffer;
      this.producerMask = mask;
      this.consumerBuffer = buffer;
      this.consumerMask = mask;
      this.producerBufferLimit = mask - 1L;
      this.adjustLookAheadStep(chunkCapacity);
   }

   @Override
   final boolean offerColdPath(AtomicReferenceArray<E> buffer, long mask, long index, int offset, E v, MessagePassingQueue.Supplier<? extends E> s) {
      long lookAheadStep = this.lookAheadStep;
      if (lookAheadStep > 0L) {
         int lookAheadElementOffset = AtomicQueueUtil.calcCircularRefElementOffset(index + lookAheadStep, mask);
         if (null == AtomicQueueUtil.<E>lvRefElement(buffer, lookAheadElementOffset)) {
            this.producerBufferLimit = index + lookAheadStep - 1L;
            this.writeToQueue(buffer, (E)(v == null ? s.get() : v), index, offset);
            return true;
         }

         int maxCapacity = this.maxQueueCapacity;
         if (mask + 1L == maxCapacity) {
            if (null == AtomicQueueUtil.<E>lvRefElement(buffer, offset)) {
               this.writeToQueue(buffer, (E)(v == null ? s.get() : v), index, offset);
               return true;
            } else {
               return false;
            }
         } else {
            if (null == AtomicQueueUtil.<E>lvRefElement(buffer, AtomicQueueUtil.calcCircularRefElementOffset(index + 1L, mask))) {
               this.writeToQueue(buffer, (E)(v == null ? s.get() : v), index, offset);
            } else {
               AtomicReferenceArray<E> newBuffer = AtomicQueueUtil.allocateRefArray((int)(2L * (mask + 1L) + 1L));
               this.producerBuffer = newBuffer;
               this.producerMask = AtomicQueueUtil.length(newBuffer) - 2;
               int offsetInNew = AtomicQueueUtil.calcCircularRefElementOffset(index, this.producerMask);
               this.linkOldToNew(index, buffer, offset, newBuffer, offsetInNew, (E)(v == null ? s.get() : v));
               int newCapacity = (int)(this.producerMask + 1L);
               if (newCapacity == maxCapacity) {
                  long currConsumerIndex = this.lvConsumerIndex();
                  this.lookAheadStep = -(index - currConsumerIndex);
                  this.producerBufferLimit = currConsumerIndex + maxCapacity;
               } else {
                  this.producerBufferLimit = index + this.producerMask - 1L;
                  this.adjustLookAheadStep(newCapacity);
               }
            }

            return true;
         }
      } else {
         long prevElementsInOtherBuffers = -lookAheadStep;
         long currConsumerIndex = this.lvConsumerIndex();
         int size = (int)(index - currConsumerIndex);
         int maxCapacity = (int)mask + 1;
         if (size == maxCapacity) {
            return false;
         }

         long firstIndexInCurrentBuffer = this.producerBufferLimit - maxCapacity + prevElementsInOtherBuffers;
         if (currConsumerIndex >= firstIndexInCurrentBuffer) {
            this.adjustLookAheadStep(maxCapacity);
         } else {
            this.lookAheadStep = (int)(currConsumerIndex - firstIndexInCurrentBuffer);
         }

         this.producerBufferLimit = currConsumerIndex + maxCapacity;
         this.writeToQueue(buffer, (E)(v == null ? s.get() : v), index, offset);
         return true;
      }
   }

   private void adjustLookAheadStep(int capacity) {
      this.lookAheadStep = SpscLookAheadUtil.computeLookAheadStep(capacity);
   }

   @Override
   public int capacity() {
      return this.maxQueueCapacity;
   }
}
