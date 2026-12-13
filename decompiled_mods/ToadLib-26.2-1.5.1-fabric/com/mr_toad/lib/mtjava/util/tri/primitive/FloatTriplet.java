package com.mr_toad.lib.mtjava.util.tri.primitive;

import com.mr_toad.lib.mtjava.util.tri.Triplet;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;

public final class FloatTriplet extends Triplet<Float, Float, Float> {
   FloatTriplet(float first, float second, float third) {
      super(first, second, third);
   }

   public static FloatTriplet of(float first, float second, float third) {
      return new FloatTriplet(first, second, third);
   }

   public FloatTriplet mapFloatFirst(Float2FloatFunction f) {
      return (FloatTriplet)this.<Float>mapFirst(f);
   }

   public FloatTriplet mapFloatSecond(Float2FloatFunction f) {
      return (FloatTriplet)this.<Float>mapSecond(f);
   }

   public FloatTriplet mapFloatThird(Float2FloatFunction f) {
      return (FloatTriplet)this.<Float>mapThird(f);
   }

   public DoubleTriplet convertToDouble() {
      return DoubleTriplet.of(this.first.floatValue(), this.second.floatValue(), this.third.floatValue());
   }
}
