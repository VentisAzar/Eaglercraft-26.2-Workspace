package me.fzzyhmstrs.fzzy_config.screen.decoration

import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureSet
import net.minecraft.resources.Identifier

public open class SpriteDecoration @JvmOverloads  public constructor(tex: TextureProvider, w: Int = 16, h: Int = 16) : SpriteDecorated {
   private final val tex: TextureProvider
   public open val w: Int
   public open val h: Int

   init {
      this.tex = tex
      this.w = w
      this.h = h
   }

   @JvmOverloads
   public constructor(id: Identifier, w: Int = 16, h: Int = 16) : this(TextureSet.Single(id), w, h)
   public override fun textures(): TextureProvider {
      return this.tex
   }

   @JvmOverloads
   open fun SpriteDecoration(tex: TextureProvider, w: Int) {
      this(tex, w, 0, 4, null)
   }

   @JvmOverloads
   open fun SpriteDecoration(tex: TextureProvider) {
      this(tex, 0, 0, 6, null)
   }

   @JvmOverloads
   open fun SpriteDecoration(id: Identifier, w: Int) {
      this(id, w, 0, 4, null)
   }

   @JvmOverloads
   open fun SpriteDecoration(id: Identifier) {
      this(id, 0, 0, 6, null)
   }
}
