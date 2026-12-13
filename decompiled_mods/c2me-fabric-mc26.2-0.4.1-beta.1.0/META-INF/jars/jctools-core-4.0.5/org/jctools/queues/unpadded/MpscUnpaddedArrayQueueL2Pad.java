package org.jctools.queues.unpadded;

abstract class MpscUnpaddedArrayQueueL2Pad<E> extends MpscUnpaddedArrayQueueProducerLimitField<E> {
   MpscUnpaddedArrayQueueL2Pad(int capacity) {
      super(capacity);
   }
}
