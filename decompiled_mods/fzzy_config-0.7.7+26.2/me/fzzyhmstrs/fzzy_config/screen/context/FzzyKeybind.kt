package me.fzzyhmstrs.fzzy_config.screen.context

import java.util.ArrayList
import net.minecraft.network.chat.MutableComponent

public sealed interface FzzyKeybind : ContextType.Relevant {
   public abstract override fun relevant(inputCode: Int, ctrl: Boolean, shift: Boolean, alt: Boolean): Boolean {
   }

   public abstract fun keybind(): MutableComponent {
   }

   public abstract fun clone(): FzzyKeybind {
   }

   public open fun containedKeybinds(): List<FzzyKeybind> {
      return CollectionsKt.listOf(this)
   }

   public open fun compoundWith(other: FzzyKeybind): FzzyKeybind {
      val list: java.util.List = CollectionsKt.plus(this.containedKeybinds(), other.containedKeybinds())
var var10000: FzzyKeybind
      when (list.size()) {
         0 -> var10000 = FzzyKeybindUnbound.INSTANCE
         1 -> var10000 = list.get(0) as FzzyKeybind
         else -> var10000 = FzzyKeybindCompound(list)
      }

      return var10000
   }

   public class Builder {
      private final val keybinds: MutableList<FzzyKeybind> = ArrayList() as java.util.List

      @JvmOverloads
      public fun keyboard(keyCode: Int, ctrl: Boolean = false, shift: Boolean = false, alt: Boolean = false): me.fzzyhmstrs.fzzy_config.screen.context.FzzyKeybind.Builder {
         this.keybinds.add(FzzyKeybindSimple(keyCode, ContextInput.KEYBOARD, ctrl, shift, alt))
         return this
      }

      @JvmOverloads
      public fun mouse(button: Int, ctrl: Boolean = false, shift: Boolean = false, alt: Boolean = false): me.fzzyhmstrs.fzzy_config.screen.context.FzzyKeybind.Builder {
         this.keybinds.add(FzzyKeybindSimple(button, ContextInput.MOUSE, ctrl, shift, alt))
         return this
      }

      public fun build(): FzzyKeybind {
         var var10000: FzzyKeybind
         when (this.keybinds.size()) {
            0 -> var10000 = FzzyKeybindUnbound.INSTANCE
            1 -> var10000 = this.keybinds.get(0)
            else -> var10000 = FzzyKeybindCompound(this.keybinds)
         }

         return var10000
      }

      @JvmOverloads
      fun keyboard(keyCode: Int, ctrl: Boolean, shift: Boolean): FzzyKeybind.Builder {
         keyboard$default(this, keyCode, ctrl, shift, false, 8, null)
      }

      @JvmOverloads
      fun keyboard(keyCode: Int, ctrl: Boolean): FzzyKeybind.Builder {
         keyboard$default(this, keyCode, ctrl, false, false, 12, null)
      }

      @JvmOverloads
      fun keyboard(keyCode: Int): FzzyKeybind.Builder {
         keyboard$default(this, keyCode, false, false, false, 14, null)
      }

      @JvmOverloads
      fun mouse(button: Int, ctrl: Boolean, shift: Boolean): FzzyKeybind.Builder {
         mouse$default(this, button, ctrl, shift, false, 8, null)
      }

      @JvmOverloads
      fun mouse(button: Int, ctrl: Boolean): FzzyKeybind.Builder {
         mouse$default(this, button, ctrl, false, false, 12, null)
      }

      @JvmOverloads
      fun mouse(button: Int): FzzyKeybind.Builder {
         mouse$default(this, button, false, false, false, 14, null)
      }
   }
}
