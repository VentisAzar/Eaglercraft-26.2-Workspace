package org.jctools.queues.atomic.unpadded;

import java.util.Iterator;
import java.util.concurrent.atomic.AtomicReferenceArray;
import org.jctools.queues.IndexedQueueSizeUtil;
import org.jctools.queues.MessagePassingQueue;
import org.jctools.queues.MessagePassingQueueUtil;
import org.jctools.queues.QueueProgressIndicators;
import org.jctools.queues.atomic.AtomicQueueUtil;
import org.jctools.util.PortableJvmInfo;

abstract class BaseSpscLinkedAtomicUnpaddedArrayQueue<E>
   extends BaseSpscLinkedAtomicUnpaddedArrayQueueProducerColdFields<E>
   implements MessagePassingQueue<E>,
   QueueProgressIndicators {
   private static final Object JUMP = new Object();

   @Override
   public final Iterator<E> iterator() {
      throw new UnsupportedOperationException();
   }

   @Override
   public final int size() {
      return IndexedQueueSizeUtil.size(this, 1);
   }

   @Override
   public final boolean isEmpty() {
      return IndexedQueueSizeUtil.isEmpty(this);
   }

   @Override
   public String toString() {
      return this.getClass().getName();
   }

   @Override
   public long currentProducerIndex() {
      return this.lvProducerIndex();
   }

   @Override
   public long currentConsumerIndex() {
      return this.lvConsumerIndex();
   }

   protected final void soNext(AtomicReferenceArray<E> curr, AtomicReferenceArray<E> next) {
      int offset = AtomicQueueUtil.nextArrayOffset(curr);
      AtomicQueueUtil.soRefElement(curr, offset, next);
   }

   protected final AtomicReferenceArray<E> lvNextArrayAndUnlink(AtomicReferenceArray<E> curr) {
      int offset = AtomicQueueUtil.nextArrayOffset(curr);
      AtomicReferenceArray<E> nextBuffer = (AtomicReferenceArray<E>)AtomicQueueUtil.<E>lvRefElement(curr, offset);
      AtomicQueueUtil.soRefElement(curr, offset, null);
      return nextBuffer;
   }

   @Override
   public boolean relaxedOffer(E e) {
      return this.offer(e);
   }

   @Override
   public E relaxedPoll() {
      return this.poll();
   }

   @Override
   public E relaxedPeek() {
      return this.peek();
   }

   @Override
   public int drain(MessagePassingQueue.Consumer<E> c) {
      return MessagePassingQueueUtil.drain(this, c);
   }

   @Override
   public int fill(MessagePassingQueue.Supplier<E> s) {
      long result = 0L;
      int capacity = this.capacity();

      do {
         int filled = this.fill(s, PortableJvmInfo.RECOMENDED_OFFER_BATCH);
         if (filled == 0) {
            return (int)result;
         }

         result += filled;
      } while (result <= capacity);

      return (int)result;
   }

   @Override
   public int drain(MessagePassingQueue.Consumer<E> c, int limit) {
      return MessagePassingQueueUtil.drain(this, c, limit);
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

      for (int i = 0; i < limit; i++) {
         AtomicReferenceArray<E> buffer = this.producerBuffer;
         long index = this.lpProducerIndex();
         long mask = this.producerMask;
         int offset = AtomicQueueUtil.calcCircularRefElementOffset(index, mask);
         if (index < this.producerBufferLimit) {
            this.writeToQueue(buffer, s.get(), index, offset);
         } else if (!this.offerColdPath(buffer, mask, index, offset, null, s)) {
            return i;
         }
      }

      return limit;
   }

   @Override
   public void drain(MessagePassingQueue.Consumer<E> c, MessagePassingQueue.WaitStrategy wait, MessagePassingQueue.ExitCondition exit) {
      MessagePassingQueueUtil.drain(this, c, wait, exit);
   }

   @Override
   public void fill(MessagePassingQueue.Supplier<E> s, MessagePassingQueue.WaitStrategy wait, MessagePassingQueue.ExitCondition exit) {
      MessagePassingQueueUtil.fill(this, s, wait, exit);
   }

   @Override
   public boolean offer(E e) {
      if (null == e) {
         throw new NullPointerException();
      } else {
         AtomicReferenceArray<E> buffer = this.producerBuffer;
         long index = this.lpProducerIndex();
         long mask = this.producerMask;
         int offset = AtomicQueueUtil.calcCircularRefElementOffset(index, mask);
         if (index < this.producerBufferLimit) {
            this.writeToQueue(buffer, e, index, offset);
            return true;
         } else {
            return this.offerColdPath(buffer, mask, index, offset, e, null);
         }
      }
   }

   abstract boolean offerColdPath(AtomicReferenceArray<E> var1, long var2, long var4, int var6, E var7, MessagePassingQueue.Supplier<? extends E> var8);

   @Override
   public E poll() {
      AtomicReferenceArray<E> buffer = this.consumerBuffer;
      long index = this.lpConsumerIndex();
      long mask = this.consumerMask;
      int offset = AtomicQueueUtil.calcCircularRefElementOffset(index, mask);
      Object e = AtomicQueueUtil.lvRefElement(buffer, offset);
      boolean isNextBuffer = e == JUMP;
      if (null != e && !isNextBuffer) {
         this.soConsumerIndex(index + 1L);
         AtomicQueueUtil.soRefElement(buffer, offset, null);
         return (E)e;
      } else {
         return isNextBuffer ? this.newBufferPoll(buffer, index) : null;
      }
   }

   @Override
   public E peek() {
      AtomicReferenceArray<E> buffer = this.consumerBuffer;
      long index = this.lpConsumerIndex();
      long mask = this.consumerMask;
      int offset = AtomicQueueUtil.calcCircularRefElementOffset(index, mask);
      Object e = AtomicQueueUtil.lvRefElement(buffer, offset);
      return (E)(e == JUMP ? this.newBufferPeek(buffer, index) : e);
   }

   final void linkOldToNew(long currIndex, AtomicReferenceArray<E> oldBuffer, int offset, AtomicReferenceArray<E> newBuffer, int offsetInNew, E e) {
      AtomicQueueUtil.soRefElement(newBuffer, offsetInNew, e);
      this.soNext(oldBuffer, newBuffer);
      AtomicQueueUtil.soRefElement(oldBuffer, offset, JUMP);
      this.soProducerIndex(currIndex + 1L);
   }

   final void writeToQueue(AtomicReferenceArray<E> buffer, E e, long index, int offset) {
      AtomicQueueUtil.soRefElement(buffer, offset, e);
      this.soProducerIndex(index + 1L);
   }

   private E newBufferPeek(AtomicReferenceArray<E> buffer, long index) {
      AtomicReferenceArray<E> nextBuffer = this.lvNextArrayAndUnlink(buffer);
      this.consumerBuffer = nextBuffer;
      long mask = AtomicQueueUtil.length(nextBuffer) - 2;
      this.consumerMask = mask;
      int offset = AtomicQueueUtil.calcCircularRefElementOffset(index, mask);
      return AtomicQueueUtil.lvRefElement(nextBuffer, offset);
   }

   private E newBufferPoll(AtomicReferenceArray<E> buffer, long index) {
      AtomicReferenceArray<E> nextBuffer = this.lvNextArrayAndUnlink(buffer);
      this.consumerBuffer = nextBuffer;
      long mask = AtomicQueueUtil.length(nextBuffer) - 2;
      this.consumerMask = mask;
      int offset = AtomicQueueUtil.calcCircularRefElementOffset(index, mask);
      E n = AtomicQueueUtil.lvRefElement(nextBuffer, offset);
      if (null == n) {
         throw new IllegalStateException("new buffer must have at least one element");
      }

      this.soConsumerIndex(index + 1L);
      AtomicQueueUtil.soRefElement(nextBuffer, offset, null);
      return n;
   }
}
