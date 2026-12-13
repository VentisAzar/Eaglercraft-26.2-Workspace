package com.geckolib.loading.math.value;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.Operator;
import java.util.Set;
import org.apache.commons.lang3.mutable.MutableDouble;
import org.jspecify.annotations.Nullable;

public record Calculation(Operator operator, MathValue argA, MathValue argB, boolean isMutable, Set<Variable> usedVariables, MutableDouble cachedValue)
   implements MathValue {
   public Calculation(Operator operator, MathValue argA, MathValue argB) {
      this(operator, argA, argB, argA.isMutable() || argB.isMutable(), MathValue.collectUsedVariables(argA, argB), new MutableDouble(Double.MIN_VALUE));
   }

   @Override
   public double get(@Nullable ControllerState controllerState) {
      if (this.isMutable) {
         return this.compute(controllerState);
      }

      if (this.cachedValue.doubleValue() == Double.MIN_VALUE) {
         this.cachedValue.setValue(this.compute(controllerState));
      }

      return this.cachedValue.doubleValue();
   }

   private double compute(@Nullable ControllerState controllerState) {
      if (this.operator == Operator.OR) {
         return this.operator.compute(this.argA.get(controllerState), 0.0) == 0.0 && this.operator.compute(0.0, this.argB.get(controllerState)) == 0.0
            ? 0.0
            : 1.0;
      } else if (this.operator != Operator.AND) {
         return this.operator.compute(this.argA.get(controllerState), this.argB.get(controllerState));
      } else {
         return this.operator.compute(this.argA.get(controllerState), 1.0) != 0.0 && this.operator.compute(1.0, this.argB.get(controllerState)) != 0.0
            ? 1.0
            : 0.0;
      }
   }

   @Override
   public Set<Variable> getUsedVariables() {
      return this.usedVariables;
   }

   @Override
   public String toString() {
      return this.argA + " " + this.operator.symbol() + " " + this.argB;
   }
}
