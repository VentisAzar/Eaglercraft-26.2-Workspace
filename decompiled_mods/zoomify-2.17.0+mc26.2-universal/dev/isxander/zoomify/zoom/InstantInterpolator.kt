package dev.isxander.zoomify.zoom

public object InstantInterpolator : Interpolator {
   public open val isSmooth: Boolean

   public override fun tickInterpolation(targetInterpolation: Double, currentInterpolation: Double, tickDelta: Double): Double {
      return targetInterpolation
   }
}
