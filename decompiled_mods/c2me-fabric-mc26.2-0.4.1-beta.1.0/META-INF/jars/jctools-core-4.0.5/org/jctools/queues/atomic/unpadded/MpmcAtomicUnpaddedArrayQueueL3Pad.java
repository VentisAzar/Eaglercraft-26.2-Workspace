package org.jctools.queues.atomic.unpadded;

abstract class MpmcAtomicUnpaddedArrayQueueL3Pad<E> extends MpmcAtomicUnpaddedArrayQueueConsumerIndexField<E> {
   MpmcAtomicUnpaddedArrayQueueL3Pad(int capacity) {
      super(capacity);
   }
}
