package dev.isxander.zoomify.zoom

public class SmoothInterpolator(smoothness: () -> Double) : LinearInterpolator() {
   public final val smoothness: () -> Double

   init {
      this.smoothness = smoothness
   }

   public override fun getTimeIncrement(zoomingOut: Boolean, tickDelta: Double, targetInterpolation: Double, currentInterpolation: Double): Double {
      return (if (!zoomingOut) targetInterpolation - currentInterpolation else currentInterpolation - targetInterpolation)
         * (this.smoothness() as java.lang.Number).doubleValue()
         / 0.05
         * tickDelta
      }

   public override fun tickInterpolation(targetInterpolation: Double, currentInterpolation: Double, tickDelta: Double): Double {
      return if (!this.isSmooth) targetInterpolation else super.tickInterpolation(targetInterpolation, currentInterpolation, tickDelta)
   }

   public open val isSmooth: Boolean
      public open get() {
         return (this.smoothness() as java.lang.Number).doubleValue() != 1.0
      }

}
