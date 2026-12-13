package com.geckolib.loading.math.function.generic;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.function.MathFunction;
import org.jspecify.annotations.Nullable;

public final class SinFunction extends MathFunction {
   private final MathValue value;

   public SinFunction(MathValue... values) {
      super(values);
      this.value = values[0];
   }

   @Override
   public String getName() {
      return "math.sin";
   }

   @Override
   public double compute(@Nullable ControllerState controllerState) {
      return Math.sin(this.value.get(controllerState) * (float) (Math.PI / 180.0));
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
