package com.geckolib.loading.math.value;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import java.util.Set;
import java.util.StringJoiner;
import org.jspecify.annotations.Nullable;

public record CompoundValue(MathValue[] subValues, Set<Variable> usedVariables) implements MathValue {
   public CompoundValue(MathValue[] subValues) {
      this(subValues, MathValue.collectUsedVariables(subValues));
   }

   @Override
   public double get(@Nullable ControllerState controllerState) {
      for (int i = 0; i < this.subValues.length - 1; i++) {
         this.subValues[i].get(controllerState);
      }

      return this.subValues[this.subValues.length - 1].get(controllerState);
   }

   @Override
   public boolean isMutable() {
      if (!this.usedVariables.isEmpty()) {
         return true;
      }

      for (MathValue subValue : this.subValues) {
         if (subValue.isMutable()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public Set<Variable> getUsedVariables() {
      return this.usedVariables;
   }

   @Override
   public String toString() {
      StringJoiner joiner = new StringJoiner("; ");

      for (MathValue subValue : this.subValues) {
         joiner.add(subValue.toString());
      }

      return joiner.toString();
   }
}
