package org.jctools.counters;

import org.jctools.util.UnsafeAccess;

public final class CountersFactory {
   private CountersFactory() {
   }

   public static FixedSizeStripedLongCounter createFixedSizeStripedCounter(int stripesCount) {
      return UnsafeAccess.SUPPORTS_GET_AND_ADD_LONG ? new FixedSizeStripedLongCounterV8(stripesCount) : new FixedSizeStripedLongCounterV6(stripesCount);
   }

   public static FixedSizeStripedLongCounter createFixedSizeStripedCounterV6(int stripesCount) {
      return new FixedSizeStripedLongCounterV6(stripesCount);
   }

   public static FixedSizeStripedLongCounter createFixedSizeStripedCounterV8(int stripesCount) {
      return new FixedSizeStripedLongCounterV8(stripesCount);
   }
}
