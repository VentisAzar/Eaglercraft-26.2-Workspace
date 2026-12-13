package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicLongFieldUpdater;

abstract class BaseSpscLinkedAtomicUnpaddedArrayQueueConsumerField<E> extends BaseSpscLinkedAtomicUnpaddedArrayQueueConsumerColdFields<E> {
   private static final AtomicLongFieldUpdater<BaseSpscLinkedAtomicUnpaddedArrayQueueConsumerField> C_INDEX_UPDATER = AtomicLongFieldUpdater.newUpdater(
      BaseSpscLinkedAtomicUnpaddedArrayQueueConsumerField.class, "consumerIndex"
   );
   private volatile long consumerIndex;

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
