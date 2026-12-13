package me.fzzyhmstrs.fzzy_config.screen.widget.internal

import java.util.function.Consumer
import me.fzzyhmstrs.fzzy_config.screen.widget.Scalable
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.resources.Identifier

internal class DividerWidget(width: Int) : LayoutElement, Renderable, Scalable {
   private final var xx: Int
   private final var yy: Int
   private final var ww: Int
   private final var hh: Int

   init {
      this.ww = width
      this.hh = 1
   }

   public open fun setX(x: Int) {
      this.xx = x
   }

   public open fun getX(): Int {
      return this.xx
   }

   public open fun setY(y: Int) {
      this.yy = y
   }

   public open fun getY(): Int {
      return this.yy
   }

   public open fun getWidth(): Int {
      return this.ww
   }

   public override fun setWidth(width: Int) {
      this.ww = width
   }

   public open fun getHeight(): Int {
      return this.hh
   }

   public override fun setHeight(height: Int) {
      this.hh = height
   }

   public open fun visitWidgets(consumer: Consumer<AbstractWidget>) {
   }

   public open fun extractRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      RenderUtil.INSTANCE.drawNineSlice(context, DIVIDER, this.xx, this.yy - 3, this.ww, this.hh + 6)
   }

   public companion object {
      private final val DIVIDER: Identifier
   }
}
