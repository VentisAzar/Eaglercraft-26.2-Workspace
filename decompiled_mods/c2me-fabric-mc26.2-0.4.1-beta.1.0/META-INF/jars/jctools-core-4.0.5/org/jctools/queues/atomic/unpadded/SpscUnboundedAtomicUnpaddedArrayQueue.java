package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicReferenceArray;
import org.jctools.queues.MessagePassingQueue;
import org.jctools.queues.atomic.AtomicQueueUtil;
import org.jctools.util.Pow2;

public class SpscUnboundedAtomicUnpaddedArrayQueue<E> extends BaseSpscLinkedAtomicUnpaddedArrayQueue<E> {
   public SpscUnboundedAtomicUnpaddedArrayQueue(int chunkSize) {
      int chunkCapacity = Math.max(Pow2.roundToPowerOfTwo(chunkSize), 16);
      long mask = chunkCapacity - 1;
      AtomicReferenceArray<E> buffer = AtomicQueueUtil.allocateRefArray(chunkCapacity + 1);
      this.producerBuffer = buffer;
      this.producerMask = mask;
      this.consumerBuffer = buffer;
      this.consumerMask = mask;
      this.producerBufferLimit = mask - 1L;
   }

   @Override
   final boolean offerColdPath(AtomicReferenceArray<E> buffer, long mask, long pIndex, int offset, E v, MessagePassingQueue.Supplier<? extends E> s) {
      long lookAheadStep = (mask + 1L) / 4L;
      long pBufferLimit = pIndex + lookAheadStep;
      if (null == AtomicQueueUtil.<E>lvRefElement(buffer, AtomicQueueUtil.calcCircularRefElementOffset(pBufferLimit, mask))) {
         this.producerBufferLimit = pBufferLimit - 1L;
         this.writeToQueue(buffer, (E)(v == null ? s.get() : v), pIndex, offset);
      } else if (null == AtomicQueueUtil.<E>lvRefElement(buffer, AtomicQueueUtil.calcCircularRefElementOffset(pIndex + 1L, mask))) {
         this.writeToQueue(buffer, (E)(v == null ? s.get() : v), pIndex, offset);
      } else {
         AtomicReferenceArray<E> newBuffer = AtomicQueueUtil.allocateRefArray((int)(mask + 2L));
         this.producerBuffer = newBuffer;
         this.producerBufferLimit = pIndex + mask - 1L;
         this.linkOldToNew(pIndex, buffer, offset, newBuffer, offset, (E)(v == null ? s.get() : v));
      }

      return true;
   }

   @Override
   public int fill(MessagePassingQueue.Supplier<E> s) {
      return this.fill(s, (int)this.producerMask);
   }

   @Override
   public int capacity() {
      return -1;
   }
}
