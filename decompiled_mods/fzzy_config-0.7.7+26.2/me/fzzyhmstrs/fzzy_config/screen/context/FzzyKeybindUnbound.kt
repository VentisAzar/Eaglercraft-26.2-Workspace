package me.fzzyhmstrs.fzzy_config.screen.context

import me.fzzyhmstrs.fzzy_config.util.FcText
import net.minecraft.network.chat.MutableComponent

public data object FzzyKeybindUnbound : FzzyKeybind {
   public override fun relevant(inputCode: Int, ctrl: Boolean, shift: Boolean, alt: Boolean): Boolean {
      return false
   }

   public override fun keybind(): MutableComponent {
      return FcText.INSTANCE.translatable("key.keyboard.unknown")
   }

   public override fun clone(): FzzyKeybind {
      return this
   }

   public override fun containedKeybinds(): List<FzzyKeybind> {
      return CollectionsKt.emptyList()
   }

   public override fun compoundWith(other: FzzyKeybind): FzzyKeybind {
      return other
   }

   public override fun toString(): String {
      return "FzzyKeybindUnbound"
   }

   public override fun hashCode(): Int {
      return -314253409
   }

   public override operator fun equals(other: Any?): Boolean {
      return this === other || other is FzzyKeybindUnbound
   }
}
