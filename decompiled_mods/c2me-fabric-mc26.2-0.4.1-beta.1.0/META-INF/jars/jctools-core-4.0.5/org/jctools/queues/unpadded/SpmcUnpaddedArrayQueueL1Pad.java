package org.jctools.queues.unpadded;

abstract class SpmcUnpaddedArrayQueueL1Pad<E> extends ConcurrentCircularUnpaddedArrayQueue<E> {
   SpmcUnpaddedArrayQueueL1Pad(int capacity) {
      super(capacity);
   }
}
