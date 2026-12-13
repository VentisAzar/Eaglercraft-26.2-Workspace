package dev.isxander.zoomify.config.demo

import dev.isxander.yacl3.gui.image.impl.AnimatedDynamicTextureImage
import dev.isxander.zoomify.zoom.ZoomHelper
import java.util.Optional
import java.util.concurrent.CompletableFuture
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier

public class ThirdPersonDemo(zoomHelper: ZoomHelper, zoomControl: ControlEmulation) : ZoomDemoImageRenderer(zoomHelper, zoomControl) {
   private final val thirdPersonViewRenderer: CompletableFuture<AnimatedDynamicTextureImage>
   private final val hudRenderer: CompletableFuture<AnimatedDynamicTextureImage>

   public final var renderHud: Boolean
      internal set

   init {
      this.thirdPersonViewRenderer = ZoomDemoImageRenderer.makeWebp(PLAYER_VIEW)
      this.hudRenderer = ZoomDemoImageRenderer.makeWebp(HUD_TEXTURE)
      this.renderHud = true
   }

   public override fun render(graphics: GuiGraphicsExtractor, x: Int, y: Int, renderWidth: Int, deltaTime: Float): Int {
      val ratio: Double = renderWidth / 1915.0
      val renderHeight: Int = (int)(910 * (renderWidth / 1915.0))
      if (this.thirdPersonViewRenderer.isDone() && this.hudRenderer.isDone()) {
         graphics.enableScissor(x, y, x + renderWidth, y + renderHeight)
         graphics.pose().pushMatrix()
         graphics.pose().translate((float)x, (float)y)
         graphics.pose().scale((float)ratio, (float)ratio)
         val zoomScale: Float = (float)this.getZoomHelper().getZoomDivisor(deltaTime)
         graphics.pose().pushMatrix()
         graphics.pose().translate(958.0F, 455.0F)
         graphics.pose().scale(zoomScale, zoomScale)
         graphics.pose().translate(-958.0F, -455.0F)
         this.thirdPersonViewRenderer.get().render(graphics, 0, 0, 1915, deltaTime)
         graphics.pose().popMatrix()
         if (this.renderHud) {
            this.hudRenderer.get().render(graphics, 0, 0, 1915, deltaTime)
         }

         graphics.pose().popMatrix()
         graphics.disableScissor()
         return renderHeight
      } else {
         return renderHeight
      }
   }

   public open fun close() {
      Optional.ofNullable(this.thirdPersonViewRenderer.getNow(null)).map({ p0: Any ->
         `$tmp0`(p0) as Unit
      })
      Optional.ofNullable(this.hudRenderer.getNow(null)).map({ p0: Any ->
         `$tmp0`(p0) as Unit
      })
   }

   public companion object {
      public const val TEX_WIDTH: Int = 1915
      public const val TEX_HEIGHT: Int = 910
      public final val PLAYER_VIEW: Identifier
      public final val HUD_TEXTURE: Identifier
   }
}
