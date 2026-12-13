package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicLongFieldUpdater;

abstract class SpmcAtomicUnpaddedArrayQueueProducerIndexField<E> extends SpmcAtomicUnpaddedArrayQueueL1Pad<E> {
   private static final AtomicLongFieldUpdater<SpmcAtomicUnpaddedArrayQueueProducerIndexField> P_INDEX_UPDATER = AtomicLongFieldUpdater.newUpdater(
      SpmcAtomicUnpaddedArrayQueueProducerIndexField.class, "producerIndex"
   );
   private volatile long producerIndex;

   SpmcAtomicUnpaddedArrayQueueProducerIndexField(int capacity) {
      super(capacity);
   }

   @Override
   public final long lvProducerIndex() {
      return this.producerIndex;
   }

   final long lpProducerIndex() {
      return this.producerIndex;
   }

   final void soProducerIndex(long newValue) {
      P_INDEX_UPDATER.lazySet(this, newValue);
   }
}
