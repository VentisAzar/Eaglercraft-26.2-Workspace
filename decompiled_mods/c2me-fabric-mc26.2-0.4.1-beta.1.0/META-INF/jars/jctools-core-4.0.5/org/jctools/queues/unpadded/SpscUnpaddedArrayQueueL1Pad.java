package org.jctools.queues.unpadded;

abstract class SpscUnpaddedArrayQueueL1Pad<E> extends SpscUnpaddedArrayQueueColdField<E> {
   SpscUnpaddedArrayQueueL1Pad(int capacity) {
      super(capacity);
   }
}
