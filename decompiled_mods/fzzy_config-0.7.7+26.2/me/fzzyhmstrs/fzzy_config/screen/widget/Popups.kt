package me.fzzyhmstrs.fzzy_config.screen.widget

import com.mojang.brigadier.suggestion.SuggestionsBuilder
import java.net.URI
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.Locale
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.function.BiFunction
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.Ref.ObjectRef
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryWidget
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.impl.config.KeybindsConfig
import me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig
import me.fzzyhmstrs.fzzy_config.networking.NetworkEventsClient
import me.fzzyhmstrs.fzzy_config.screen.context.ContextAction
import me.fzzyhmstrs.fzzy_config.screen.context.ContextActionWidget
import me.fzzyhmstrs.fzzy_config.screen.context.ContextInput
import me.fzzyhmstrs.fzzy_config.screen.context.ContextResultBuilder
import me.fzzyhmstrs.fzzy_config.screen.context.ContextType
import me.fzzyhmstrs.fzzy_config.screen.context.Position
import me.fzzyhmstrs.fzzy_config.screen.entry.InfoKeybindEntry
import me.fzzyhmstrs.fzzy_config.screen.entry.SearchMenuEntry
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.Ref
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.components.MultiLineTextWidget
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.multiplayer.PlayerInfo
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.ClickEvent.OpenUrl
import net.minecraft.network.chat.HoverEvent.ShowText

@SourceDebugExtension(["SMAP\nPopups.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Popups.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/Popups\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,269:1\n1220#2,2:270\n1249#2,4:272\n777#2:276\n873#2,2:277\n1#3:279\n*S KotlinDebug\n*F\n+ 1 Popups.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/Popups\n*L\n126#1:270,2\n126#1:272,4\n150#1:276\n150#1:277,2\n*E\n"])
public object Popups {
   @JvmOverloads
   public fun openContextMenuPopup(builder: ContextResultBuilder, immediate: Boolean = false) {
      val positionContext: Position = builder.position()
      val closeAction: Ref = Ref(null)
      val popup: PopupWidget.Builder = PopupWidget.Builder(FcText.INSTANCE.translate("fc.config.right_click") as Component, 2, 2)
         .positionX(
            PopupWidget.Builder.Positioners.absScreen(if (positionContext.contextInput === ContextInput.KEYBOARD) positionContext.x else positionContext.mX)
         )
         .positionY(
            PopupWidget.Builder.Positioners.absScreen(if (positionContext.contextInput === ContextInput.KEYBOARD) positionContext.y else positionContext.mY)
         )
         .background(Fzzy_configKt.fcId("widget/popup/background_right_click"))
         .noBlur()
         .closeAndPassOnClick()
         .onClick({ var0: Double, var2: Double, over: Boolean, button: Int ->
            if (ContextType.Companion.CONTEXT_MOUSE.relevant(button, false, false, false) && !over)
               PopupWidget.ClickResult.PASS
               else
               PopupWidget.ClickResult.USE
            })
         .afterClose({ 
            val var10000: Runnable = `$closeAction`.get() as Runnable
            if (var10000 != null) {
               var10000.run()
            }
         })

      for (var7 in builder.build().entrySet()) {
         val group: java.lang.String = var7.getKey() as java.lang.String
         val actions: java.util.Map = var7.getValue() as java.util.Map
         if (!actions.isEmpty()) {
            PopupWidget.Builder.addDivider$default(popup, null, 1, null)

            for (var11 in actions.entrySet()) {
               val type: ContextType = var11.getKey() as ContextType
               val action: ContextAction = var11.getValue() as ContextAction
               popup.add(
                  "$group_$type",
                  ContextActionWidget(action, closeAction, positionContext, ContextActionWidget.Companion.getNeededWidth(action)) as LayoutElement,
                  LayoutWidget.Position.Impl.BELOW,
                  LayoutWidget.Position.Impl.ALIGN_LEFT
               )
            }
         }
      }

      if (immediate) {
         PopupWidget.Api.pushImmediate$default(PopupWidget.Api, popup.build(), null, null, 6, null)
      } else {
         PopupWidget.Api.push$default(PopupWidget.Api, popup.build(), null, null, 6, null)
      }
   }

