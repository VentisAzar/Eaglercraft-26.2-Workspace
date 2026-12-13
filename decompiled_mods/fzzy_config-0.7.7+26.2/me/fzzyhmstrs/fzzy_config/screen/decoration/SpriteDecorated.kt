package me.fzzyhmstrs.fzzy_config.screen.decoration

import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import net.minecraft.client.gui.GuiGraphicsExtractor

public interface SpriteDecorated : Decorated {
   public abstract fun textures(): TextureProvider {
   }

   public open val w: Int
      public open get() {
         return 16
      }


   public open val h: Int
      public open get() {
         return 16
      }


   public override fun renderDecoration(context: GuiGraphicsExtractor, x: Int, y: Int, delta: Float, enabled: Boolean, selected: Boolean) {
      RenderUtil.INSTANCE.drawTex(context, this.textures().get(enabled, selected), x, y, this.w, this.h)
   }
}
