package me.fzzyhmstrs.fzzy_config.screen.widget

import net.minecraft.resources.Identifier

public data class TextureSet(tex: Identifier, disabled: Identifier, highlighted: Identifier) : TextureProvider {
   private final val tex: Identifier
   private final val disabled: Identifier
   private final val highlighted: Identifier

   init {
      this.tex = tex
      this.disabled = disabled
      this.highlighted = highlighted
   }

   @Deprecated(message = "Use TextureSet.Single instead")
   public constructor(id: Identifier) : this(id, id, id)
   public override fun get(enabled: Boolean, focused: Boolean): Identifier {
      return if (enabled) (if (focused) this.highlighted else this.tex) else this.disabled
   }

   private operator fun component1(): Identifier {
      return this.tex
   }

   private operator fun component2(): Identifier {
      return this.disabled
   }

   private operator fun component3(): Identifier {
      return this.highlighted
   }

   public fun copy(tex: Identifier = this.tex, disabled: Identifier = this.disabled, highlighted: Identifier = this.highlighted): TextureSet {
      return TextureSet(tex, disabled, highlighted)
   }

   public override fun toString(): String {
      return "TextureSet(tex=${this.tex}, disabled=${this.disabled}, highlighted=${this.highlighted})"
   }

   public override fun hashCode(): Int {
      return (this.tex.hashCode() * 31 + this.disabled.hashCode()) * 31 + this.highlighted.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label34@
      if (this === other) {
         return true
      } else {
         return other is TextureSet
            && this.tex == (other as TextureSet).tex
            && this.disabled == (other as TextureSet).disabled
            && this.highlighted == (other as TextureSet).highlighted
         }
   }

   public data class Dual(tex: Identifier, highlighted: Identifier) : TextureProvider {
      private final val tex: Identifier
      private final val highlighted: Identifier

      init {
         this.tex = tex
         this.highlighted = highlighted
      }

      public override fun get(enabled: Boolean, focused: Boolean): Identifier {
         return if (focused) this.highlighted else this.tex
      }

      private operator fun component1(): Identifier {
         return this.tex
      }

      private operator fun component2(): Identifier {
         return this.highlighted
      }

      public fun copy(tex: Identifier = this.tex, highlighted: Identifier = this.highlighted): me.fzzyhmstrs.fzzy_config.screen.widget.TextureSet.Dual {
         return TextureSet.Dual(tex, highlighted)
      }

      public override fun toString(): String {
         return "Dual(tex=${this.tex}, highlighted=${this.highlighted})"
      }

      public override fun hashCode(): Int {
         return this.tex.hashCode() * 31 + this.highlighted.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is TextureSet.Dual && this.tex == (other as TextureSet.Dual).tex && this.highlighted == (other as TextureSet.Dual).highlighted
         }
      }
   }

   public data class Quad(tex: Identifier, disabled: Identifier, highlighted: Identifier, disabledHighlighted: Identifier) : TextureProvider {
      private final val tex: Identifier
      private final val disabled: Identifier
      private final val highlighted: Identifier
      private final val disabledHighlighted: Identifier

      init {
         this.tex = tex
         this.disabled = disabled
         this.highlighted = highlighted
         this.disabledHighlighted = disabledHighlighted
      }

      public override fun get(enabled: Boolean, focused: Boolean): Identifier {
         return if (enabled) (if (focused) this.highlighted else this.tex) else (if (focused) this.disabledHighlighted else this.disabled)
      }

      private operator fun component1(): Identifier {
         return this.tex
      }

      private operator fun component2(): Identifier {
         return this.disabled
      }

      private operator fun component3(): Identifier {
         return this.highlighted
      }

      private operator fun component4(): Identifier {
         return this.disabledHighlighted
      }

      public fun copy(
         tex: Identifier = this.tex,
         disabled: Identifier = this.disabled,
         highlighted: Identifier = this.highlighted,
         disabledHighlighted: Identifier = this.disabledHighlighted
      ): me.fzzyhmstrs.fzzy_config.screen.widget.TextureSet.Quad {
         return TextureSet.Quad(tex, disabled, highlighted, disabledHighlighted)
      }

      public override fun toString(): String {
         return "Quad(tex=${this.tex}, disabled=${this.disabled}, highlighted=${this.highlighted}, disabledHighlighted=${this.disabledHighlighted})"
      }

      public override fun hashCode(): Int {
         return ((this.tex.hashCode() * 31 + this.disabled.hashCode()) * 31 + this.highlighted.hashCode()) * 31 + this.disabledHighlighted.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label40@
         if (this === other) {
            return true
         } else {
            return other is TextureSet.Quad
               && this.tex == (other as TextureSet.Quad).tex
               && this.disabled == (other as TextureSet.Quad).disabled
               && this.highlighted == (other as TextureSet.Quad).highlighted
               && this.disabledHighlighted == (other as TextureSet.Quad).disabledHighlighted
            }
      }
   }

   public data class Single(tex: Identifier) : TextureProvider {
      private final val tex: Identifier

      init {
         this.tex = tex
      }

      public override fun get(enabled: Boolean, focused: Boolean): Identifier {
         return this.tex
      }

      private operator fun component1(): Identifier {
         return this.tex
      }

      public fun copy(tex: Identifier = this.tex): me.fzzyhmstrs.fzzy_config.screen.widget.TextureSet.Single {
         return TextureSet.Single(tex)
      }

      public override fun toString(): String {
         return "Single(tex=${this.tex})"
      }

      public override fun hashCode(): Int {
         return this.tex.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label22@
         if (this === other) {
            return true
         } else {
            return other is TextureSet.Single && this.tex == (other as TextureSet.Single).tex
         }
      }
   }
}
