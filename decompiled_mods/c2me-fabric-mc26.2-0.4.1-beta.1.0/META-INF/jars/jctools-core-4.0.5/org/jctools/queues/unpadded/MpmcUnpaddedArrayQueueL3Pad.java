package org.jctools.queues.unpadded;

abstract class MpmcUnpaddedArrayQueueL3Pad<E> extends MpmcUnpaddedArrayQueueConsumerIndexField<E> {
   MpmcUnpaddedArrayQueueL3Pad(int capacity) {
      super(capacity);
   }
}
