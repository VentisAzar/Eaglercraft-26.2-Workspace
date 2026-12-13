package com.geckolib.loading.math.value;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import org.jspecify.annotations.Nullable;

public record Constant(double value) implements MathValue {
   @Override
   public double get(@Nullable ControllerState controllerState) {
      return this.value;
   }

   @Override
   public boolean isMutable() {
      return false;
   }

   @Override
   public String toString() {
      return String.valueOf(this.value);
   }
}
