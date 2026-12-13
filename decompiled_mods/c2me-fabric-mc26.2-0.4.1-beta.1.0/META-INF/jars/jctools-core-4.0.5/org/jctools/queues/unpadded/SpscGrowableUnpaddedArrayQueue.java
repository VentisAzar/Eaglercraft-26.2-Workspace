package org.jctools.queues.unpadded;

import org.jctools.queues.LinkedArrayQueueUtil;
import org.jctools.queues.MessagePassingQueue;
import org.jctools.util.Pow2;
import org.jctools.util.RangeUtil;
import org.jctools.util.SpscLookAheadUtil;
import org.jctools.util.UnsafeRefArrayAccess;

public class SpscGrowableUnpaddedArrayQueue<E> extends BaseSpscLinkedUnpaddedArrayQueue<E> {
   private final int maxQueueCapacity;
   private long lookAheadStep;

   public SpscGrowableUnpaddedArrayQueue(int capacity) {
      this(Math.max(8, Pow2.roundToPowerOfTwo(capacity / 8)), capacity);
   }

   public SpscGrowableUnpaddedArrayQueue(int chunkSize, int capacity) {
      RangeUtil.checkGreaterThanOrEqual(capacity, 16, "capacity");
      RangeUtil.checkGreaterThanOrEqual(chunkSize, 8, "chunkSize");
      this.maxQueueCapacity = Pow2.roundToPowerOfTwo(capacity);
      int chunkCapacity = Pow2.roundToPowerOfTwo(chunkSize);
      RangeUtil.checkLessThan(chunkCapacity, this.maxQueueCapacity, "chunkCapacity");
      long mask = chunkCapacity - 1;
      E[] buffer = (E[])UnsafeRefArrayAccess.allocateRefArray(chunkCapacity + 1);
      this.producerBuffer = buffer;
      this.producerMask = mask;
      this.consumerBuffer = buffer;
      this.consumerMask = mask;
      this.producerBufferLimit = mask - 1L;
      this.adjustLookAheadStep(chunkCapacity);
   }

   @Override
   final boolean offerColdPath(E[] buffer, long mask, long index, long offset, E v, MessagePassingQueue.Supplier<? extends E> s) {
      long lookAheadStep = this.lookAheadStep;
      if (lookAheadStep > 0L) {
         long lookAheadElementOffset = UnsafeRefArrayAccess.calcCircularRefElementOffset(index + lookAheadStep, mask);
         if (null == UnsafeRefArrayAccess.lvRefElement(buffer, lookAheadElementOffset)) {
            this.producerBufferLimit = index + lookAheadStep - 1L;
            this.writeToQueue(buffer, (E)(v == null ? s.get() : v), index, offset);
            return true;
         }

         int maxCapacity = this.maxQueueCapacity;
         if (mask + 1L == maxCapacity) {
            if (null == UnsafeRefArrayAccess.lvRefElement(buffer, offset)) {
               this.writeToQueue(buffer, (E)(v == null ? s.get() : v), index, offset);
               return true;
            } else {
               return false;
            }
         } else {
            if (null == UnsafeRefArrayAccess.lvRefElement(buffer, UnsafeRefArrayAccess.calcCircularRefElementOffset(index + 1L, mask))) {
               this.writeToQueue(buffer, (E)(v == null ? s.get() : v), index, offset);
            } else {
               E[] newBuffer = (E[])UnsafeRefArrayAccess.allocateRefArray((int)(2L * (mask + 1L) + 1L));
               this.producerBuffer = newBuffer;
               this.producerMask = LinkedArrayQueueUtil.length(newBuffer) - 2;
               long offsetInNew = UnsafeRefArrayAccess.calcCircularRefElementOffset(index, this.producerMask);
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
