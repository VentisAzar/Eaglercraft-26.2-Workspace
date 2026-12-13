package org.jctools.queues.atomic.unpadded;

import org.jctools.queues.atomic.AtomicReferenceArrayQueue;

abstract class MpscAtomicUnpaddedArrayQueueL1Pad<E> extends AtomicReferenceArrayQueue<E> {
   MpscAtomicUnpaddedArrayQueueL1Pad(int capacity) {
      super(capacity);
   }
}
