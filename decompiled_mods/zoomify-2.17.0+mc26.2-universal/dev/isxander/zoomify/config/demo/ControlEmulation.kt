package dev.isxander.zoomify.config.demo

public fun interface ControlEmulation {
   public abstract fun tick(imageRenderer: ZoomDemoImageRenderer) {
   }

   public open fun pause(imageRenderer: ZoomDemoImageRenderer) {
   }

   public open fun setup(imageRenderer: ZoomDemoImageRenderer) {
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun pause(`$this`: ControlEmulation, imageRenderer: ZoomDemoImageRenderer) {
         `$this`.pause(imageRenderer)
      }

      @Deprecated
      @JvmStatic
      fun setup(`$this`: ControlEmulation, imageRenderer: ZoomDemoImageRenderer) {
         `$this`.setup(imageRenderer)
      }
   }

   public object InitialOnly : ControlEmulation {
      private final var switchPauseTicks: Int

      public override fun tick(imageRenderer: ZoomDemoImageRenderer) {
         if (switchPauseTicks > 0) {
            switchPauseTicks += -1
            if (switchPauseTicks == 0) {
               imageRenderer.keyDown = !imageRenderer.keyDown
            }
         } else if (imageRenderer.zoomHelper.getZoomDivisor(1.0F) == imageRenderer.zoomHelper.getZoomDivisor(0.0F)) {
            switchPauseTicks = 20
         }
      }

      public override fun pause(imageRenderer: ZoomDemoImageRenderer) {
         imageRenderer.keyDown = false
         switchPauseTicks = 20
      }

      public override fun setup(imageRenderer: ZoomDemoImageRenderer) {
         imageRenderer.keyDown = true
      }
   }

   public object ScrollOnly : ControlEmulation {
      private final var scrollPauseTicks: Int
      private final var reverse: Boolean

      public override fun tick(imageRenderer: ZoomDemoImageRenderer) {
         if ((imageRenderer.zoomHelper.maxScrollTiers() as java.lang.Number).intValue() == 0) {
            imageRenderer.zoomHelper.setToZero(false, true)
            imageRenderer.scrollTiers = 0
         } else {
            if (scrollPauseTicks > 0) {
               scrollPauseTicks += -1
            } else {
               scrollPauseTicks = 3
               if (!reverse) {
                  imageRenderer.scrollTiers = imageRenderer.scrollTiers + 1
                  if (imageRenderer.scrollTiers >= (imageRenderer.zoomHelper.maxScrollTiers() as java.lang.Number).intValue()) {
                     reverse = true
                     scrollPauseTicks = 20
                  }
               } else {
                  imageRenderer.scrollTiers = imageRenderer.scrollTiers + -1
                  if (imageRenderer.scrollTiers <= imageRenderer.zoomHelper.minScrollTiers) {
                     reverse = false
                     scrollPauseTicks = 20
                  }
               }
            }
         }
      }

      public override fun setup(imageRenderer: ZoomDemoImageRenderer) {
         imageRenderer.keyDown = true
         imageRenderer.zoomHelper.skipInitial()
      }

      public override fun pause(imageRenderer: ZoomDemoImageRenderer) {
         scrollPauseTicks = 20
         reverse = false
         imageRenderer.scrollTiers = 0
         imageRenderer.zoomHelper.skipInitial()
      }
   }
}
