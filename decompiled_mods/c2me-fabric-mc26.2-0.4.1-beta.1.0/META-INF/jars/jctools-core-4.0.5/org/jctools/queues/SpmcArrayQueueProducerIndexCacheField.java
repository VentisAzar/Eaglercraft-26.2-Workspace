package org.jctools.queues;

abstract class SpmcArrayQueueProducerIndexCacheField<E> extends SpmcArrayQueueMidPad<E> {
   private volatile long producerIndexCache;

   SpmcArrayQueueProducerIndexCacheField(int capacity) {
      super(capacity);
   }

   protected final long lvProducerIndexCache() {
      return this.producerIndexCache;
   }

   protected final void svProducerIndexCache(long newValue) {
      this.producerIndexCache = newValue;
   }
}
