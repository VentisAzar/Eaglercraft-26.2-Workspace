package org.jctools.queues.unpadded;

abstract class MpscUnpaddedArrayQueueMidPad<E> extends MpscUnpaddedArrayQueueProducerIndexField<E> {
   MpscUnpaddedArrayQueueMidPad(int capacity) {
      super(capacity);
   }
}
