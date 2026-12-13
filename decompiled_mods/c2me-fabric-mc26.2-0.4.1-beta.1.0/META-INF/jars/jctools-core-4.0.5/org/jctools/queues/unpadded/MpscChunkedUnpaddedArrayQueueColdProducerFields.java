package org.jctools.queues.unpadded;

import org.jctools.util.Pow2;
import org.jctools.util.RangeUtil;

abstract class MpscChunkedUnpaddedArrayQueueColdProducerFields<E> extends BaseMpscLinkedUnpaddedArrayQueue<E> {
   protected final long maxQueueCapacity;

   MpscChunkedUnpaddedArrayQueueColdProducerFields(int initialCapacity, int maxCapacity) {
      super(initialCapacity);
      RangeUtil.checkGreaterThanOrEqual(maxCapacity, 4, "maxCapacity");
      RangeUtil.checkLessThan(Pow2.roundToPowerOfTwo(initialCapacity), Pow2.roundToPowerOfTwo(maxCapacity), "initialCapacity");
      this.maxQueueCapacity = (long)Pow2.roundToPowerOfTwo(maxCapacity) << 1;
   }
}
