package dev.isxander.zoomify.config.demo

import dev.isxander.yacl3.gui.image.impl.AnimatedDynamicTextureImage
import dev.isxander.zoomify.zoom.ZoomHelper
import java.util.Optional
import java.util.concurrent.CompletableFuture
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier

public class FirstPersonDemo(zoomHelper: ZoomHelper, zoomControl: ControlEmulation) : ZoomDemoImageRenderer(zoomHelper, zoomControl) {
   public final var keepHandFov: Boolean
      internal set

   private final val handRenderer: CompletableFuture<AnimatedDynamicTextureImage>
   private final val worldRenderer: CompletableFuture<AnimatedDynamicTextureImage>

   init {
      this.handRenderer = ZoomDemoImageRenderer.makeWebp(HAND_TEXTURE)
      this.worldRenderer = ZoomDemoImageRenderer.makeWebp(WORLD_TEXTURE)
   }

   public override fun render(graphics: GuiGraphicsExtractor, x: Int, y: Int, renderWidth: Int, deltaTime: Float): Int {
      val ratio: Double = renderWidth / 1916.0
      val renderHeight: Int = (int)(910 * (renderWidth / 1916.0))
      if (this.handRenderer.isDone() && this.worldRenderer.isDone()) {
         graphics.enableScissor(x, y, x + renderWidth, y + renderHeight)
         graphics.pose().pushMatrix()
         graphics.pose().translate((float)x, (float)y)
         graphics.pose().scale((float)ratio, (float)ratio)
         val zoomScale: Float = (float)this.getZoomHelper().getZoomDivisor(deltaTime)
         graphics.pose().pushMatrix()
         graphics.pose().translate(958.0F, 455.0F)
         graphics.pose().scale(zoomScale, zoomScale)
         graphics.pose().translate(-958.0F, -455.0F)
         this.worldRenderer.get().render(graphics, 0, 0, 1916, deltaTime)
         if (this.keepHandFov) {
            graphics.pose().popMatrix()
         }

         this.handRenderer.get().render(graphics, 0, 0, 1916, deltaTime)
         if (!this.keepHandFov) {
            graphics.pose().popMatrix()
         }

         graphics.pose().popMatrix()
         graphics.disableScissor()
         return renderHeight
      } else {
         return renderHeight
      }
   }

   public open fun close() {
      Optional.ofNullable(this.worldRenderer.getNow(null)).map({ p0: Any ->
         `$tmp0`(p0) as Unit
      })
      Optional.ofNullable(this.handRenderer.getNow(null)).map({ p0: Any ->
         `$tmp0`(p0) as Unit
      })
   }

   public companion object {
      public const val TEX_WIDTH: Int = 1916
      public const val TEX_HEIGHT: Int = 910
      public final val WORLD_TEXTURE: Identifier
      public final val HAND_TEXTURE: Identifier
   }
}
