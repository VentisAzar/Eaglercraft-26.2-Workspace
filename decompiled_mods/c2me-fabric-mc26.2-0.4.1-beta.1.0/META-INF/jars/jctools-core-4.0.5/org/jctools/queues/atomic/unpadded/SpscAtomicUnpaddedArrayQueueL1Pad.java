package org.jctools.queues.atomic.unpadded;

abstract class SpscAtomicUnpaddedArrayQueueL1Pad<E> extends SpscAtomicUnpaddedArrayQueueColdField<E> {
   SpscAtomicUnpaddedArrayQueueL1Pad(int capacity) {
      super(capacity);
   }
}
