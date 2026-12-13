package org.jctools.queues.atomic.unpadded;

abstract class SpscAtomicUnpaddedArrayQueueL3Pad<E> extends SpscAtomicUnpaddedArrayQueueConsumerIndexField<E> {
   SpscAtomicUnpaddedArrayQueueL3Pad(int capacity) {
      super(capacity);
   }
}
