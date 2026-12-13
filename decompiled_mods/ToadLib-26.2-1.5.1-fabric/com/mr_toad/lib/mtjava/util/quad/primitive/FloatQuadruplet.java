package com.mr_toad.lib.mtjava.util.quad.primitive;

import com.mr_toad.lib.mtjava.util.quad.Quadruplet;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;

public final class FloatQuadruplet extends Quadruplet<Float, Float, Float, Float> {
   FloatQuadruplet(float first, float second, float third, float fourth) {
      super(first, second, third, fourth);
   }

   public static FloatQuadruplet of(float f, float s, float t, float fo) {
      return new FloatQuadruplet(f, s, t, fo);
   }

   public FloatQuadruplet mapFloatFirst(Float2FloatFunction f) {
      return (FloatQuadruplet)this.<Float>mapFirst(f);
   }

   public FloatQuadruplet mapFloatSecond(Float2FloatFunction f) {
      return (FloatQuadruplet)this.<Float>mapSecond(f);
   }

   public FloatQuadruplet mapFloatThird(Float2FloatFunction f) {
      return (FloatQuadruplet)this.<Float>mapThird(f);
   }

   public FloatQuadruplet mapFloatFourth(Float2FloatFunction f) {
      return (FloatQuadruplet)this.<Float>mapFourth(f);
   }

   public DoubleQuadruplet convertToDouble() {
      return new DoubleQuadruplet(this.first.floatValue(), this.second.floatValue(), this.third.floatValue(), this.fourth.floatValue());
   }
}
