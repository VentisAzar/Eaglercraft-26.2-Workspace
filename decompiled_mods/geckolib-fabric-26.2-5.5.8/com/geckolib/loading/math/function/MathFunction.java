package com.geckolib.loading.math.function;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.value.Variable;
import java.util.Set;
import java.util.StringJoiner;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public abstract class MathFunction implements MathValue {
   private final boolean isMutable;
   private final Set<Variable> usedVariables;
   private double cachedValue = Double.MIN_VALUE;

   protected MathFunction(MathValue... values) {
      if (values.length >= this.getMinArgs()) {
         this.isMutable = this.isMutable(values);
         this.usedVariables = MathValue.collectUsedVariables(values);
      } else {
         this.validate(values);
         throw new IllegalStateException("This should never happen, someone failed to validate a MathFunction!");
      }
   }

   public abstract String getName();

   @Override
   public final double get(@Nullable ControllerState controllerState) {
      if (this.isMutable) {
         return this.compute(controllerState);
      }

      if (this.cachedValue == Double.MIN_VALUE) {
         this.cachedValue = this.compute(controllerState);
      }

      return this.cachedValue;
   }

   public abstract double compute(@Nullable ControllerState var1);

   public boolean isMutable(MathValue... values) {
      for (MathValue value : values) {
         if (value.isMutable()) {
            return true;
         }
      }

      return false;
   }

   public abstract int getMinArgs();

   public abstract MathValue[] getArgs();

   public void validate(MathValue... inputs) throws IllegalArgumentException {
      int minArgs = this.getMinArgs();
      if (inputs.length < minArgs) {
         throw new IllegalArgumentException(String.format("Function '%s' at least %s arguments. Only %s given!", this.getName(), minArgs, inputs.length));
      }
   }

   @Override
   public final boolean isMutable() {
      return this.isMutable;
   }

   @Override
   public Set<Variable> getUsedVariables() {
      return this.usedVariables;
   }

   @Override
   public String toString() {
      MathValue[] args = this.getArgs();
      StringJoiner joiner = new StringJoiner(", ", "(", ")");

      for (MathValue arg : args) {
         joiner.add(arg.toString());
      }

      return this.getName() + joiner;
   }

   @FunctionalInterface
   public interface Factory<T extends MathFunction> {
      T create(MathValue... var1);

      @Internal
      default T createAndValidate(MathValue... values) {
         T function = this.create(values);
         function.validate(values);
         return function;
      }
   }
}
