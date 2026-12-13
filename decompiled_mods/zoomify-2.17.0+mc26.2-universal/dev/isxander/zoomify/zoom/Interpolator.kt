package dev.isxander.zoomify.zoom

public interface Interpolator {
   public abstract fun tickInterpolation(targetInterpolation: Double, currentInterpolation: Double, tickDelta: Double): Double {
   }

   public open fun modifyInterpolation(interpolation: Double): Double {
      return interpolation
   }

   public open fun modifyPrevInterpolation(interpolation: Double): Double {
      return interpolation
   }

   public val isSmooth: Boolean

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun modifyInterpolation(`$this`: Interpolator, interpolation: Double): Double {
         `$this`.modifyInterpolation(interpolation)
      }

      @Deprecated
      @JvmStatic
      fun modifyPrevInterpolation(`$this`: Interpolator, interpolation: Double): Double {
         `$this`.modifyPrevInterpolation(interpolation)
      }
   }
}
