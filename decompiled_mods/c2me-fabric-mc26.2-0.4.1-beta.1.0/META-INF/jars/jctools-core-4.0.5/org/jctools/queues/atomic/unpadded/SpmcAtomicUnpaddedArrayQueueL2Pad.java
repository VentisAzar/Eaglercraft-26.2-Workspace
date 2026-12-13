package org.jctools.queues.atomic.unpadded;

abstract class SpmcAtomicUnpaddedArrayQueueL2Pad<E> extends SpmcAtomicUnpaddedArrayQueueProducerIndexField<E> {
   SpmcAtomicUnpaddedArrayQueueL2Pad(int capacity) {
      super(capacity);
   }
}
