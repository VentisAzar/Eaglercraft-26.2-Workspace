package org.jctools.queues.unpadded;

import org.jctools.util.UnsafeAccess;

abstract class BaseMpscLinkedUnpaddedArrayQueueProducerFields<E> extends BaseMpscLinkedUnpaddedArrayQueuePad1<E> {
   private static final long P_INDEX_OFFSET = UnsafeAccess.fieldOffset(BaseMpscLinkedUnpaddedArrayQueueProducerFields.class, "producerIndex");
   private volatile long producerIndex;

   @Override
   public final long lvProducerIndex() {
      return this.producerIndex;
   }

   final void soProducerIndex(long newValue) {
      UnsafeAccess.UNSAFE.putOrderedLong(this, P_INDEX_OFFSET, newValue);
   }

   final boolean casProducerIndex(long expect, long newValue) {
      return UnsafeAccess.UNSAFE.compareAndSwapLong(this, P_INDEX_OFFSET, expect, newValue);
   }
}
