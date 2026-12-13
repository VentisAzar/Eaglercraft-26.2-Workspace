package com.geckolib.animation.state;

import com.geckolib.animation.object.EasingType;
import com.geckolib.loading.math.value.Variable;
import com.geckolib.renderer.base.GeoRenderState;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMap;
import org.jspecify.annotations.Nullable;

public record ControllerState(
   AnimationPoint animationPoint,
   @Nullable AnimationPoint prevAnimationPoint,
   double transitionTime,
   int transitionTicks,
   boolean additive,
   @Nullable EasingType easingOverride,
   GeoRenderState renderState,
   Reference2DoubleMap<Variable> queryValues
) {
   public float partialTick() {
      return this.renderState.getPartialTick();
   }

   public double getQueryValue(Variable variable) {
      return this.queryValues.getDouble(variable);
   }
}
