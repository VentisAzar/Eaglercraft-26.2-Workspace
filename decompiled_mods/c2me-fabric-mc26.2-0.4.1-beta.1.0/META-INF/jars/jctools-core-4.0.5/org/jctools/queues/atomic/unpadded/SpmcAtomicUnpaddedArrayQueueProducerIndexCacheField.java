package org.jctools.queues.atomic.unpadded;

abstract class SpmcAtomicUnpaddedArrayQueueProducerIndexCacheField<E> extends SpmcAtomicUnpaddedArrayQueueMidPad<E> {
   private volatile long producerIndexCache;

   SpmcAtomicUnpaddedArrayQueueProducerIndexCacheField(int capacity) {
      super(capacity);
   }

   protected final long lvProducerIndexCache() {
      return this.producerIndexCache;
   }

   protected final void svProducerIndexCache(long newValue) {
      this.producerIndexCache = newValue;
   }
}
