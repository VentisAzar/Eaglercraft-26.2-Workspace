package dev.isxander.zoomify.config.demo

import dev.isxander.yacl3.gui.image.ImageRenderer
import dev.isxander.yacl3.gui.image.ImageRendererManager
import dev.isxander.yacl3.gui.image.impl.AnimatedDynamicTextureImage
import dev.isxander.zoomify.zoom.ZoomHelper
import java.util.concurrent.CompletableFuture
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier

public abstract class ZoomDemoImageRenderer : ImageRenderer {
   public final val zoomHelper: ZoomHelper
   private final val zoomControl: ControlEmulation

   public final var keyDown: Boolean
      internal set

   public final var scrollTiers: Int
      internal set

   open fun ZoomDemoImageRenderer(zoomHelper: ZoomHelper, zoomControl: ControlEmulation) {
      this.zoomHelper = zoomHelper
      this.zoomControl = zoomControl
      this.zoomControl.setup(this)
   }

   public abstract fun render(graphics: GuiGraphicsExtractor, x: Int, y: Int, renderWidth: Int, deltaTime: Float): Int {
   }

   public open fun tick() {
      ZoomHelper.tick$default(this.zoomHelper, this.keyDown, this.scrollTiers, 0.0, 4, null)
      this.zoomControl.tick(this)
   }

   public fun pause() {
      ZoomHelper.setToZero$default(this.zoomHelper, false, false, 3, null)
      this.zoomControl.pause(this)
   }

   public companion object {
      protected fun makeWebp(id: Identifier): CompletableFuture<AnimatedDynamicTextureImage> {
         val var10000: CompletableFuture = ImageRendererManager.registerOrGetImage(id, { 
            AnimatedDynamicTextureImage.createWEBPFromTexture(`$id`)
         })
         return var10000
      }
   }
}
