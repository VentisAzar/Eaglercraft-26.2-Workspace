package org.jctools.queues.unpadded;

import org.jctools.util.SpscLookAheadUtil;

abstract class SpscUnpaddedArrayQueueColdField<E> extends ConcurrentCircularUnpaddedArrayQueue<E> {
   final int lookAheadStep;

   SpscUnpaddedArrayQueueColdField(int capacity) {
      super(capacity);
      int actualCapacity = this.capacity();
      this.lookAheadStep = SpscLookAheadUtil.computeLookAheadStep(actualCapacity);
   }
}
