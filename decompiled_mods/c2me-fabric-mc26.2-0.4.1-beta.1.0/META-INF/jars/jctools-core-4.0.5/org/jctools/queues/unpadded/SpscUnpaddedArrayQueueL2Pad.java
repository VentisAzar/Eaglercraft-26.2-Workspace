package org.jctools.queues.unpadded;

abstract class SpscUnpaddedArrayQueueL2Pad<E> extends SpscUnpaddedArrayQueueProducerIndexFields<E> {
   SpscUnpaddedArrayQueueL2Pad(int capacity) {
      super(capacity);
   }
}
