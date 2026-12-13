package me.fzzyhmstrs.fzzy_config.screen.decoration

import net.minecraft.client.gui.GuiGraphicsExtractor

@FunctionalInterface
public fun interface Decorated {
   public abstract fun renderDecoration(context: GuiGraphicsExtractor, x: Int, y: Int, delta: Float, enabled: Boolean, selected: Boolean) {
   }

   public class DecoratedOffset(decorated: Decorated, offsetX: Int = 0, offsetY: Int) {
      public final val decorated: Decorated
      public final val offsetX: Int
      public final val offsetY: Int

      init {
         this.decorated = decorated
         this.offsetX = offsetX
         this.offsetY = offsetY
      }
   }
}
