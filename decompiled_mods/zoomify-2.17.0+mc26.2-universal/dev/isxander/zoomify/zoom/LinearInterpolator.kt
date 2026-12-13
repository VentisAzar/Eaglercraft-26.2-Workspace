package dev.isxander.zoomify.zoom

public sealed class LinearInterpolator protected constructor() : Interpolator {
   protected final var goingIn: Boolean = true
      private set

   public open val isSmooth: Boolean = true

   public override fun tickInterpolation(targetInterpolation: Double, currentInterpolation: Double, tickDelta: Double): Double {
      if (targetInterpolation > currentInterpolation) {
         this.goingIn = true
         return Math.min(currentInterpolation + this.getTimeIncrement(false, tickDelta, targetInterpolation, currentInterpolation), targetInterpolation)
      } else if (targetInterpolation < currentInterpolation) {
         this.goingIn = false
         return Math.max(currentInterpolation - this.getTimeIncrement(true, tickDelta, targetInterpolation, currentInterpolation), targetInterpolation)
      } else {
         this.goingIn = true
         return targetInterpolation
      }
   }

   public abstract fun getTimeIncrement(zoomingOut: Boolean, tickDelta: Double, targetInterpolation: Double, currentInterpolation: Double): Double {
   }
}
