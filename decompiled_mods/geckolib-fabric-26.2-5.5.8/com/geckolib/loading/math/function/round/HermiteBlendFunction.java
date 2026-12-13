package com.geckolib.loading.math.function.round;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.function.MathFunction;
import org.jspecify.annotations.Nullable;

public final class HermiteBlendFunction extends MathFunction {
   private final MathValue valueA;

   public HermiteBlendFunction(MathValue... values) {
      super(values);
      this.valueA = values[0];
   }

   @Override
   public String getName() {
      return "math.hermite_blend";
   }

   @Override
   public double compute(@Nullable ControllerState controllerState) {
      double value = this.valueA.get(controllerState);
      return 3.0 * value * value - 2.0 * value * value * value;
   }

   @Override
   public int getMinArgs() {
      return 1;
   }

   @Override
   public MathValue[] getArgs() {
      return new MathValue[]{this.valueA};
   }
}
