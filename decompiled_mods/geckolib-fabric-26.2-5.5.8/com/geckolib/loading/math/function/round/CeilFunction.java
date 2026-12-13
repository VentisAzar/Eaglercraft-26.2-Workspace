package com.geckolib.loading.math.function.round;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.function.MathFunction;
import org.jspecify.annotations.Nullable;

public final class CeilFunction extends MathFunction {
   private final MathValue value;

   public CeilFunction(MathValue... values) {
      super(values);
      this.value = values[0];
   }

   @Override
   public String getName() {
      return "math.ceil";
   }

   @Override
   public double compute(@Nullable ControllerState controllerState) {
      return Math.ceil(this.value.get(controllerState));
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
