package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicLongFieldUpdater;

abstract class SpscAtomicUnpaddedArrayQueueProducerIndexFields<E> extends SpscAtomicUnpaddedArrayQueueL1Pad<E> {
   private static final AtomicLongFieldUpdater<SpscAtomicUnpaddedArrayQueueProducerIndexFields> P_INDEX_UPDATER = AtomicLongFieldUpdater.newUpdater(
      SpscAtomicUnpaddedArrayQueueProducerIndexFields.class, "producerIndex"
   );
   private volatile long producerIndex;
   protected long producerLimit;

   SpscAtomicUnpaddedArrayQueueProducerIndexFields(int capacity) {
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
