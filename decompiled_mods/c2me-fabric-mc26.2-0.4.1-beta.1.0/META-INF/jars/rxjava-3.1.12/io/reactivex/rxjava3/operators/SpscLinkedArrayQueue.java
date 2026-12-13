package io.reactivex.rxjava3.operators;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.internal.util.Pow2;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReferenceArray;

public final class SpscLinkedArrayQueue<T> implements SimplePlainQueue<T> {
   static final int MAX_LOOK_AHEAD_STEP = Integer.getInteger("jctools.spsc.max.lookahead.step", 4096);
   final AtomicLong producerIndex = new AtomicLong();
   int producerLookAheadStep;
   long producerLookAhead;
   final int producerMask;
   AtomicReferenceArray<Object> producerBuffer;
   final int consumerMask;
   AtomicReferenceArray<Object> consumerBuffer;
   final AtomicLong consumerIndex = new AtomicLong();
   private static final Object HAS_NEXT = new Object();

   public SpscLinkedArrayQueue(final int bufferSize) {
      int p2capacity = Pow2.roundToPowerOfTwo(Math.max(8, bufferSize));
      int mask = p2capacity - 1;
      AtomicReferenceArray<Object> buffer = new AtomicReferenceArray<>(p2capacity + 1);
      this.producerBuffer = buffer;
      this.producerMask = mask;
      this.adjustLookAheadStep(p2capacity);
      this.consumerBuffer = buffer;
      this.consumerMask = mask;
      this.producerLookAhead = mask - 1;
      this.soProducerIndex(0L);
   }

   @Override
   public boolean offer(final T e) {
      if (null == e) {
         throw new NullPointerException("Null is not a valid element");
      }

      AtomicReferenceArray<Object> buffer = this.producerBuffer;
      long index = this.lpProducerIndex();
      int mask = this.producerMask;
      int offset = calcWrappedOffset(index, mask);
      if (index < this.producerLookAhead) {
         return this.writeToQueue(buffer, e, index, offset);
      }

      int lookAheadStep = this.producerLookAheadStep;
      int lookAheadElementOffset = calcWrappedOffset(index + lookAheadStep, mask);
      if (null == lvElement(buffer, lookAheadElementOffset)) {
         this.producerLookAhead = index + lookAheadStep - 1L;
         return this.writeToQueue(buffer, e, index, offset);
      }

      if (null == lvElement(buffer, calcWrappedOffset(index + 1L, mask))) {
         return this.writeToQueue(buffer, e, index, offset);
      }

      this.resize(buffer, index, offset, e, mask);
      return true;
   }

   private boolean writeToQueue(final AtomicReferenceArray<Object> buffer, final T e, final long index, final int offset) {
      soElement(buffer, offset, e);
      this.soProducerIndex(index + 1L);
      return true;
   }

   private void resize(final AtomicReferenceArray<Object> oldBuffer, final long currIndex, final int offset, final T e, final long mask) {
      int capacity = oldBuffer.length();
      AtomicReferenceArray<Object> newBuffer = new AtomicReferenceArray<>(capacity);
      this.producerBuffer = newBuffer;
      this.producerLookAhead = currIndex + mask - 1L;
      soElement(newBuffer, offset, e);
      this.soNext(oldBuffer, newBuffer);
      soElement(oldBuffer, offset, HAS_NEXT);
      this.soProducerIndex(currIndex + 1L);
   }

   private void soNext(AtomicReferenceArray<Object> curr, AtomicReferenceArray<Object> next) {
      soElement(curr, calcDirectOffset(curr.length() - 1), next);
   }

   private AtomicReferenceArray<Object> lvNextBufferAndUnlink(AtomicReferenceArray<Object> curr, int nextIndex) {
      int nextOffset = calcDirectOffset(nextIndex);
      AtomicReferenceArray<Object> nextBuffer = (AtomicReferenceArray<Object>)lvElement(curr, nextOffset);
      soElement(curr, nextOffset, null);
      return nextBuffer;
   }

