package me.fzzyhmstrs.fzzy_config.config

import java.net.URI
import java.net.URISyntaxException
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag
import me.fzzyhmstrs.fzzy_config.entry.EntryTransient
import me.fzzyhmstrs.fzzy_config.entry.EntryWidget
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.Creator
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContext
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag.Flag
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.decoration.SpriteDecoration
import me.fzzyhmstrs.fzzy_config.screen.entry.EntryCreators
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureSet
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomPressableWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.TranslatableEntry
import me.fzzyhmstrs.fzzy_config.util.function.ConstSupplier
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.screens.ConfirmLinkScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.LocalPlayer
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.ClickEvent.Action
import net.minecraft.network.chat.ClickEvent.CopyToClipboard
import net.minecraft.network.chat.ClickEvent.Custom
import net.minecraft.network.chat.ClickEvent.OpenFile
import net.minecraft.network.chat.ClickEvent.OpenUrl
import net.minecraft.network.chat.ClickEvent.RunCommand
import net.minecraft.network.chat.ClickEvent.ShowDialog
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket
import net.minecraft.resources.Identifier
import net.minecraft.util.Util
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nConfigAction.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigAction.kt\nme/fzzyhmstrs/fzzy_config/config/ConfigAction\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,372:1\n1#2:373\n*E\n"])
public class ConfigAction @JvmOverloads  public constructor(titleSupplier: Supplier<Component>,
      activeSupplier: Supplier<Boolean>,
      pressAction: Runnable,
      decoration: Decorated?,
      description: Component? = null,
      background: TextureProvider? = null
   ) :
   EntryWidget<Object>,
   EntryFlag,
   EntryCreator,
   EntryTransient,
   TranslatableEntry {
   private final val titleSupplier: Supplier<Component>
   private final val activeSupplier: Supplier<Boolean>
   private final val pressAction: Runnable
   private final val decoration: Decorated?
   private final val description: Component?
   private final val background: TextureProvider?
   private final var flags: Byte

   @Internal
   @NotNull
   public open var translatableEntryKey: String

   init {
      this.titleSupplier = titleSupplier
      this.activeSupplier = activeSupplier
      this.pressAction = pressAction
      this.decoration = decoration
      this.description = description
      this.background = background
      this.translatableEntryKey = "fc.config.generic.action"
   }

   public constructor(titleSupplier: Supplier<Component>,
      activeSupplier: Supplier<Boolean>,
      pressAction: Runnable,
      decoration: Identifier?,
      description: Component? = null,
      background: Identifier? = null
   )  {
      var var10000: ConfigAction = this
      var var10001: Supplier = titleSupplier
      var var10002: Supplier = activeSupplier
      var var10003: Runnable = pressAction
      var var10004: SpriteDecoration
      if (decoration != null) {
         val var13: SpriteDecoration = SpriteDecoration(decoration, 0, 0, 6, null)
         var10000 = this
         var10001 = titleSupplier
         var10002 = activeSupplier
         var10003 = pressAction
         var10004 = var13
      } else {
         var10004 = null
      }

      var10004 = var10004
      var var10005: Component = description
      val var10006: TextureSet.Single
      if (background != null) {
         val var15: TextureSet.Single = TextureSet.Single(background)
         var10005 = description
         var10006 = var15
      } else {
         var10006 = null
      }

      var10000./* $VF: Unable to resugar constructor */<init>(var10001, var10002, var10003, var10004, var10005, var10006)
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<Any>): AbstractWidget {
      val var10000: CustomButtonWidget.Builder = CustomButtonWidget.Companion.builder({ var1: CustomButtonWidget ->
         `this$0`.pressAction.run()
      }).size(110, 20).messageSupplier(this.titleSupplier).activeSupplier(this.activeSupplier)
      var var10001: TextureProvider = this.background
      if (this.background == null) {
         var10001 = CustomPressableWidget.Companion.DEFAULT_TEXTURES
      }

      return var10000.textures(var10001).build()
   }

   @Internal
   public override fun createEntry(context: CreatorContext): List<Creator> {
      return EntryCreators.INSTANCE.createActionEntry$fzzy_config(context, this.decoration, EntryWidget.widgetEntry$default(this, null, 1, null))
   }

   internal fun setFlag(flag: Byte) {
      if (!this.hasFlag(flag)) {
         this.flags += flag
      }
   }

   private fun hasFlag(flag: Byte): Boolean {
      return (byte)(this.flags and flag) == flag
   }

   @Internal
   public override fun setFlag(flag: Flag) {
      this.setFlag$fzzy_config(flag.flag)
   }

   @Internal
   public override fun hasFlag(flag: Flag): Boolean {
      return this.hasFlag(flag.flag)
   }

   @Internal
   public override fun hasDescription(): Boolean {
      return this.description != null || TranslatableEntry.super.hasDescription()
   }

   @Internal
   public override fun description(fallback: String?): MutableComponent {
      if (this.description != null) {
         val var10000: MutableComponent = this.description.copy()
         if (var10000 != null) {
            return var10000
         }
      }

      return TranslatableEntry.super.description(fallback)
   }

   @JvmOverloads
   fun ConfigAction(
      titleSupplier: Supplier<Component>, activeSupplier: Supplier<java.lang.Boolean>, pressAction: Runnable, decoration: Decorated?, description: Component?
   ) {
      this(titleSupplier, activeSupplier, pressAction, decoration, description, null, 32, null)
   }

   @JvmOverloads
   fun ConfigAction(titleSupplier: Supplier<Component>, activeSupplier: Supplier<java.lang.Boolean>, pressAction: Runnable, decoration: Decorated?) {
      this(titleSupplier, activeSupplier, pressAction, decoration, null, null, 48, null)
   }

   public class Builder {
      private final var titleSupplier: Supplier<Component> = ConstSupplier(FcText.INSTANCE.EMPTY) as Supplier
      private final var activeSupplier: Supplier<Boolean> = ConstSupplier(true) as Supplier
      private final var desc: Component?
      private final var background: TextureProvider?
      private final var decoration: Decorated?
      private final var flags: Byte

      public fun title(title: Component): me.fzzyhmstrs.fzzy_config.config.ConfigAction.Builder {
         this.titleSupplier = ConstSupplier<>(title)
         return this
      }

      public fun title(titleSupplier: Supplier<Component>): me.fzzyhmstrs.fzzy_config.config.ConfigAction.Builder {
         this.titleSupplier = titleSupplier
         return this
      }

      public fun active(activeSupplier: Supplier<Boolean>): me.fzzyhmstrs.fzzy_config.config.ConfigAction.Builder {
         this.activeSupplier = activeSupplier
         return this
      }

      public fun background(id: Identifier): me.fzzyhmstrs.fzzy_config.config.ConfigAction.Builder {
         this.background = TextureSet.Single(id)
         return this
      }

      public fun background(tex: TextureProvider): me.fzzyhmstrs.fzzy_config.config.ConfigAction.Builder {
         this.background = tex
         return this
      }

      public fun decoration(id: Identifier): me.fzzyhmstrs.fzzy_config.config.ConfigAction.Builder {
         this.decoration = SpriteDecoration(id, 0, 0, 6, null)
         return this
      }

      public fun decoration(deco: Decorated): me.fzzyhmstrs.fzzy_config.config.ConfigAction.Builder {
         this.decoration = deco
         return this
      }

      public fun desc(desc: Component): me.fzzyhmstrs.fzzy_config.config.ConfigAction.Builder {
         this.desc = desc
         return this
      }

      public fun flag(flag: Flag): me.fzzyhmstrs.fzzy_config.config.ConfigAction.Builder {
         this.flags = (byte)(this.flags + flag.flag)
         return this
      }

      public fun build(action: Runnable): ConfigAction {
         val var10000: ConfigAction = ConfigAction
         var var10005: Decorated = this.decoration
         if (this.decoration == null) {
            var10005 = TextureDeco.INSTANCE.DECO_BUTTON_CLICK
         }

         var10000./* $VF: Unable to resugar constructor */<init>(this.titleSupplier, this.activeSupplier, action, var10005, this.desc, this.background)
         var10000.flags = this.flags
         return var10000
      }

      public fun build(clickEvent: ClickEvent): ConfigAction {
         val runnable: Runnable = { 
            ConfigAction.Companion.handleClickEvent$fzzy_config(`$clickEvent`)
         }
         val var10000: Action = clickEvent.action()
         if (this.desc == null) {
            val var11: Component
            if (clickEvent is OpenUrl) {
               val var10001: FcText = FcText.INSTANCE
               val var5: Array<Any> = arrayOfNulls(1)
               val var10005: java.lang.String = (clickEvent as OpenUrl).uri().toString()
               var5[0] = var10005
               var11 = var10001.translate("fc.button.click.open_url", var5) as Component
            } else if (clickEvent is OpenFile) {
               val var12: FcText = FcText.INSTANCE
               val var7: Array<Any> = arrayOfNulls(1)
               val var16: java.lang.String = (clickEvent as OpenFile).file().toString()
               var7[0] = var16
               var11 = var12.translate("fc.button.click.open_file", var7) as Component
            } else if (clickEvent is RunCommand) {
               val var13: FcText = FcText.INSTANCE
               val var8: Array<Any> = arrayOfNulls(1)
               val var17: java.lang.String = (clickEvent as RunCommand).command()
               var8[0] = var17
               var11 = var13.translate("fc.button.click.run_command", var8) as Component
            } else if (clickEvent is CopyToClipboard) {
               val var14: FcText = FcText.INSTANCE
               val var9: Array<Any> = arrayOfNulls(1)
               val var18: java.lang.String = (clickEvent as CopyToClipboard).value()
               var9[0] = var18
               var11 = var14.translate("fc.button.click.copy_to_clipboard", var9) as Component
            } else {
               var11 = null
            }

            this.desc = var11
         }

         if (this.decoration == null) {
            var var15: Decorated
            when (ConfigAction.Builder.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
               1 -> var15 = TextureDeco.INSTANCE.DECO_LINK
               2 -> var15 = TextureDeco.INSTANCE.DECO_FOLDER
               3 -> var15 = TextureDeco.INSTANCE.DECO_QUESTION
               4 -> var15 = TextureDeco.INSTANCE.DECO_OPEN_SCREEN
               5 -> var15 = TextureDeco.INSTANCE.DECO_COMMAND
               6 -> var15 = TextureDeco.INSTANCE.DECO_BUTTON_CLICK
               else -> var15 = TextureDeco.INSTANCE.DECO_BUTTON_CLICK
            }

            this.decoration = var15
         }

         when (ConfigAction.Builder.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
            3 -> this.flag(EntryFlag.Flag.REQUIRES_WORLD)
            4 -> this.flag(EntryFlag.Flag.REQUIRES_WORLD)
            5 -> this.flag(EntryFlag.Flag.REQUIRES_WORLD)
            6 -> {}
            7 -> this.flag(EntryFlag.Flag.REQUIRES_WORLD)
            else -> {}
         }

         val var10: ConfigAction = ConfigAction
         var var19: Decorated = this.decoration
         if (this.decoration == null) {
            var19 = TextureDeco.INSTANCE.DECO_BUTTON_CLICK
         }

         var10./* $VF: Unable to resugar constructor */<init>(this.titleSupplier, this.activeSupplier, runnable, var19, this.desc, this.background)
         var10.flags = this.flags
         return var10
      }
   }

   @SourceDebugExtension(["SMAP\nConfigAction.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigAction.kt\nme/fzzyhmstrs/fzzy_config/config/ConfigAction$Companion\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,372:1\n1#2:373\n*E\n"])
   public companion object {
      internal fun handleClickEvent(clickEvent: ClickEvent): Boolean {
         val var10000: Minecraft = Minecraft.getInstance()
         val client: Minecraft = var10000
         if (clickEvent is OpenUrl) {
            if (!var10000.options.chatLinks().get() as java.lang.Boolean) {
               return false
            } else {
               try {
                  val var13: URI = (clickEvent as OpenUrl).uri()
                  if (!client.options.chatLinksPrompt().get() as java.lang.Boolean) {
                     return false
                  } else {
                     if (client.options.chatLinksPrompt().get() as java.lang.Boolean) {
                        client.gui.setScreen(ConfirmLinkScreen({ confirmed: Boolean ->
                           if (confirmed) {
                              Util.getPlatform().openUri(`$uRI`)
                           }

                           `$client`.gui.setScreen(`$screen`)
                        }, var13.toString(), false) as Screen)
                     } else {
                        Util.getPlatform().openUri(var13)
                     }

                     return true
                  }
               } catch (var7: URISyntaxException) {
                  FC.INSTANCE.LOGGER.error("Can't open url for {}", clickEvent, var7)
                  return false
               }
            }
         } else if (clickEvent is OpenFile) {
            Util.getPlatform().openFile((clickEvent as OpenFile).file())
            return true
         } else if (clickEvent.action() === Action.SUGGEST_COMMAND) {
            FC.INSTANCE.LOGGER.error("Can't suggest a command from a config action")
            return false
         } else if (clickEvent is RunCommand) {
            val it: java.lang.String = (clickEvent as RunCommand).command()
            val var12: java.lang.String
            if (StringsKt.startsWith$default(it, "/", false, 2, null)) {
               var12 = it.substring(1)
            } else {
               var12 = it
            }

            if (var10000.player == null) {
               return false
            } else {
               val player: LocalPlayer = var10000.player
               if (var10000.player != null && var10000.player.connection != null) {
                  var10000.player.connection.send(ServerboundChatCommandPacket(var12) as Packet)
               }

               return true
            }
         } else if (clickEvent is CopyToClipboard) {
            var10000.keyboardHandler.setClipboard((clickEvent as CopyToClipboard).value())
            return true
         } else if (clickEvent is ShowDialog) {
            if (var10000.player == null) {
               return false
            } else {
               var10000.player.connection.showDialog((clickEvent as ShowDialog).dialog(), var10000.gui.screen())
               return true
            }
         } else if (clickEvent is Custom) {
            if (var10000.player == null) {
               return false
            } else {
               var10000.player.connection.send(ServerboundCustomClickActionPacket((clickEvent as Custom).id(), (clickEvent as Custom).payload()) as Packet)
               return true
            }
         } else {
            FC.INSTANCE.LOGGER.error("Don't know how to handle {}", clickEvent)
            return false
         }
      }
   }
}
