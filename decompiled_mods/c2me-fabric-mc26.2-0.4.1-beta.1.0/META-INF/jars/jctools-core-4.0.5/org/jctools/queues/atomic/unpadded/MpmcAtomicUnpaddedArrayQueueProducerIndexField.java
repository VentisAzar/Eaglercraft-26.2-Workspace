package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicLongFieldUpdater;

abstract class MpmcAtomicUnpaddedArrayQueueProducerIndexField<E> extends MpmcAtomicUnpaddedArrayQueueL1Pad<E> {
   private static final AtomicLongFieldUpdater<MpmcAtomicUnpaddedArrayQueueProducerIndexField> P_INDEX_UPDATER = AtomicLongFieldUpdater.newUpdater(
      MpmcAtomicUnpaddedArrayQueueProducerIndexField.class, "producerIndex"
   );
   private volatile long producerIndex;

   MpmcAtomicUnpaddedArrayQueueProducerIndexField(int capacity) {
      super(capacity);
   }

   @Override
   public final long lvProducerIndex() {
      return this.producerIndex;
   }

   final boolean casProducerIndex(long expect, long newValue) {
      return P_INDEX_UPDATER.compareAndSet(this, expect, newValue);
   }
}
