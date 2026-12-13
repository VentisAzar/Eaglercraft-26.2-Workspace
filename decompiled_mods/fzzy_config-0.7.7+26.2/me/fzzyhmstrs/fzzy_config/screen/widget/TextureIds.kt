package me.fzzyhmstrs.fzzy_config.screen.widget

import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.util.FcText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier

public object TextureIds {
   public final val DASHED: Identifier = Fzzy_configKt.fcId("widget/dashed")
   public final val ENTRY_OK: Identifier = Fzzy_configKt.fcId("widget/entry_ok")
   public final val ENTRY_OK_DISABLED: Identifier = Fzzy_configKt.fcId("widget/entry_ok_disabled")
   public final val ENTRY_NO: Identifier = Fzzy_configKt.fcId("widget/entry_no")
   public final val ENTRY_NO_DISABLED: Identifier = Fzzy_configKt.fcId("widget/entry_no_disabled")
   public final val ENTRY_ERROR: Identifier = Fzzy_configKt.fcId("widget/entry_error")
   public final val ENTRY_ONGOING: Identifier = Fzzy_configKt.fcId("widget/entry_ongoing")
   public final val DELETE: Identifier = Fzzy_configKt.fcId("widget/action/delete")
   public final val DELETE_INACTIVE: Identifier = Fzzy_configKt.fcId("widget/action/delete_inactive")
   public final val DELETE_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/action/delete_highlighted")
   public final val DELETE_LANG: MutableComponent = FcText.INSTANCE.translate("fc.button.delete")
   public final val ADD: Identifier = Fzzy_configKt.fcId("widget/action/add")
   public final val ADD_INACTIVE: Identifier = Fzzy_configKt.fcId("widget/action/add_inactive")
   public final val ADD_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/action/add_highlighted")
   public final val ADD_LANG: MutableComponent = FcText.INSTANCE.translate("fc.button.add")
   public final val GOTO: Identifier = Fzzy_configKt.fcId("widget/action/goto")
   public final val GOTO_INACTIVE: Identifier = Fzzy_configKt.fcId("widget/action/goto_inactive")
   public final val GOTO_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/action/goto_highlighted")
   public final val GOTO_SET: TextureSet = TextureSet(GOTO, GOTO_INACTIVE, GOTO_HIGHLIGHTED)
   public final val GOTO_LANG: MutableComponent = FcText.INSTANCE.translate("fc.button.goto")
   public final val INFO: Identifier = Fzzy_configKt.fcId("widget/action/info")
   public final val INFO_INACTIVE: Identifier = Fzzy_configKt.fcId("widget/action/info_inactive")
   public final val INFO_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/action/info_highlighted")
   public final val INFO_SET: TextureSet = TextureSet(INFO, INFO_INACTIVE, INFO_HIGHLIGHTED)
   public final val INFO_LANG: MutableComponent = FcText.INSTANCE.translate("fc.button.info")
   public final val RESTORE: Identifier = Fzzy_configKt.fcId("widget/action/restore")
   public final val RESTORE_INACTIVE: Identifier = Fzzy_configKt.fcId("widget/action/restore_inactive")
   public final val RESTORE_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/action/restore_highlighted")
   public final val RESTORE_SET: TextureSet = TextureSet(RESTORE, RESTORE_INACTIVE, RESTORE_HIGHLIGHTED)
   public final val RESTORE_LANG: MutableComponent = FcText.INSTANCE.translate("fc.button.restore")
   public final val CONFIG: Identifier = Fzzy_configKt.fcId("widget/action/config")
   public final val CONFIG_INACTIVE: Identifier = Fzzy_configKt.fcId("widget/action/config_inactive")
   public final val CONFIG_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/action/config_highlighted")
   public final val CONFIG_LANG: MutableComponent = FcText.INSTANCE.translate("fc.button.config")
   public final val CONFIG_INACTIVE_LANG: MutableComponent = FcText.INSTANCE.translate("fc.button.config_inactive")
   public final val GROUP_EXPAND: Identifier = Fzzy_configKt.fcId("widget/action/group_expand")
   public final val GROUP_EXPAND_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/action/group_expand_highlighted")
   public final val GROUP_COLLAPSE: Identifier = Fzzy_configKt.fcId("widget/action/group_collapse")
   public final val GROUP_COLLAPSE_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/action/group_collapse_highlighted")
   public final val DECO_MAP: Identifier = Fzzy_configKt.fcId("widget/decoration/map")
   public final val DECO_LIST: Identifier = Fzzy_configKt.fcId("widget/decoration/list")
   public final val DECO_CHOICE_LIST: Identifier = Fzzy_configKt.fcId("widget/decoration/choice_list")
   public final val DECO_OBJECT: Identifier = Fzzy_configKt.fcId("widget/decoration/object")
   public final val DECO_FRAME: Identifier = Fzzy_configKt.fcId("widget/decoration/frame")
   public final val DECO_INGREDIENT: Identifier = Fzzy_configKt.fcId("widget/decoration/ingredient")
   public final val DECO_OPEN_SCREEN: Identifier = Fzzy_configKt.fcId("widget/decoration/open_screen")
   public final val DECO_TAG: Identifier = Fzzy_configKt.fcId("widget/decoration/tag")
   public final val DECO_LOCKED: Identifier = Fzzy_configKt.fcId("widget/decoration/locked")
   public final val DECO_LINK: Identifier = Fzzy_configKt.fcId("widget/decoration/link")
   public final val DECO_ALERT: Identifier = Fzzy_configKt.fcId("widget/decoration/alert")
   public final val DECO_QUESTION: Identifier = Fzzy_configKt.fcId("widget/decoration/question")
   public final val DECO_BOOK: Identifier = Fzzy_configKt.fcId("widget/decoration/book")
   public final val DECO_FOLDER: Identifier = Fzzy_configKt.fcId("widget/decoration/folder")
   public final val DECO_COMMAND: Identifier = Fzzy_configKt.fcId("widget/decoration/command")
   public final val DECO_BUTTON_CLICK: Identifier = Fzzy_configKt.fcId("widget/decoration/mouse")
   public final val LIST_LANG: MutableComponent = FcText.INSTANCE.translate("fc.validated_field.list")
   public final val SET_LANG: MutableComponent = FcText.INSTANCE.translate("fc.validated_field.set")
   public final val MAP_LANG: MutableComponent = FcText.INSTANCE.translate("fc.validated_field.map")
   public final val MAP_ARROW: MutableComponent = FcText.INSTANCE.lit(">")
   public final val CONTEXT_COPY: TextureProvider =
      TextureSet(Fzzy_configKt.fcId("widget/context/copy"), Fzzy_configKt.fcId("widget/context/copy_disabled"), Fzzy_configKt.fcId("widget/context/copy")) as TextureProvider
      public final val CONTEXT_PASTE: TextureProvider =
      TextureSet(Fzzy_configKt.fcId("widget/context/paste"), Fzzy_configKt.fcId("widget/context/paste_disabled"), Fzzy_configKt.fcId("widget/context/paste")) as TextureProvider
      public final val CONTEXT_FORWARD: TextureProvider =
      TextureSet(
         Fzzy_configKt.fcId("widget/context/forward"), Fzzy_configKt.fcId("widget/context/forward_disabled"), Fzzy_configKt.fcId("widget/context/forward")
      ) as TextureProvider
      public final val CONTEXT_REVERT: TextureProvider =
      TextureSet(Fzzy_configKt.fcId("widget/context/revert"), Fzzy_configKt.fcId("widget/context/revert_disabled"), Fzzy_configKt.fcId("widget/context/revert")) as TextureProvider
      public final val CONTEXT_RESTORE: TextureProvider =
      TextureSet(
         Fzzy_configKt.fcId("widget/context/restore"), Fzzy_configKt.fcId("widget/context/restore_disabled"), Fzzy_configKt.fcId("widget/context/restore")
      ) as TextureProvider
      public final val CONTEXT_SAVE: TextureProvider =
      TextureSet(Fzzy_configKt.fcId("widget/context/save"), Fzzy_configKt.fcId("widget/context/save_disabled"), Fzzy_configKt.fcId("widget/context/save")) as TextureProvider
      public final val CONTEXT_FIND: TextureProvider =
      TextureSet(Fzzy_configKt.fcId("widget/context/find"), Fzzy_configKt.fcId("widget/context/find_disabled"), Fzzy_configKt.fcId("widget/context/find")) as TextureProvider
      public final val INCREMENT_UP: Identifier = Fzzy_configKt.fcId("widget/scroll/increment_up")
   public final val INCREMENT_UP_DISABLED: Identifier = Fzzy_configKt.fcId("widget/scroll/increment_up_disabled")
   public final val INCREMENT_UP_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/scroll/increment_up_highlighted")
   public final val INCREMENT_DOWN: Identifier = Fzzy_configKt.fcId("widget/scroll/increment_down")
   public final val INCREMENT_DOWN_DISABLED: Identifier = Fzzy_configKt.fcId("widget/scroll/increment_down_disabled")
   public final val INCREMENT_DOWN_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/scroll/increment_down_highlighted")
   public final val KEYBIND_ADD: Identifier = Fzzy_configKt.fcId("widget/validation/keybind/keybind_add")
   public final val KEYBIND_ADD_DISABLED: Identifier = Fzzy_configKt.fcId("widget/validation/keybind/keybind_add_disabled")
   public final val KEYBIND_ADD_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/validation/keybind/keybind_add_highlighted")
   public final val KEYBIND_ADD_LANG: MutableComponent = FcText.INSTANCE.translate("fc.button.compound")
   public final val KEYBIND_CLEAR: Identifier = Fzzy_configKt.fcId("widget/validation/keybind/keybind_clear")
   public final val KEYBIND_CLEAR_DISABLED: Identifier = Fzzy_configKt.fcId("widget/validation/keybind/keybind_clear_disabled")
   public final val KEYBIND_CLEAR_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/validation/keybind/keybind_clear_highlighted")
   public final val KEYBIND_CLEAR_LANG: MutableComponent = FcText.INSTANCE.translate("fc.button.clear")
   public final val MENU_CLEAR_LANG: MutableComponent = FcText.INSTANCE.translate("fc.search.clear")
   public final val MENU: Identifier = Fzzy_configKt.fcId("widget/menu/menu")
   public final val MENU_DISABLED: Identifier = Fzzy_configKt.fcId("widget/menu/menu_disabled")
   public final val MENU_HIGHLIGHTED: Identifier = Fzzy_configKt.fcId("widget/menu/menu_highlighted")
   public final val MENU_LANG: MutableComponent = FcText.INSTANCE.translate("fc.search.title")
}
