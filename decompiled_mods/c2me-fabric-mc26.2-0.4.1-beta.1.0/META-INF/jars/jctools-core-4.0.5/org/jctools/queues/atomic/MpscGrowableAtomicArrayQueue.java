package org.jctools.queues.atomic;

import java.util.concurrent.atomic.AtomicReferenceArray;
import org.jctools.util.Pow2;
import org.jctools.util.RangeUtil;

public class MpscGrowableAtomicArrayQueue<E> extends MpscChunkedAtomicArrayQueue<E> {
   public MpscGrowableAtomicArrayQueue(int maxCapacity) {
      super(Math.max(2, Pow2.roundToPowerOfTwo(maxCapacity / 8)), maxCapacity);
   }

   public MpscGrowableAtomicArrayQueue(int initialCapacity, int maxCapacity) {
      super(initialCapacity, maxCapacity);
   }

   @Override
   protected int getNextBufferSize(AtomicReferenceArray<E> buffer) {
      long maxSize = this.maxQueueCapacity / 2L;
      RangeUtil.checkLessThanOrEqual(AtomicQueueUtil.length(buffer), maxSize, "buffer.length");
      int newSize = 2 * (AtomicQueueUtil.length(buffer) - 1);
      return newSize + 1;
   }

   @Override
   protected long getCurrentBufferCapacity(long mask) {
      return mask + 2L == this.maxQueueCapacity ? this.maxQueueCapacity : mask;
   }
}
