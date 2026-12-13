package org.jctools.counters;

import org.jctools.util.UnsafeAccess;

class FixedSizeStripedLongCounterV8 extends FixedSizeStripedLongCounter {
   public FixedSizeStripedLongCounterV8(int stripesCount) {
      super(stripesCount);
   }

   @Override
   protected void inc(long[] cells, long offset, long delta) {
      UnsafeAccess.UNSAFE.getAndAddLong(cells, offset, delta);
   }

   @Override
   protected long getAndReset(long[] cells, long offset) {
      return UnsafeAccess.UNSAFE.getAndSetLong(cells, offset, 0L);
   }
}
