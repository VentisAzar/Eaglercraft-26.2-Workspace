package dev.isxander.zoomify.utils

public fun interface Transition {
   public abstract fun apply(t: Double): Double {
   }

   public open fun inverse(x: Double): Double {
      throw UnsupportedOperationException()
   }

   public open fun hasInverse(): Boolean {
      var var1: Boolean
      try {
         this.inverse(0.0)
         var1 = true
      } catch (var3: UnsupportedOperationException) {
         var1 = false
      }

      return var1
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun inverse(`$this`: Transition, x: Double): Double {
         `$this`.inverse(x)
      }

      @Deprecated
      @JvmStatic
      fun hasInverse(`$this`: Transition): Boolean {
         `$this`.hasInverse()
      }
   }
}
