package org.jctools.queues.unpadded;

abstract class SpmcUnpaddedArrayQueueL3Pad<E> extends SpmcUnpaddedArrayQueueProducerIndexCacheField<E> {
   SpmcUnpaddedArrayQueueL3Pad(int capacity) {
      super(capacity);
   }
}
