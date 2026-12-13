package me.fzzyhmstrs.fzzy_config.screen.decoration

import java.util.function.Consumer
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.gui.layouts.LayoutElement

public abstract class AbstractDecorationWidget : LayoutElement, Renderable {
   private final var x: Int
   private final var y: Int

   public open fun setX(x: Int) {
      this.x = x
   }

   public open fun setY(y: Int) {
      this.y = y
   }

   public open fun getX(): Int {
      return this.x
   }

   public open fun getY(): Int {
      return this.y
   }

   public open fun getWidth(): Int {
      return 20
   }

   public open fun getHeight(): Int {
      return 20
   }

   public open fun visitWidgets(consumer: Consumer<AbstractWidget>) {
   }
}
