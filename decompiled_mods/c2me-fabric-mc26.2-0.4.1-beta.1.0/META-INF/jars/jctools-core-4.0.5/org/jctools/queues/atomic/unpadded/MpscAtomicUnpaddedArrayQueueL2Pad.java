package org.jctools.queues.atomic.unpadded;

abstract class MpscAtomicUnpaddedArrayQueueL2Pad<E> extends MpscAtomicUnpaddedArrayQueueProducerLimitField<E> {
   MpscAtomicUnpaddedArrayQueueL2Pad(int capacity) {
      super(capacity);
   }
}
