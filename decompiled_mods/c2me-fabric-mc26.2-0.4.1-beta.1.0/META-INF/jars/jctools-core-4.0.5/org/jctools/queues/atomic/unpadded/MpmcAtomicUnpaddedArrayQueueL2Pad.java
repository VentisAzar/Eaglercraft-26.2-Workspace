package org.jctools.queues.atomic.unpadded;

abstract class MpmcAtomicUnpaddedArrayQueueL2Pad<E> extends MpmcAtomicUnpaddedArrayQueueProducerIndexField<E> {
   MpmcAtomicUnpaddedArrayQueueL2Pad(int capacity) {
      super(capacity);
   }
}
