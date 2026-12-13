package org.jctools.queues.atomic.unpadded;

import org.jctools.queues.atomic.AtomicReferenceArrayQueue;
import org.jctools.util.SpscLookAheadUtil;

abstract class SpscAtomicUnpaddedArrayQueueColdField<E> extends AtomicReferenceArrayQueue<E> {
   final int lookAheadStep;

   SpscAtomicUnpaddedArrayQueueColdField(int capacity) {
      super(capacity);
      int actualCapacity = this.capacity();
      this.lookAheadStep = SpscLookAheadUtil.computeLookAheadStep(actualCapacity);
   }
}
