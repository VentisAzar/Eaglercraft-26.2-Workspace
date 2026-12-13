package org.jctools.queues.unpadded;

abstract class SpmcUnpaddedArrayQueueProducerIndexCacheField<E> extends SpmcUnpaddedArrayQueueMidPad<E> {
   private volatile long producerIndexCache;

   SpmcUnpaddedArrayQueueProducerIndexCacheField(int capacity) {
      super(capacity);
   }

   protected final long lvProducerIndexCache() {
      return this.producerIndexCache;
   }

   protected final void svProducerIndexCache(long newValue) {
      this.producerIndexCache = newValue;
   }
}