   internal fun openConfirmPopup(b: Position, desc: Component, restore: Runnable) {
      val var10000: Minecraft = Minecraft.getInstance()
      val confirmText: MutableComponent = FcText.INSTANCE.translate("fc.button.restore.confirm")
      val confirmTextWidth: Int = Math.max(50, var10000.font.width(confirmText as FormattedText) + 8)
      val cancelText: MutableComponent = FcText.INSTANCE.translate("fc.button.cancel")
      val buttonWidth: Int = Math.max(confirmTextWidth, Math.max(50, var10000.font.width(cancelText as FormattedText) + 8))
      val rX: Int = if (b.contextInput === ContextInput.KEYBOARD) b.x else b.mX
      val rY: Int = if (b.contextInput === ContextInput.KEYBOARD) b.y else b.mY
      val var16: PopupWidget.Builder = PopupWidget.Builder.addDivider$default(
         PopupWidget.Builder(FcText.INSTANCE.translate("fc.button.restore") as Component, 0, 0, 6, null), null, 1, null
      )
      val var10002: MultiLineTextWidget = MultiLineTextWidget(desc, Minecraft.getInstance().font).setCentered(true).setMaxWidth(buttonWidth + 4 + buttonWidth)
      PopupWidget.Api.push$default(
         PopupWidget.Api,
         var16.add("confirm_text", var10002 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_CENTER)
            .add("confirm_button", CustomButtonWidget.Companion.builder(confirmText as Component, { it: CustomButtonWidget ->
               `$restore`.run()
               PopupWidget.Api.pop()
            }).size(buttonWidth, 20).build() as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT)
            .add("cancel_button", CustomButtonWidget.Companion.builder(cancelText as Component, { it: CustomButtonWidget ->
               PopupWidget.Api.pop()
            }).size(buttonWidth, 20).build() as LayoutElement, "confirm_text", LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_RIGHT)
            .positionX(PopupWidget.Builder.Positioners.popupContext({ w: Int ->
               `$rX` + `$b`.width / 2 - w / 2
            }))
            .positionY(PopupWidget.Builder.Positioners.popupContext({ h: Int ->
               `$rY` - h + 28
            }))
            .width(buttonWidth + 4 + buttonWidth + 16)
            .build(),
         null,
         null,
         6,
         null
      )
   }

   internal fun openEntryForwardingPopup(field: ValidatedField<*>) {
      val var10000: Minecraft = Minecraft.getInstance()
      if (var10000.player != null && var10000.player.connection != null) {
         val var27: java.util.Collection = var10000.player.connection.getOnlinePlayers()
         if (var27 != null) {
            val cancelText: java.lang.Iterable = var27
            val `destination$iv$iv`: java.util.Map = LinkedHashMap(
               RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var27, 10)), 16)
            )

            for (`element$iv$iv` in cancelText) {
               `destination$iv$iv`.put((`element$iv$iv` as PlayerInfo).getProfile().name(), `element$iv$iv`)
            }

