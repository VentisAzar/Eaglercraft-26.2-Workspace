package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicLongFieldUpdater;

abstract class BaseSpscLinkedAtomicUnpaddedArrayQueueProducerFields<E> extends BaseSpscLinkedAtomicUnpaddedArrayQueueL2Pad<E> {
   private static final AtomicLongFieldUpdater<BaseSpscLinkedAtomicUnpaddedArrayQueueProducerFields> P_INDEX_UPDATER = AtomicLongFieldUpdater.newUpdater(
      BaseSpscLinkedAtomicUnpaddedArrayQueueProducerFields.class, "producerIndex"
   );
   private volatile long producerIndex;

   @Override
   public final long lvProducerIndex() {
      return this.producerIndex;
   }

   final void soProducerIndex(long newValue) {
      P_INDEX_UPDATER.lazySet(this, newValue);
   }

   final long lpProducerIndex() {
      return this.producerIndex;
   }
}
