package com.geckolib.loading.definition.animation.object;

import com.geckolib.animation.object.EasingType;
import com.geckolib.cache.animation.Keyframe;
import com.geckolib.loading.math.MathValue;
import org.jspecify.annotations.Nullable;

public record KeyframeTriplet(Keyframe x, Keyframe y, Keyframe z) {
   public KeyframeTriplet(
      double timestamp,
      double keyframeLength,
      @Nullable KeyframeTriplet previousTriplet,
      MathValue xTarget,
      MathValue yTarget,
      MathValue zTarget,
      EasingType easingType,
      MathValue[] easingArgs
   ) {
      MathValue fromX = previousTriplet != null ? previousTriplet.x().endValue() : xTarget;
      MathValue fromY = previousTriplet != null ? previousTriplet.y().endValue() : yTarget;
      MathValue fromZ = previousTriplet != null ? previousTriplet.z().endValue() : zTarget;
      this(
         new Keyframe(timestamp, keyframeLength, fromX, xTarget, easingType, easingArgs),
         new Keyframe(timestamp, keyframeLength, fromY, yTarget, easingType, easingArgs),
         new Keyframe(timestamp, keyframeLength, fromZ, zTarget, easingType, easingArgs)
      );
   }
}