            val validator: EntryValidator = (EntryValidator.AbstractBuilder.both$default(EntryValidator.Builder(), { s: java.lang.String ->
               `$playerEntries`.containsKey(s)
            }, null, 2, null) as EntryValidator.Builder).buildValidator()
            val player: ObjectRef = ObjectRef()
            player.element = ""
            val forwardText: MutableComponent = FcText.INSTANCE.translate("fc.button.forward.confirm")
            val forwardTextWidth: Int = Math.max(50, var10000.font.width(forwardText as FormattedText) + 8)
            val var19: MutableComponent = FcText.INSTANCE.translate("fc.button.cancel")
            val var21: Int = Math.max(forwardTextWidth, Math.max(50, var10000.font.width(var19 as FormattedText) + 8))
            val var28: PopupWidget.Builder = PopupWidget.Builder.addDivider$default(
               PopupWidget.Builder(FcText.INSTANCE.translate("fc.button.forward") as Component, 0, 0, 6, null), null, 1, null
            )
            val var10002: MultiLineTextWidget = MultiLineTextWidget(
                  FcText.INSTANCE.translate("fc.button.forward.active") as Component, Minecraft.getInstance().font
               )
               .setCentered(true)
               .setMaxWidth(var21 + 4 + var21)
               PopupWidget.Api.push$default(
               PopupWidget.Api,
               var28.add("desc", var10002 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_CENTER)
                  .add("player_finder", SuggestionBackedTextFieldWidget(110, 20, { 
                     `$player`.element as java.lang.String
                  }, ChoiceValidator.Companion.any(), validator, { s: java.lang.String ->
                     `$player`.element = s
                  }, { s: java.lang.String, cursor: Int, choiceValidator: ChoiceValidator ->
                     val var6: java.lang.Iterable = `$playerEntries`.keySet()
                     val `destination$iv$iv`: java.util.Collection = ArrayList()

                     for (`element$iv$iv` in var6) {
                        val it: java.lang.String = `element$iv$iv` as java.lang.String
                        if (choiceValidator.validateEntry(it, EntryValidator.ValidationType.STRONG).isValid()) {
                           `destination$iv$iv`.add(`element$iv$iv`)
                        }
                     }

                     val var10000: java.lang.Iterable = `destination$iv$iv` as java.util.List
                     val var10001: java.lang.String = s.substring(0, cursor)
                     val var10003: Locale = Locale.ROOT
                     val var19: java.lang.String = var10001.toLowerCase(var10003)
                     val var18: CompletableFuture = SharedSuggestionProvider.suggest(var10000, SuggestionsBuilder(var10001, var19, 0))
                     var18
                  }) as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT)
                  .add("forward_button", CustomButtonWidget.Companion.builder(forwardText as Component, { it: CustomButtonWidget ->
                     INSTANCE.forwardUpdate(`$field`, `$playerEntries`.get(`$player`.element) as PlayerInfo)
                     PopupWidget.Api.pop()
                  }).size(var21, 20).activeSupplier({ 
                     `$playerEntries`.containsKey(`$player`.element)
                  }).build() as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT)
                  .add(
                     "cancel_button",
                     CustomButtonWidget.Companion.builder(var19 as Component, { it: CustomButtonWidget ->
                        PopupWidget.Api.pop()
                     }).size(var21, 20).build() as LayoutElement,
                     "forward_button",
                     LayoutWidget.Position.Impl.ALIGN_RIGHT,
                     LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
                  )
                  .build(),
               null,
               null,
               6,
               null
            )
            return
         }
      }
   }

   private fun forwardUpdate(field: ValidatedField<*>, playerListEntry: PlayerInfo?) {
      if (playerListEntry != null) {
         val update: java.lang.String = ValidationResult.log$default(
               ConfigApiImpl.serializeEntry$fzzy_config$default(ConfigApiImpl.INSTANCE, field, (byte)0, 2, null), null, 1, null
            )
            .get() as java.lang.String
         val id: UUID = playerListEntry.getProfile().id()
         val key: java.lang.String = field.getEntryKey()
         val summary: java.lang.String = java.lang.String.valueOf(field.get())
         val var10000: NetworkEventsClient = NetworkEventsClient.INSTANCE
         var10000.forwardSetting(update, id, key, summary)
      }
   }

   internal fun openGotoPopup(entryBuilders: List<BiFunction<DynamicListWidget, Int, out Entry>>, neededWidth: Int, screenHeight: Int) {
      val var10000: Minecraft = Minecraft.getInstance()
      val anchors: DynamicListWidget = DynamicListWidget(
         var10000, entryBuilders, 0, 0, neededWidth, 100, DynamicListWidget.ListSpec(0, -4, 0, 0, 0, true, "fc.narrator.position.list", 24, null)
      )
      anchors.fitToContent(screenHeight - 16 - 4 - 9 - 4 - 5)
      PopupWidget.Api.push$default(
         PopupWidget.Api,
         PopupWidget.Builder.addDivider$default(PopupWidget.Builder(TextureIds.INSTANCE.GOTO_LANG as Component, 0, 0, 6, null), null, 1, null)
            .add("anchors", anchors as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT)
            .positionX(PopupWidget.Builder.Positioners.absScreen(0))
            .positionY(PopupWidget.Builder.Positioners.popupContext({ h: Int ->
               `$screenHeight` - h
            }))
            .background(Fzzy_configKt.fcId("widget/popup/background_right_click"))
            .noBlur()
            .build(),
         null,
         null,
         6,
         null
      )
   }

   internal fun openInfoPopup(screen: Screen) {
      val var10000: Font = Minecraft.getInstance().font
      val list: java.util.List = ArrayList()
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "page_up", KeybindsConfig.Companion.INSTANCE.pageUp) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "page_down", KeybindsConfig.Companion.INSTANCE.pageDown) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "home", KeybindsConfig.Companion.INSTANCE.home) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "end", KeybindsConfig.Companion.INSTANCE.end) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "copy", KeybindsConfig.Companion.INSTANCE.copy) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "paste", KeybindsConfig.Companion.INSTANCE.paste) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "find", KeybindsConfig.Companion.INSTANCE.find) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "save", KeybindsConfig.Companion.INSTANCE.save) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "undo", KeybindsConfig.Companion.INSTANCE.undo) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "context_keyboard", KeybindsConfig.Companion.INSTANCE.contextKeyboard) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "context_mouse", KeybindsConfig.Companion.INSTANCE.contextMouse) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "back", KeybindsConfig.Companion.INSTANCE.back) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "search", KeybindsConfig.Companion.INSTANCE.search) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "info", KeybindsConfig.Companion.INSTANCE.info) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, i: Int ->
         InfoKeybindEntry(dlw, i, "full_exit", KeybindsConfig.Companion.INSTANCE.fullExit) as DynamicListWidget.Entry
      })
      val var10002: Minecraft = Minecraft.getInstance()
      val listWidget: DynamicListWidget = DynamicListWidget(
         var10002, list, 0, 0, 10000, 0, DynamicListWidget.ListSpec(10, 4, 0, 0, 0, false, "fc.narrator.position.list", 60, null)
      )
      val var10: PopupWidget.Builder = PopupWidget.Builder.addDivider$default(
         PopupWidget.Builder(FcText.INSTANCE.translate("fc.button.info") as Component, 0, 0, 6, null), null, 1, null
      )
      val var10005: FcText = FcText.INSTANCE
      val var6: Array<Any> = arrayOfNulls(1)
      val var10009: MutableComponent = FcText.INSTANCE
         .lit("Fzzy Config")
         .withStyle(
            { style: Style ->
               style.applyFormats(arrayOf(ChatFormatting.AQUA, ChatFormatting.UNDERLINE))
                  .withClickEvent(OpenUrl(URI.create("https://moddedmc.wiki/en/project/fzzy-config/docs")) as ClickEvent)
                  .withHoverEvent(ShowText(FcText.INSTANCE.translate("fc.button.info.fc.tip") as Component) as HoverEvent)
               }
         )
         var6[0] = var10009
      PopupWidget.Api.push$default(
         PopupWidget.Api,
         PopupWidget.Builder.addDoneWidget$default(
               PopupWidget.Builder.addDivider$default(
                     PopupWidget.Builder.addDivider$default(
                           var10.add(
                              "header",
                              ClickableTextWidget(screen, var10005.translate("fc.button.info.fc", var6) as Component, var10000) as LayoutElement,
                              LayoutWidget.Position.Impl.BELOW,
                              LayoutWidget.Position.Impl.ALIGN_CENTER
                           ),
                           null,
                           1,
                           null
                        )
                        .add("keybinds", listWidget as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_JUSTIFY_WEAK),
                     null,
                     1,
                     null
                  )
                  .add(
                     "alert",
                     StringWidget(FcText.INSTANCE.translate("fc.button.info.alert") as Component, var10000) as LayoutElement,
                     LayoutWidget.Position.Impl.BELOW,
                     LayoutWidget.Position.Impl.ALIGN_CENTER
                  ),
               null,
               null,
               0,
               7,
               null
            )
            .widthFunction({ sw: Int, var1: Int ->
               (int)((double)sw.intValue() * 0.92)
            })
            .heightFunction({ sh: Int, h: Int ->
               val newHeight: Int = (int)(sh.intValue() * 0.9)
               `$listWidget`.setHeight(`$listWidget`.getHeight() + (newHeight - h))
               newHeight
            })
            .onClose({ 
               KeybindsConfig.Companion.INSTANCE.save()
            })
            .build(),
         null,
         null,
         6,
         null
      )
   }

   internal fun openSearchMenuPopup() {
      val list: java.util.List = ArrayList()
      list.add({ dlw: DynamicListWidget, var1: Int ->
         SearchMenuEntry(dlw, "modifier", EntryWidget.widgetEntry$default(SearchConfig.Companion.INSTANCE.modifier, null, 1, null)) as DynamicListWidget.Entry
      })
      list.add({ dlw: DynamicListWidget, var1: Int ->
         SearchMenuEntry(dlw, "behavior", EntryWidget.widgetEntry$default(SearchConfig.Companion.INSTANCE.behavior, null, 1, null)) as DynamicListWidget.Entry
      })
      list.add(
         { dlw: DynamicListWidget, var1: Int ->
            SearchMenuEntry(dlw, "clearSearch", EntryWidget.widgetEntry$default(SearchConfig.Companion.INSTANCE.clearSearch, null, 1, null)) as DynamicListWidget.Entry
         }
      )
      val var10002: Minecraft = Minecraft.getInstance()
      val listWidget: DynamicListWidget = DynamicListWidget(
         var10002, list, 0, 0, 10000, 0, DynamicListWidget.ListSpec(10, 4, 0, 0, 0, false, "fc.narrator.position.list", 60, null)
      )
      PopupWidget.Api.push$default(
         PopupWidget.Api,
         PopupWidget.Builder.addDoneWidget$default(
               PopupWidget.Builder(TextureIds.INSTANCE.MENU_LANG as Component, 0, 0, 6, null)
                  .add("search_settings", listWidget as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_JUSTIFY_WEAK),
               null,
               null,
               0,
               7,
               null
            )
            .widthFunction({ sw: Int, var1: Int ->
               (int)((double)sw.intValue() * 0.92)
            })
            .heightFunction({ sh: Int, h: Int ->
               val newHeight: Int = (int)(sh.intValue() * 0.9)
               `$listWidget`.setHeight(`$listWidget`.getHeight() + (newHeight - h))
               newHeight
            })
            .onClose({ 
               SearchConfig.Companion.INSTANCE.save()
            })
            .build(),
         null,
         null,
         6,
         null
      )
   }

   @JvmOverloads
   fun openContextMenuPopup(builder: ContextResultBuilder) {
      openContextMenuPopup$default(this, builder, false, 2, null)
   }
}
