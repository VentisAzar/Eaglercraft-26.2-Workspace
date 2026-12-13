package org.jctools.queues.unpadded;

abstract class MpmcUnpaddedArrayQueueL1Pad<E> extends ConcurrentSequencedCircularUnpaddedArrayQueue<E> {
   MpmcUnpaddedArrayQueueL1Pad(int capacity) {
      super(capacity);
   }
}
