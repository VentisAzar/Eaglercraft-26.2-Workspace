package dev.isxander.zoomify.zoom

public open class TimedInterpolator(timeIn: () -> Double, timeOut: () -> Double) : LinearInterpolator() {
   public final val timeIn: () -> Double
   public final val timeOut: () -> Double

   init {
      this.timeIn = timeIn
      this.timeOut = timeOut
   }

   public override fun getTimeIncrement(zoomingOut: Boolean, tickDelta: Double, targetInterpolation: Double, currentInterpolation: Double): Double {
      return tickDelta / (if (zoomingOut) (this.timeOut() as java.lang.Number).doubleValue() else (this.timeIn() as java.lang.Number).doubleValue())
   }

   public open val isSmooth: Boolean
      public open get() {
         return this.getGoingIn() && (this.timeIn() as java.lang.Number).doubleValue() > 0.0
            || !this.getGoingIn() && (this.timeOut() as java.lang.Number).doubleValue() > 0.0
         }

}