   @Nullable
   @Override
   public T poll() {
      AtomicReferenceArray<Object> buffer = this.consumerBuffer;
      long index = this.lpConsumerIndex();
      int mask = this.consumerMask;
      int offset = calcWrappedOffset(index, mask);
      Object e = lvElement(buffer, offset);
      boolean isNextBuffer = e == HAS_NEXT;
      if (null != e && !isNextBuffer) {
         soElement(buffer, offset, null);
         this.soConsumerIndex(index + 1L);
         return (T)e;
      } else {
         return isNextBuffer ? this.newBufferPoll(this.lvNextBufferAndUnlink(buffer, mask + 1), index, mask) : null;
      }
   }

   private T newBufferPoll(AtomicReferenceArray<Object> nextBuffer, final long index, final int mask) {
      this.consumerBuffer = nextBuffer;
      int offsetInNew = calcWrappedOffset(index, mask);
      T n = (T)lvElement(nextBuffer, offsetInNew);
      if (null != n) {
         soElement(nextBuffer, offsetInNew, null);
         this.soConsumerIndex(index + 1L);
      }

      return n;
   }

   @Nullable
   public T peek() {
      AtomicReferenceArray<Object> buffer = this.consumerBuffer;
      long index = this.lpConsumerIndex();
      int mask = this.consumerMask;
      int offset = calcWrappedOffset(index, mask);
      Object e = lvElement(buffer, offset);
      return (T)(e == HAS_NEXT ? this.newBufferPeek(this.lvNextBufferAndUnlink(buffer, mask + 1), index, mask) : e);
   }

   private T newBufferPeek(AtomicReferenceArray<Object> nextBuffer, final long index, final int mask) {
      this.consumerBuffer = nextBuffer;
      int offsetInNew = calcWrappedOffset(index, mask);
      return (T)lvElement(nextBuffer, offsetInNew);
   }

   @Override
   public void clear() {
      while (this.poll() != null || !this.isEmpty()) {
      }
   }

   public int size() {
      long after = this.lvConsumerIndex();

      long before;
      long currentProducerIndex;
      do {
         before = after;
         currentProducerIndex = this.lvProducerIndex();
         after = this.lvConsumerIndex();
      } while (before != after);

      return (int)(currentProducerIndex - after);
   }

   @Override
   public boolean isEmpty() {
      return this.lvProducerIndex() == this.lvConsumerIndex();
   }

   private void adjustLookAheadStep(int capacity) {
      this.producerLookAheadStep = Math.min(capacity / 4, MAX_LOOK_AHEAD_STEP);
   }

   private long lvProducerIndex() {
      return this.producerIndex.get();
   }

   private long lvConsumerIndex() {
      return this.consumerIndex.get();
   }

   private long lpProducerIndex() {
      return this.producerIndex.get();
   }

   private long lpConsumerIndex() {
      return this.consumerIndex.get();
   }

   private void soProducerIndex(long v) {
      this.producerIndex.lazySet(v);
   }

   private void soConsumerIndex(long v) {
      this.consumerIndex.lazySet(v);
   }

   private static int calcWrappedOffset(long index, int mask) {
      return calcDirectOffset((int)index & mask);
   }

   private static int calcDirectOffset(int index) {
      return index;
   }

   private static void soElement(AtomicReferenceArray<Object> buffer, int offset, Object e) {
      buffer.lazySet(offset, e);
   }

   private static Object lvElement(AtomicReferenceArray<Object> buffer, int offset) {
      return buffer.get(offset);
   }

   @Override
   public boolean offer(T first, T second) {
      AtomicReferenceArray<Object> buffer = this.producerBuffer;
      long p = this.lvProducerIndex();
      int m = this.producerMask;
      int pi = calcWrappedOffset(p + 2L, m);
      if (null == lvElement(buffer, pi)) {
         pi = calcWrappedOffset(p, m);
         soElement(buffer, pi + 1, second);
         soElement(buffer, pi, first);
         this.soProducerIndex(p + 2L);
      } else {
         int capacity = buffer.length();
         AtomicReferenceArray<Object> newBuffer = new AtomicReferenceArray<>(capacity);
         this.producerBuffer = newBuffer;
         pi = calcWrappedOffset(p, m);
         soElement(newBuffer, pi + 1, second);
         soElement(newBuffer, pi, first);
         this.soNext(buffer, newBuffer);
         soElement(buffer, pi, HAS_NEXT);
         this.soProducerIndex(p + 2L);
      }

      return true;
   }
}
