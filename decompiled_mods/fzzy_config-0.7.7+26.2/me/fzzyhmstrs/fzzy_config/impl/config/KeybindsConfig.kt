package me.fzzyhmstrs.fzzy_config.impl.config

import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.annotations.Comment
import me.fzzyhmstrs.fzzy_config.annotations.Version
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.screen.context.ContextInput
import me.fzzyhmstrs.fzzy_config.screen.context.FzzyKeybind
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedKeybind

@Version(version = 1)
internal class KeybindsConfig : Config(Fzzy_configKt.fcId("keybinds"), null, null, null, 14) {
   @Comment("Scrolls up a 'page' in the Config GUI")
   public final var pageUp: ValidatedKeybind = ValidatedKeybind(266, ContextInput.KEYBOARD)

   @Comment("Scrolls down a 'page' in the Config GUI")
   public final var pageDown: ValidatedKeybind = ValidatedKeybind(267, ContextInput.KEYBOARD)

   @Comment("Scrolls to the top of the Config GUI")
   public final var home: ValidatedKeybind = ValidatedKeybind(268, ContextInput.KEYBOARD)

   @Comment("Scrolls to the bottom of the Config GUI")
   public final var end: ValidatedKeybind = ValidatedKeybind(269, ContextInput.KEYBOARD)

   @Comment("Copies the currently hovered or focused config setting")
   public final var copy: ValidatedKeybind = ValidatedKeybind(67, ContextInput.KEYBOARD, true, false, false)

   @Comment("Pastes the last-copied setting into a compatible new setting")
   public final var paste: ValidatedKeybind = ValidatedKeybind(86, ContextInput.KEYBOARD, true, false, false)

   @Comment("Not currently used by Fzzy Config - cuts the selected information to a copy buffer")
   public final var cut: ValidatedKeybind = ValidatedKeybind(88, ContextInput.KEYBOARD, true, false, false)

   @Comment("Focuses the Config GUI search bar")
   public final var find: ValidatedKeybind = ValidatedKeybind({ b: FzzyKeybind.Builder ->
      FzzyKeybind.Builder.keyboard$default(FzzyKeybind.Builder.keyboard$default(b, 70, true, false, false, 12, null), 292, false, false, false, 14, null)
   })

   @Comment("Saves changes made to the current Config and sends updates to the server")
   public final var save: ValidatedKeybind = ValidatedKeybind(83, ContextInput.KEYBOARD, true, false, false)

   @Comment("Undos changes made from newest to oldest change")
   public final var undo: ValidatedKeybind = ValidatedKeybind(90, ContextInput.KEYBOARD, true, false, false)

   @Comment("Opens the context menu for the currently hovered or selected element")
   public final var contextKeyboard: ValidatedKeybind = ValidatedKeybind({ b: FzzyKeybind.Builder ->
      FzzyKeybind.Builder.keyboard$default(FzzyKeybind.Builder.keyboard$default(b, 299, false, true, false, 10, null), 348, false, false, false, 14, null)
   })

   @Comment("Opens the context menu for the currently hovered or selected element")
   public final var contextMouse: ValidatedKeybind = ValidatedKeybind(1, ContextInput.MOUSE)

   @Comment("Not currently used by Fzzy Config - A universal 'Enter' keybind")
   public final var act: ValidatedKeybind = ValidatedKeybind({ b: FzzyKeybind.Builder ->
      FzzyKeybind.Builder.keyboard$default(FzzyKeybind.Builder.keyboard$default(b, 257, false, false, false, 14, null), 335, false, false, false, 14, null)
   })

   @Comment("Backs out to the previous config screen")
   public final var back: ValidatedKeybind = ValidatedKeybind(259, ContextInput.KEYBOARD)

   @Comment("Opens the 'Go-To' menu (Not used to focus the search bar)")
   public final var search: ValidatedKeybind = ValidatedKeybind(69, ContextInput.KEYBOARD, true, false, false)

   @Comment("Opens the GUI info menu")
   public final var info: ValidatedKeybind = ValidatedKeybind(290, ContextInput.KEYBOARD)

   @Comment("Fully exits all open config GUIs (and saves them as applicable)")
   public final var fullExit: ValidatedKeybind = ValidatedKeybind(256, ContextInput.KEYBOARD, false, true, false)

   public companion object {
      public final val INSTANCE: KeybindsConfig
   }
}
