package org.jctools.queues;

import org.jctools.util.UnsafeAccess;

abstract class MpscBlockingConsumerArrayQueueProducerFields<E> extends MpscBlockingConsumerArrayQueuePad2<E> {
   private static final long P_INDEX_OFFSET = UnsafeAccess.fieldOffset(MpscBlockingConsumerArrayQueueProducerFields.class, "producerIndex");
   private volatile long producerIndex;

   MpscBlockingConsumerArrayQueueProducerFields(long mask, E[] buffer) {
      super(mask, buffer);
   }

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
