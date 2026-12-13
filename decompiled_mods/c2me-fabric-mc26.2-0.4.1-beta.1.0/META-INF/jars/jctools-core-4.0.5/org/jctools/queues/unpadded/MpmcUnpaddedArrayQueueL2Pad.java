package org.jctools.queues.unpadded;

abstract class MpmcUnpaddedArrayQueueL2Pad<E> extends MpmcUnpaddedArrayQueueProducerIndexField<E> {
   MpmcUnpaddedArrayQueueL2Pad(int capacity) {
      super(capacity);
   }
}
