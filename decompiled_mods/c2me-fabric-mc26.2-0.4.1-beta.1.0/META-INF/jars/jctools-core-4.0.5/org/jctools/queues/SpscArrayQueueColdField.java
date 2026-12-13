package org.jctools.queues;

import org.jctools.util.SpscLookAheadUtil;

abstract class SpscArrayQueueColdField<E> extends ConcurrentCircularArrayQueue<E> {
   final int lookAheadStep;

   SpscArrayQueueColdField(int capacity) {
      super(capacity);
      int actualCapacity = this.capacity();
      this.lookAheadStep = SpscLookAheadUtil.computeLookAheadStep(actualCapacity);
   }
}
