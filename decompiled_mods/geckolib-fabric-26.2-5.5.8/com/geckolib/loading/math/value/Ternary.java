package com.geckolib.loading.math.value;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import java.util.Set;
import org.jspecify.annotations.Nullable;

public record Ternary(MathValue condition, MathValue trueValue, MathValue falseValue, Set<Variable> usedVariables) implements MathValue {
   public Ternary(MathValue condition, MathValue trueValue, MathValue falseValue) {
      this(condition, trueValue, falseValue, MathValue.collectUsedVariables(condition, trueValue, falseValue));
   }

   @Override
   public double get(@Nullable ControllerState controllerState) {
      return this.condition.get(controllerState) != 0.0 ? this.trueValue.get(controllerState) : this.falseValue.get(controllerState);
   }

   @Override
   public boolean isMutable() {
      return this.condition.isMutable() || this.trueValue.isMutable() || this.falseValue.isMutable();
   }

   @Override
   public Set<Variable> getUsedVariables() {
      return this.usedVariables;
   }

   @Override
   public String toString() {
      return this.condition + " ? " + this.trueValue + " : " + this.falseValue;
   }
}
