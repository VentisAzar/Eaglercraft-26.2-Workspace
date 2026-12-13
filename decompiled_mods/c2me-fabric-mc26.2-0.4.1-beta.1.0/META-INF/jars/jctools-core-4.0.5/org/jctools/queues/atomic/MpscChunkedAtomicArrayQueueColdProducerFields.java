package org.jctools.queues.atomic;

import org.jctools.util.Pow2;
import org.jctools.util.RangeUtil;

abstract class MpscChunkedAtomicArrayQueueColdProducerFields<E> extends BaseMpscLinkedAtomicArrayQueue<E> {
   protected final long maxQueueCapacity;

   MpscChunkedAtomicArrayQueueColdProducerFields(int initialCapacity, int maxCapacity) {
      super(initialCapacity);
      RangeUtil.checkGreaterThanOrEqual(maxCapacity, 4, "maxCapacity");
      RangeUtil.checkLessThan(Pow2.roundToPowerOfTwo(initialCapacity), Pow2.roundToPowerOfTwo(maxCapacity), "initialCapacity");
      this.maxQueueCapacity = (long)Pow2.roundToPowerOfTwo(maxCapacity) << 1;
   }
}
