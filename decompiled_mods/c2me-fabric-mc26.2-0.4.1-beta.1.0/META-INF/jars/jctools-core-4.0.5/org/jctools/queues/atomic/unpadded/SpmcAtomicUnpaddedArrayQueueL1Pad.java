package org.jctools.queues.atomic.unpadded;

import org.jctools.queues.atomic.AtomicReferenceArrayQueue;

abstract class SpmcAtomicUnpaddedArrayQueueL1Pad<E> extends AtomicReferenceArrayQueue<E> {
   SpmcAtomicUnpaddedArrayQueueL1Pad(int capacity) {
      super(capacity);
   }
}
