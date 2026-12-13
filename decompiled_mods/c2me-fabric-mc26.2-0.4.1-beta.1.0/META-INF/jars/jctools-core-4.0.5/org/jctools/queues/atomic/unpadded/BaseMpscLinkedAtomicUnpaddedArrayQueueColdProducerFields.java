package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicLongFieldUpdater;
import java.util.concurrent.atomic.AtomicReferenceArray;

abstract class BaseMpscLinkedAtomicUnpaddedArrayQueueColdProducerFields<E> extends BaseMpscLinkedAtomicUnpaddedArrayQueuePad3<E> {
   private static final AtomicLongFieldUpdater<BaseMpscLinkedAtomicUnpaddedArrayQueueColdProducerFields> P_LIMIT_UPDATER = AtomicLongFieldUpdater.newUpdater(
      BaseMpscLinkedAtomicUnpaddedArrayQueueColdProducerFields.class, "producerLimit"
   );
   private volatile long producerLimit;
   protected long producerMask;
   protected AtomicReferenceArray<E> producerBuffer;

   final long lvProducerLimit() {
      return this.producerLimit;
   }

   final boolean casProducerLimit(long expect, long newValue) {
      return P_LIMIT_UPDATER.compareAndSet(this, expect, newValue);
   }

   final void soProducerLimit(long newValue) {
      P_LIMIT_UPDATER.lazySet(this, newValue);
   }
}
