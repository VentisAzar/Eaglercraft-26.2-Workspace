package org.jctools.queues.atomic;

abstract class SpmcAtomicArrayQueueProducerIndexCacheField<E> extends SpmcAtomicArrayQueueMidPad<E> {
   private volatile long producerIndexCache;

   SpmcAtomicArrayQueueProducerIndexCacheField(int capacity) {
      super(capacity);
   }

   protected final long lvProducerIndexCache() {
      return this.producerIndexCache;
   }

   protected final void svProducerIndexCache(long newValue) {
      this.producerIndexCache = newValue;
   }
}
