package com.mr_toad.lib.mtjava.util.quad.primitive;

import com.mr_toad.lib.mtjava.util.quad.Quadruplet;
import it.unimi.dsi.fastutil.longs.Long2LongFunction;

public final class LongQuadruplet extends Quadruplet<Long, Long, Long, Long> {
   LongQuadruplet(long first, long second, long third, long fourth) {
      super(first, second, third, fourth);
   }

   public static LongQuadruplet of(long f, long s, long t, long fo) {
      return new LongQuadruplet(f, s, t, fo);
   }

   public LongQuadruplet mapLongFirst(Long2LongFunction f) {
      return (LongQuadruplet)this.<Long>mapFirst(f);
   }

   public LongQuadruplet mapLongSecond(Long2LongFunction f) {
      return (LongQuadruplet)this.<Long>mapSecond(f);
   }

   public LongQuadruplet mapLongThird(Long2LongFunction f) {
      return (LongQuadruplet)this.<Long>mapThird(f);
   }

   public LongQuadruplet mapLongFourth(Long2LongFunction f) {
      return (LongQuadruplet)this.<Long>mapFourth(f);
   }
}
