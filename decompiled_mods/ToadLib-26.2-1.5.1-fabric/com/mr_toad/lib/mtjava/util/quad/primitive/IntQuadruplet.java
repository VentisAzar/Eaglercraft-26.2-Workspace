package com.mr_toad.lib.mtjava.util.quad.primitive;

import com.mr_toad.lib.mtjava.util.quad.Quadruplet;
import it.unimi.dsi.fastutil.SafeMath;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;

public final class IntQuadruplet extends Quadruplet<Integer, Integer, Integer, Integer> {
   IntQuadruplet(int first, int second, int third, int fourth) {
      super(first, second, third, fourth);
   }

   public static IntQuadruplet of(int f, int s, int t, int fo) {
      return new IntQuadruplet(f, s, t, fo);
   }

   public IntQuadruplet mapIntFirst(Int2IntFunction f) {
      return (IntQuadruplet)this.<Integer>mapFirst(f);
   }

   public IntQuadruplet mapIntSecond(Int2IntFunction f) {
      return (IntQuadruplet)this.<Integer>mapSecond(f);
   }

   public IntQuadruplet mapIntThird(Int2IntFunction f) {
      return (IntQuadruplet)this.<Integer>mapThird(f);
   }

   public IntQuadruplet mapIntFourth(Int2IntFunction f) {
      return (IntQuadruplet)this.<Integer>mapFourth(f);
   }

   public ByteQuadruplet convertToByte() {
      return new ByteQuadruplet(
         SafeMath.safeIntToByte(this.first), SafeMath.safeIntToByte(this.second), SafeMath.safeIntToByte(this.third), SafeMath.safeIntToByte(this.fourth)
      );
   }
}
