package org.jctools.queues.atomic.unpadded;

abstract class SpscAtomicUnpaddedArrayQueueL2Pad<E> extends SpscAtomicUnpaddedArrayQueueProducerIndexFields<E> {
   SpscAtomicUnpaddedArrayQueueL2Pad(int capacity) {
      super(capacity);
   }
}
