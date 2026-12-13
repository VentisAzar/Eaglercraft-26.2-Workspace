package org.jctools.queues.unpadded;

abstract class SpmcUnpaddedArrayQueueL2Pad<E> extends SpmcUnpaddedArrayQueueProducerIndexField<E> {
   SpmcUnpaddedArrayQueueL2Pad(int capacity) {
      super(capacity);
   }
}
