package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicReferenceArray;
import org.jctools.queues.MessagePassingQueue;
import org.jctools.queues.atomic.AtomicQueueUtil;
import org.jctools.util.Pow2;
import org.jctools.util.RangeUtil;

public class SpscChunkedAtomicUnpaddedArrayQueue<E> extends BaseSpscLinkedAtomicUnpaddedArrayQueue<E> {
   private final int maxQueueCapacity;
   private long producerQueueLimit;

   public SpscChunkedAtomicUnpaddedArrayQueue(int capacity) {
      this(Math.max(8, Pow2.roundToPowerOfTwo(capacity / 8)), capacity);
   }

   public SpscChunkedAtomicUnpaddedArrayQueue(int chunkSize, int capacity) {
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
      this.producerQueueLimit = this.maxQueueCapacity;
   }

   @Override
   final boolean offerColdPath(AtomicReferenceArray<E> buffer, long mask, long pIndex, int offset, E v, MessagePassingQueue.Supplier<? extends E> s) {
      long lookAheadStep = (mask + 1L) / 4L;
      long pBufferLimit = pIndex + lookAheadStep;
      long pQueueLimit = this.producerQueueLimit;
      if (pIndex >= pQueueLimit) {
         long cIndex = this.lvConsumerIndex();
         this.producerQueueLimit = pQueueLimit = cIndex + this.maxQueueCapacity;
         if (pIndex >= pQueueLimit) {
            return false;
         }
      }

      if (pBufferLimit - pQueueLimit > 0L) {
         pBufferLimit = pQueueLimit;
      }

      if (pBufferLimit > pIndex + 1L && null == AtomicQueueUtil.<E>lvRefElement(buffer, AtomicQueueUtil.calcCircularRefElementOffset(pBufferLimit, mask))) {
         this.producerBufferLimit = pBufferLimit - 1L;
         this.writeToQueue(buffer, (E)(v == null ? s.get() : v), pIndex, offset);
      } else if (null == AtomicQueueUtil.<E>lvRefElement(buffer, AtomicQueueUtil.calcCircularRefElementOffset(pIndex + 1L, mask))) {
         this.writeToQueue(buffer, (E)(v == null ? s.get() : v), pIndex, offset);
      } else {
         AtomicReferenceArray<E> newBuffer = AtomicQueueUtil.allocateRefArray((int)(mask + 2L));
         this.producerBuffer = newBuffer;
         this.linkOldToNew(pIndex, buffer, offset, newBuffer, offset, (E)(v == null ? s.get() : v));
      }

      return true;
   }

   @Override
   public int capacity() {
      return this.maxQueueCapacity;
   }
}
