package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicLongFieldUpdater;

abstract class BaseMpscLinkedAtomicUnpaddedArrayQueueProducerFields<E> extends BaseMpscLinkedAtomicUnpaddedArrayQueuePad1<E> {
   private static final AtomicLongFieldUpdater<BaseMpscLinkedAtomicUnpaddedArrayQueueProducerFields> P_INDEX_UPDATER = AtomicLongFieldUpdater.newUpdater(
      BaseMpscLinkedAtomicUnpaddedArrayQueueProducerFields.class, "producerIndex"
   );
   private volatile long producerIndex;

   @Override
   public final long lvProducerIndex() {
      return this.producerIndex;
   }

   final void soProducerIndex(long newValue) {
      P_INDEX_UPDATER.lazySet(this, newValue);
   }

   final boolean casProducerIndex(long expect, long newValue) {
      return P_INDEX_UPDATER.compareAndSet(this, expect, newValue);
   }
}
