package me.fzzyhmstrs.fzzy_config.screen.decoration

import net.minecraft.client.gui.GuiGraphicsExtractor

public class DecorationWidget @JvmOverloads  public constructor(decoration: Decorated? = null, offsetX: Int = 0, offsetY: Int = 0) : AbstractDecorationWidget {
   private final var decoration: Decorated?
   private final var offsetX: Int
   private final var offsetY: Int

   init {
      this.decoration = decoration
      this.offsetX = offsetX
      this.offsetY = offsetY
   }

   public override fun getWidth(): Int {
      return if (this.decoration == null) 0 else 20
   }

   public override fun getHeight(): Int {
      return if (this.decoration == null) 0 else 20
   }

   public open fun extractRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      if (this.decoration != null) {
         this.decoration.renderDecoration(context, this.getX() + this.offsetX, this.getY() + this.offsetY, delta, true, false)
      }
   }

   @JvmOverloads
   public fun setDeco(newDecoration: Decorated, newOffsetX: Int = this.offsetX, newOffsetY: Int = this.offsetY) {
      this.decoration = newDecoration
      this.offsetX = newOffsetX
      this.offsetY = newOffsetY
   }

   @JvmOverloads
   fun DecorationWidget(decoration: Decorated?, offsetX: Int) {
      this(decoration, offsetX, 0, 4, null)
   }

   @JvmOverloads
   fun DecorationWidget(decoration: Decorated?) {
      this(decoration, 0, 0, 6, null)
   }

   @JvmOverloads
   fun DecorationWidget() {
      this(null, 0, 0, 7, null)
   }

   @JvmOverloads
   fun setDeco(newDecoration: Decorated, newOffsetX: Int) {
      setDeco$default(this, newDecoration, newOffsetX, 0, 4, null)
   }

   @JvmOverloads
   fun setDeco(newDecoration: Decorated) {
      setDeco$default(this, newDecoration, 0, 0, 6, null)
   }
}
