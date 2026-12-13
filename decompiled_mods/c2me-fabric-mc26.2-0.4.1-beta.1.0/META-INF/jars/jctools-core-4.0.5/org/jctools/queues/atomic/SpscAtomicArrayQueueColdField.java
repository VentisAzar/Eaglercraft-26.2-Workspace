package org.jctools.queues.atomic;

import org.jctools.util.SpscLookAheadUtil;

abstract class SpscAtomicArrayQueueColdField<E> extends AtomicReferenceArrayQueue<E> {
   final int lookAheadStep;

   SpscAtomicArrayQueueColdField(int capacity) {
      super(capacity);
      int actualCapacity = this.capacity();
      this.lookAheadStep = SpscLookAheadUtil.computeLookAheadStep(actualCapacity);
   }
}
