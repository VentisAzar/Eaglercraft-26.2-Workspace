package org.jctools.queues.atomic.unpadded;

import org.jctools.queues.atomic.SequencedAtomicReferenceArrayQueue;

abstract class MpmcAtomicUnpaddedArrayQueueL1Pad<E> extends SequencedAtomicReferenceArrayQueue<E> {
   MpmcAtomicUnpaddedArrayQueueL1Pad(int capacity) {
      super(capacity);
   }
}
