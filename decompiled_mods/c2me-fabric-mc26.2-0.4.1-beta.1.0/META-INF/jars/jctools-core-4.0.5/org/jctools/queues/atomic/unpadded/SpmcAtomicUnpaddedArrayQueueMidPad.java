package org.jctools.queues.atomic.unpadded;

abstract class SpmcAtomicUnpaddedArrayQueueMidPad<E> extends SpmcAtomicUnpaddedArrayQueueConsumerIndexField<E> {
   SpmcAtomicUnpaddedArrayQueueMidPad(int capacity) {
      super(capacity);
   }
}
