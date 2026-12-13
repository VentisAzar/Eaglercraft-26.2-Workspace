package me.fzzyhmstrs.fzzy_config.util

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.resources.Identifier

public object RenderUtil {
   public fun GuiGraphicsExtractor.drawTex(id: Identifier, x: Int, y: Int, width: Int, height: Int) {
      `$this$drawTex`.blitSprite(RenderPipelines.GUI_TEXTURED, id, x, y, width, height)
   }

   public fun GuiGraphicsExtractor.drawTexOverlay(id: Identifier, x: Int, y: Int, width: Int, height: Int) {
      `$this$drawTexOverlay`.blitSprite(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA, id, x, y, width, height)
   }

   public fun GuiGraphicsExtractor.drawTex(id: Identifier, x: Int, y: Int, width: Int, height: Int, color: Int) {
      `$this$drawTex`.blitSprite(RenderPipelines.GUI_TEXTURED, id, x, y, width, height, color)
   }

   public fun GuiGraphicsExtractor.drawTexOverlay(id: Identifier, x: Int, y: Int, width: Int, height: Int, color: Int) {
      `$this$drawTexOverlay`.blitSprite(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA, id, x, y, width, height, color)
   }

   public fun GuiGraphicsExtractor.drawTex(id: Identifier, x: Int, y: Int, width: Int, height: Int, alpha: Float) {
      `$this$drawTex`.blitSprite(RenderPipelines.GUI_TEXTURED, id, x, y, width, height, PortingUtils.INSTANCE.getWhite(alpha))
   }

   public fun GuiGraphicsExtractor.drawTexOverlay(id: Identifier, x: Int, y: Int, width: Int, height: Int, alpha: Float) {
      `$this$drawTexOverlay`.blitSprite(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA, id, x, y, width, height, PortingUtils.INSTANCE.getWhite(alpha))
   }

   public fun GuiGraphicsExtractor.drawNineSlice(id: Identifier, x: Int, y: Int, width: Int, height: Int) {
      this.drawTex(`$this$drawNineSlice`, id, x, y, width, height)
   }

   public fun GuiGraphicsExtractor.drawNineSliceOverlay(id: Identifier, x: Int, y: Int, width: Int, height: Int) {
      this.drawTexOverlay(`$this$drawNineSliceOverlay`, id, x, y, width, height)
   }

   public fun GuiGraphicsExtractor.drawNineSlice(id: Identifier, x: Int, y: Int, width: Int, height: Int, color: Int) {
      this.drawTex(`$this$drawNineSlice`, id, x, y, width, height, color)
   }

   public fun GuiGraphicsExtractor.drawNineSlice(id: Identifier, x: Int, y: Int, width: Int, height: Int, alpha: Float) {
      this.drawTex(`$this$drawNineSlice`, id, x, y, width, height, alpha)
   }

   public fun GuiGraphicsExtractor.drawTex(id: Identifier, x: Int, y: Int, u: Float, v: Float, width: Int, height: Int, texWidth: Int, texHeight: Int) {
      `$this$drawTex`.blit(RenderPipelines.GUI_TEXTURED, id, x, y, u, v, width, height, texWidth, texHeight)
   }

   public fun renderBlur(context: GuiGraphicsExtractor, x: Float, y: Float, delta: Float) {
   }

   public fun GuiGraphicsExtractor.drawOutline(x: Int, y: Int, width: Int, height: Int, color: Int) {
      `$this$drawOutline`.fill(x, y, x + width, y + 1, color)
      `$this$drawOutline`.fill(x, y + height - 1, x + width, y + height, color)
      `$this$drawOutline`.fill(x, y + 1, x + 1, y + height - 1, color)
      `$this$drawOutline`.fill(x + width - 1, y + 1, x + width, y + height - 1, color)
   }
}
