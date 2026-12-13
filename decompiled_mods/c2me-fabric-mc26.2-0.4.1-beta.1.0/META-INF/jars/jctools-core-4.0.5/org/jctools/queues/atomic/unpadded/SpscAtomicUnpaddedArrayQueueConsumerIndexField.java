package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicLongFieldUpdater;

abstract class SpscAtomicUnpaddedArrayQueueConsumerIndexField<E> extends SpscAtomicUnpaddedArrayQueueL2Pad<E> {
   private static final AtomicLongFieldUpdater<SpscAtomicUnpaddedArrayQueueConsumerIndexField> C_INDEX_UPDATER = AtomicLongFieldUpdater.newUpdater(
      SpscAtomicUnpaddedArrayQueueConsumerIndexField.class, "consumerIndex"
   );
   private volatile long consumerIndex;

   SpscAtomicUnpaddedArrayQueueConsumerIndexField(int capacity) {
      super(capacity);
   }

   @Override
   public final long lvConsumerIndex() {
      return this.consumerIndex;
   }

   final long lpConsumerIndex() {
      return this.consumerIndex;
   }

   final void soConsumerIndex(long newValue) {
      C_INDEX_UPDATER.lazySet(this, newValue);
   }
}
