package com.geckolib.loading.math.function.generic;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.function.MathFunction;
import org.jspecify.annotations.Nullable;

public final class ASinFunction extends MathFunction {
   private final MathValue value;

   public ASinFunction(MathValue... values) {
      super(values);
      this.value = values[0];
   }

   @Override
   public String getName() {
      return "math.asin";
   }

   @Override
   public double compute(@Nullable ControllerState controllerState) {
      double value = this.value.get(controllerState);
      if (value >= 1.0) {
         return Math.PI / 2;
      } else if (value == 0.0) {
         return 0.0;
      } else {
         return value <= -1.0 ? -Math.PI / 2 : Math.asin(value);
      }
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
