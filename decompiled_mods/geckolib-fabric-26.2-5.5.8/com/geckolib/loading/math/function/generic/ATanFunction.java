package com.geckolib.loading.math.function.generic;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.function.MathFunction;
import org.jspecify.annotations.Nullable;

public final class ATanFunction extends MathFunction {
   private final MathValue value;

   public ATanFunction(MathValue... values) {
      super(values);
      this.value = values[0];
   }

   @Override
   public String getName() {
      return "math.atan";
   }

   @Override
   public double compute(@Nullable ControllerState controllerState) {
      double value = this.value.get(controllerState);
      return value == 0.0 ? 0.0 : Math.atan(value);
   }

   @Override
   public int getMinArgs() {
      return 1;
   }

   @Override
   public MathValue[] getArgs() {
      return new MathValue[]{this.value};
   }
}
