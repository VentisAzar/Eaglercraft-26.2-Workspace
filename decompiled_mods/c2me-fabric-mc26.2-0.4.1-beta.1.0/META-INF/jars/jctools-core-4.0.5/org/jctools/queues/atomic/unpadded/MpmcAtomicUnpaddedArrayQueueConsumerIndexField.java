package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicLongFieldUpdater;

abstract class MpmcAtomicUnpaddedArrayQueueConsumerIndexField<E> extends MpmcAtomicUnpaddedArrayQueueL2Pad<E> {
   private static final AtomicLongFieldUpdater<MpmcAtomicUnpaddedArrayQueueConsumerIndexField> C_INDEX_UPDATER = AtomicLongFieldUpdater.newUpdater(
      MpmcAtomicUnpaddedArrayQueueConsumerIndexField.class, "consumerIndex"
   );
   private volatile long consumerIndex;

   MpmcAtomicUnpaddedArrayQueueConsumerIndexField(int capacity) {
      super(capacity);
   }

   @Override
   public final long lvConsumerIndex() {
      return this.consumerIndex;
   }

   final boolean casConsumerIndex(long expect, long newValue) {
      return C_INDEX_UPDATER.compareAndSet(this, expect, newValue);
   }
}
