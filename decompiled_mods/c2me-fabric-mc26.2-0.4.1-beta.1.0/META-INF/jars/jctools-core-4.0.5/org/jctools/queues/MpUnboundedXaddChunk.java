package org.jctools.queues;

import org.jctools.util.UnsafeAccess;
import org.jctools.util.UnsafeRefArrayAccess;

public class MpUnboundedXaddChunk<R, E> {
   public static final int NOT_USED = -1;
   private static final long PREV_OFFSET = UnsafeAccess.fieldOffset(MpUnboundedXaddChunk.class, "prev");
   private static final long NEXT_OFFSET = UnsafeAccess.fieldOffset(MpUnboundedXaddChunk.class, "next");
   private static final long INDEX_OFFSET = UnsafeAccess.fieldOffset(MpUnboundedXaddChunk.class, "index");
   private final boolean pooled;
   private final E[] buffer;
   private volatile R prev;
   private volatile long index;
   private volatile R next;

   protected MpUnboundedXaddChunk(long index, R prev, int size, boolean pooled) {
      this.buffer = (E[])UnsafeRefArrayAccess.allocateRefArray(size);
      this.soPrev(prev);
      this.spIndex(index);
      this.pooled = pooled;
   }

   public final boolean isPooled() {
      return this.pooled;
   }

   public final long lvIndex() {
      return this.index;
   }

   public final void soIndex(long index) {
      UnsafeAccess.UNSAFE.putOrderedLong(this, INDEX_OFFSET, index);
   }

   final void spIndex(long index) {
      UnsafeAccess.UNSAFE.putLong(this, INDEX_OFFSET, index);
   }

   public final R lvNext() {
      return this.next;
   }

   public final void soNext(R value) {
      UnsafeAccess.UNSAFE.putOrderedObject(this, NEXT_OFFSET, value);
   }

   public final R lvPrev() {
      return this.prev;
   }

   public final void soPrev(R value) {
      UnsafeAccess.UNSAFE.putObject(this, PREV_OFFSET, value);
   }

   public final void soElement(int index, E e) {
      UnsafeRefArrayAccess.soRefElement(this.buffer, UnsafeRefArrayAccess.calcRefElementOffset(index), e);
   }

   public final E lvElement(int index) {
      return UnsafeRefArrayAccess.lvRefElement(this.buffer, UnsafeRefArrayAccess.calcRefElementOffset(index));
   }

   public final E spinForElement(int index, boolean isNull) {
      E[] buffer = this.buffer;
      long offset = UnsafeRefArrayAccess.calcRefElementOffset(index);

      E e;
      do {
         e = UnsafeRefArrayAccess.lvRefElement(buffer, offset);
      } while (isNull != (e == null));

      return e;
   }
}
