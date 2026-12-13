package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicReferenceArray;
import org.jctools.queues.MessagePassingQueue;
import org.jctools.queues.MessagePassingQueueUtil;
import org.jctools.queues.atomic.AtomicQueueUtil;

public class SpmcAtomicUnpaddedArrayQueue<E> extends SpmcAtomicUnpaddedArrayQueueL3Pad<E> {
   public SpmcAtomicUnpaddedArrayQueue(int capacity) {
      super(capacity);
   }

   @Override
   public boolean offer(E e) {
      if (null == e) {
         throw new NullPointerException();
      }

      AtomicReferenceArray<E> buffer = this.buffer;
      int mask = this.mask;
      long currProducerIndex = this.lvProducerIndex();
      int offset = AtomicQueueUtil.calcCircularRefElementOffset(currProducerIndex, mask);
      if (null != AtomicQueueUtil.<E>lvRefElement(buffer, offset)) {
         long size = currProducerIndex - this.lvConsumerIndex();
         if (size > mask) {
            return false;
         }

         while (null != AtomicQueueUtil.lvRefElement(buffer, offset)) {
         }
      }

      AtomicQueueUtil.soRefElement(buffer, offset, e);
      this.soProducerIndex(currProducerIndex + 1L);
      return true;
   }

   @Override
   public E poll() {
      long currProducerIndexCache = this.lvProducerIndexCache();

      long currentConsumerIndex;
      do {
         currentConsumerIndex = this.lvConsumerIndex();
         if (currentConsumerIndex >= currProducerIndexCache) {
            long currProducerIndex = this.lvProducerIndex();
            if (currentConsumerIndex >= currProducerIndex) {
               return null;
            }

            currProducerIndexCache = currProducerIndex;
            this.svProducerIndexCache(currProducerIndex);
         }
      } while (!this.casConsumerIndex(currentConsumerIndex, currentConsumerIndex + 1L));

      return this.removeElement(this.buffer, currentConsumerIndex, this.mask);
   }

   private E removeElement(AtomicReferenceArray<E> buffer, long index, int mask) {
      int offset = AtomicQueueUtil.calcCircularRefElementOffset(index, mask);
      E e = AtomicQueueUtil.lpRefElement(buffer, offset);
      AtomicQueueUtil.soRefElement(buffer, offset, null);
      return e;
   }

   @Override
   public E peek() {
      AtomicReferenceArray<E> buffer = this.buffer;
      int mask = this.mask;
      long currProducerIndexCache = this.lvProducerIndexCache();
      long nextConsumerIndex = this.lvConsumerIndex();

      long currentConsumerIndex;
      E e;
      do {
         currentConsumerIndex = nextConsumerIndex;
         if (currentConsumerIndex >= currProducerIndexCache) {
            long currProducerIndex = this.lvProducerIndex();
            if (currentConsumerIndex >= currProducerIndex) {
               return null;
            }

            currProducerIndexCache = currProducerIndex;
            this.svProducerIndexCache(currProducerIndex);
         }

         e = AtomicQueueUtil.lvRefElement(buffer, AtomicQueueUtil.calcCircularRefElementOffset(currentConsumerIndex, mask));
         nextConsumerIndex = this.lvConsumerIndex();
      } while (null == e || nextConsumerIndex != currentConsumerIndex);

      return e;
   }

   @Override
   public boolean relaxedOffer(E e) {
      if (null == e) {
         throw new NullPointerException("Null is not a valid element");
      }

      AtomicReferenceArray<E> buffer = this.buffer;
      int mask = this.mask;
      long producerIndex = this.lpProducerIndex();
      int offset = AtomicQueueUtil.calcCircularRefElementOffset(producerIndex, mask);
      if (null != AtomicQueueUtil.<E>lvRefElement(buffer, offset)) {
         return false;
      }

      AtomicQueueUtil.soRefElement(buffer, offset, e);
      this.soProducerIndex(producerIndex + 1L);
      return true;
   }

   @Override
   public E relaxedPoll() {
      return this.poll();
   }

   @Override
   public E relaxedPeek() {
      AtomicReferenceArray<E> buffer = this.buffer;
      int mask = this.mask;
      long nextConsumerIndex = this.lvConsumerIndex();

      long currentConsumerIndex;
      E e;
      do {
         currentConsumerIndex = nextConsumerIndex;
         e = AtomicQueueUtil.lvRefElement(buffer, AtomicQueueUtil.calcCircularRefElementOffset(currentConsumerIndex, mask));
         nextConsumerIndex = this.lvConsumerIndex();
      } while (nextConsumerIndex != currentConsumerIndex);

      return e;
   }

   @Override
   public int drain(MessagePassingQueue.Consumer<E> c, int limit) {
      if (null == c) {
         throw new IllegalArgumentException("c is null");
      }

      if (limit < 0) {
         throw new IllegalArgumentException("limit is negative: " + limit);
      }

      if (limit == 0) {
         return 0;
      }

      AtomicReferenceArray<E> buffer = this.buffer;
      int mask = this.mask;
      long currProducerIndexCache = this.lvProducerIndexCache();
      int adjustedLimit = 0;

      long currentConsumerIndex;
      do {
         currentConsumerIndex = this.lvConsumerIndex();
         if (currentConsumerIndex >= currProducerIndexCache) {
            long currProducerIndex = this.lvProducerIndex();
            if (currentConsumerIndex >= currProducerIndex) {
               return 0;
            }

            currProducerIndexCache = currProducerIndex;
            this.svProducerIndexCache(currProducerIndex);
         }

         int remaining = (int)(currProducerIndexCache - currentConsumerIndex);
         adjustedLimit = Math.min(remaining, limit);
      } while (!this.casConsumerIndex(currentConsumerIndex, currentConsumerIndex + adjustedLimit));

      for (int i = 0; i < adjustedLimit; i++) {
         c.accept(this.removeElement(buffer, currentConsumerIndex + i, mask));
      }

      return adjustedLimit;
   }

   @Override
   public int fill(MessagePassingQueue.Supplier<E> s, int limit) {
      if (null == s) {
         throw new IllegalArgumentException("supplier is null");
      }

      if (limit < 0) {
         throw new IllegalArgumentException("limit is negative:" + limit);
      }

      if (limit == 0) {
         return 0;
      }

      AtomicReferenceArray<E> buffer = this.buffer;
      int mask = this.mask;
      long producerIndex = this.lpProducerIndex();

      for (int i = 0; i < limit; i++) {
         int offset = AtomicQueueUtil.calcCircularRefElementOffset(producerIndex, mask);
         if (null != AtomicQueueUtil.<E>lvRefElement(buffer, offset)) {
            return i;
         }

         producerIndex++;
         AtomicQueueUtil.soRefElement(buffer, offset, s.get());
         this.soProducerIndex(producerIndex);
      }

      return limit;
   }

   @Override
   public int drain(MessagePassingQueue.Consumer<E> c) {
      return MessagePassingQueueUtil.drain(this, c);
   }

   @Override
   public int fill(MessagePassingQueue.Supplier<E> s) {
      return this.fill(s, this.capacity());
   }

   @Override
   public void drain(MessagePassingQueue.Consumer<E> c, MessagePassingQueue.WaitStrategy w, MessagePassingQueue.ExitCondition exit) {
      MessagePassingQueueUtil.drain(this, c, w, exit);
   }

   @Override
   public void fill(MessagePassingQueue.Supplier<E> s, MessagePassingQueue.WaitStrategy w, MessagePassingQueue.ExitCondition e) {
      MessagePassingQueueUtil.fill(this, s, w, e);
   }
}
