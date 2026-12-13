package org.jctools.queues.unpadded;

import org.jctools.util.UnsafeLongArrayAccess;

public abstract class ConcurrentSequencedCircularUnpaddedArrayQueue<E> extends ConcurrentCircularUnpaddedArrayQueue<E> {
   protected final long[] sequenceBuffer;

   public ConcurrentSequencedCircularUnpaddedArrayQueue(int capacity) {
      super(capacity);
      int actualCapacity = (int)(this.mask + 1L);
      this.sequenceBuffer = UnsafeLongArrayAccess.allocateLongArray(actualCapacity);

      for (long i = 0L; i < actualCapacity; i++) {
         UnsafeLongArrayAccess.soLongElement(this.sequenceBuffer, UnsafeLongArrayAccess.calcCircularLongElementOffset(i, this.mask), i);
      }
   }
}
