package com.geckolib.loading.math.value;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import java.util.Set;
import org.jspecify.annotations.Nullable;

public record Negative(MathValue value) implements MathValue {
   @Override
   public double get(@Nullable ControllerState controllerState) {
      return -this.value.get(controllerState);
   }

   @Override
   public boolean isMutable() {
      return this.value.isMutable();
   }

   @Override
   public Set<Variable> getUsedVariables() {
      return this.value.getUsedVariables();
   }

   @Override
   public String toString() {
      return this.value instanceof Constant ? "-" + this.value : "-(" + this.value + ")";
   }
}
