package org.jctools.queues.unpadded;

abstract class SpmcUnpaddedArrayQueueMidPad<E> extends SpmcUnpaddedArrayQueueConsumerIndexField<E> {
   SpmcUnpaddedArrayQueueMidPad(int capacity) {
      super(capacity);
   }
}
