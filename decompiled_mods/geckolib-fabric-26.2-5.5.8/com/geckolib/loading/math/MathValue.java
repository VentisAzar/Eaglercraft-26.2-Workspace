package com.geckolib.loading.math;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.value.Variable;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Set;
import java.util.function.ToDoubleFunction;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public interface MathValue extends ToDoubleFunction<ControllerState> {
   double get(@Nullable ControllerState var1);

   default boolean isMutable() {
      return true;
   }

   default Set<Variable> getUsedVariables() {
      return Set.of();
   }

   @Internal
   static Set<Variable> collectUsedVariables(MathValue... values) {
      if (values.length == 0) {
         return Set.of();
      }

      if (values.length == 1) {
         return values[0].getUsedVariables();
      }

      Set<Variable> usedVariables = new ReferenceOpenHashSet();

      for (MathValue value : values) {
         usedVariables.addAll(value.getUsedVariables());
      }

      return usedVariables;
   }

   @Deprecated
   @Internal
   default double applyAsDouble(ControllerState controllerState) {
      return this.get(controllerState);
   }
}
