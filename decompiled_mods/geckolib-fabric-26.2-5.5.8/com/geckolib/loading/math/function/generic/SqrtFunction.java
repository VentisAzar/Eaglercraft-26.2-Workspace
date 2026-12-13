package com.geckolib.loading.math.function.generic;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.function.MathFunction;
import org.jspecify.annotations.Nullable;

public final class SqrtFunction extends MathFunction {
   private final MathValue value;

   public SqrtFunction(MathValue... values) {
      super(values);
      this.value = values[0];
   }

   @Override
   public String getName() {
      return "math.sqrt";
   }

   @Override
   public double compute(@Nullable ControllerState controllerState) {
      return Math.sqrt(Math.max(0.0, this.value.get(controllerState)));
   }

   @Override
   public void validate(MathValue... inputs) throws IllegalArgumentException {
      super.validate(inputs);
      if (!this.value.isMutable() && this.value.get(null) < 0.0) {
         throw new IllegalArgumentException(String.format("Sqrt function %s provided a negative value!", this));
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
