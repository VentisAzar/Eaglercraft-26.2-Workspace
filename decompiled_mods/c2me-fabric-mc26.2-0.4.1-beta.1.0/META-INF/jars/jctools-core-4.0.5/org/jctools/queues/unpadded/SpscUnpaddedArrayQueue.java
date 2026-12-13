package org.jctools.queues.unpadded;

import org.jctools.queues.MessagePassingQueue;
import org.jctools.util.UnsafeRefArrayAccess;

public class SpscUnpaddedArrayQueue<E> extends SpscUnpaddedArrayQueueL3Pad<E> {
   public SpscUnpaddedArrayQueue(int capacity) {
      super(Math.max(capacity, 4));
   }

   @Override
   public boolean offer(E e) {
      if (null == e) {
         throw new NullPointerException();
      }

      E[] buffer = this.buffer;
      long mask = this.mask;
      long producerIndex = this.lpProducerIndex();
      if (producerIndex >= this.producerLimit && !this.offerSlowPath(buffer, mask, producerIndex)) {
         return false;
      }

      long offset = UnsafeRefArrayAccess.calcCircularRefElementOffset(producerIndex, mask);
      UnsafeRefArrayAccess.soRefElement(buffer, offset, e);
      this.soProducerIndex(producerIndex + 1L);
      return true;
   }

   private boolean offerSlowPath(E[] buffer, long mask, long producerIndex) {
      int lookAheadStep = this.lookAheadStep;
      if (null == UnsafeRefArrayAccess.lvRefElement(buffer, UnsafeRefArrayAccess.calcCircularRefElementOffset(producerIndex + lookAheadStep, mask))) {
         this.producerLimit = producerIndex + lookAheadStep;
      } else {
         long offset = UnsafeRefArrayAccess.calcCircularRefElementOffset(producerIndex, mask);
         if (null != UnsafeRefArrayAccess.lvRefElement(buffer, offset)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public E poll() {
      long consumerIndex = this.lpConsumerIndex();
      long offset = UnsafeRefArrayAccess.calcCircularRefElementOffset(consumerIndex, this.mask);
      E[] buffer = this.buffer;
      E e = UnsafeRefArrayAccess.lvRefElement(buffer, offset);
      if (null == e) {
         return null;
      }

      UnsafeRefArrayAccess.soRefElement(buffer, offset, null);
      this.soConsumerIndex(consumerIndex + 1L);
      return e;
   }

   @Override
   public E peek() {
      return UnsafeRefArrayAccess.lvRefElement(this.buffer, UnsafeRefArrayAccess.calcCircularRefElementOffset(this.lpConsumerIndex(), this.mask));
   }

   @Override
   public boolean relaxedOffer(E message) {
      return this.offer(message);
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
      return this.drain(c, this.capacity());
   }

   @Override
   public int fill(MessagePassingQueue.Supplier<E> s) {
      return this.fill(s, this.capacity());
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

      E[] buffer = this.buffer;
      long mask = this.mask;
      long consumerIndex = this.lpConsumerIndex();

      for (int i = 0; i < limit; i++) {
         long index = consumerIndex + i;
         long offset = UnsafeRefArrayAccess.calcCircularRefElementOffset(index, mask);
         E e = UnsafeRefArrayAccess.lvRefElement(buffer, offset);
         if (null == e) {
            return i;
         }

         UnsafeRefArrayAccess.soRefElement(buffer, offset, null);
         this.soConsumerIndex(index + 1L);
         c.accept(e);
      }

      return limit;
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

      E[] buffer = this.buffer;
      long mask = this.mask;
      int lookAheadStep = this.lookAheadStep;
      long producerIndex = this.lpProducerIndex();

      for (int i = 0; i < limit; i++) {
         long index = producerIndex + i;
         long lookAheadElementOffset = UnsafeRefArrayAccess.calcCircularRefElementOffset(index + lookAheadStep, mask);
         if (null != UnsafeRefArrayAccess.lvRefElement(buffer, lookAheadElementOffset)) {
            long offset = UnsafeRefArrayAccess.calcCircularRefElementOffset(index, mask);
            if (null != UnsafeRefArrayAccess.lvRefElement(buffer, offset)) {
               return i;
            }

            UnsafeRefArrayAccess.soRefElement(buffer, offset, s.get());
            this.soProducerIndex(index + 1L);
         } else {
            int lookAheadLimit = Math.min(lookAheadStep, limit - i);

            for (int j = 0; j < lookAheadLimit; j++) {
               long offset = UnsafeRefArrayAccess.calcCircularRefElementOffset(index + j, mask);
               UnsafeRefArrayAccess.soRefElement(buffer, offset, s.get());
               this.soProducerIndex(index + j + 1L);
            }

            i += lookAheadLimit - 1;
         }
      }

      return limit;
   }

   @Override
   public void drain(MessagePassingQueue.Consumer<E> c, MessagePassingQueue.WaitStrategy w, MessagePassingQueue.ExitCondition exit) {
      if (null == c) {
         throw new IllegalArgumentException("c is null");
      }

      if (null == w) {
         throw new IllegalArgumentException("wait is null");
      }

      if (null == exit) {
         throw new IllegalArgumentException("exit condition is null");
      }

      E[] buffer = this.buffer;
      long mask = this.mask;
      long consumerIndex = this.lpConsumerIndex();
      int counter = 0;

      while (exit.keepRunning()) {
         for (int i = 0; i < 4096; i++) {
            long offset = UnsafeRefArrayAccess.calcCircularRefElementOffset(consumerIndex, mask);
            E e = UnsafeRefArrayAccess.lvRefElement(buffer, offset);
            if (null == e) {
               counter = w.idle(counter);
            } else {
               consumerIndex++;
               counter = 0;
               UnsafeRefArrayAccess.soRefElement(buffer, offset, null);
               this.soConsumerIndex(consumerIndex);
               c.accept(e);
            }
         }
      }
   }

   @Override
   public void fill(MessagePassingQueue.Supplier<E> s, MessagePassingQueue.WaitStrategy w, MessagePassingQueue.ExitCondition e) {
      if (null == w) {
         throw new IllegalArgumentException("waiter is null");
      }

      if (null == e) {
         throw new IllegalArgumentException("exit condition is null");
      }

      if (null == s) {
         throw new IllegalArgumentException("supplier is null");
      }

      E[] buffer = this.buffer;
      long mask = this.mask;
      int lookAheadStep = this.lookAheadStep;
      long producerIndex = this.lpProducerIndex();
      int counter = 0;

      while (e.keepRunning()) {
         long lookAheadElementOffset = UnsafeRefArrayAccess.calcCircularRefElementOffset(producerIndex + lookAheadStep, mask);
         if (null == UnsafeRefArrayAccess.lvRefElement(buffer, lookAheadElementOffset)) {
            for (int j = 0; j < lookAheadStep; j++) {
               long offset = UnsafeRefArrayAccess.calcCircularRefElementOffset(producerIndex, mask);
               producerIndex++;
               UnsafeRefArrayAccess.soRefElement(buffer, offset, s.get());
               this.soProducerIndex(producerIndex);
            }
         } else {
            long offset = UnsafeRefArrayAccess.calcCircularRefElementOffset(producerIndex, mask);
            if (null != UnsafeRefArrayAccess.lvRefElement(buffer, offset)) {
               counter = w.idle(counter);
            } else {
               producerIndex++;
               counter = 0;
               UnsafeRefArrayAccess.soRefElement(buffer, offset, s.get());
               this.soProducerIndex(producerIndex);
            }
         }
      }
   }
}
