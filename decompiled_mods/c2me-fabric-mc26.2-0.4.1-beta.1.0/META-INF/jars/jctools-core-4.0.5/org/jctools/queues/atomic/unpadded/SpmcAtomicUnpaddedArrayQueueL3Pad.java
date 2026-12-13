package org.jctools.queues.atomic.unpadded;

abstract class SpmcAtomicUnpaddedArrayQueueL3Pad<E> extends SpmcAtomicUnpaddedArrayQueueProducerIndexCacheField<E> {
   SpmcAtomicUnpaddedArrayQueueL3Pad(int capacity) {
      super(capacity);
   }
}
