package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicLongFieldUpdater;
import java.util.concurrent.atomic.AtomicReferenceArray;

abstract class BaseMpscLinkedAtomicUnpaddedArrayQueueConsumerFields<E> extends BaseMpscLinkedAtomicUnpaddedArrayQueuePad2<E> {
   private static final AtomicLongFieldUpdater<BaseMpscLinkedAtomicUnpaddedArrayQueueConsumerFields> C_INDEX_UPDATER = AtomicLongFieldUpdater.newUpdater(
      BaseMpscLinkedAtomicUnpaddedArrayQueueConsumerFields.class, "consumerIndex"
   );
   private volatile long consumerIndex;
   protected long consumerMask;
   protected AtomicReferenceArray<E> consumerBuffer;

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
