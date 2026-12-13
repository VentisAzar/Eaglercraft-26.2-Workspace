package me.fzzyhmstrs.fzzy_config.screen.internal

import com.mojang.realmsclient.RealmsMainScreen
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.screen.PopupWidgetScreen
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.ImageWidget
import net.minecraft.client.gui.components.MultiLineTextWidget
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.layouts.LayoutSettings
import net.minecraft.client.gui.layouts.LinearLayout
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.multiplayer.ServerData
import net.minecraft.network.chat.Component

@SourceDebugExtension(["SMAP\nRestartScreen.kt\nKotlin\n*S Kotlin\n*F\n+ 1 RestartScreen.kt\nme/fzzyhmstrs/fzzy_config/screen/internal/RestartScreen\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,78:1\n1#2:79\n*E\n"])
internal class RestartScreen : PopupWidgetScreen(FcText.INSTANCE.EMPTY) {
   private final val layout: HeaderAndFooterLayout = HeaderAndFooterLayout(this)

   protected open fun init() {
      super.init()
      this.initBody()
      this.initLayout()
   }

   private fun initBody() {
      val var10000: LayoutElement = this.layout.addToContents(LinearLayout.vertical().spacing(8) as LayoutElement)
      val directionalLayoutWidget: LinearLayout = var10000 as LinearLayout
      val var7: LinearLayout = LinearLayout.horizontal().spacing(4)
      val var4: StringWidget = StringWidget(FcText.INSTANCE.translate("fc.config.restart") as Component, Minecraft.getInstance().font)
      var4.setHeight(20)
      var7.addChild(ImageWidget.sprite(20, 20, Fzzy_configKt.fcId("widget/entry_error")) as LayoutElement)
      var7.addChild(var4 as LayoutElement)
      var7.addChild(ImageWidget.sprite(20, 20, Fzzy_configKt.fcId("widget/entry_error")) as LayoutElement)
      directionalLayoutWidget.addChild(var7 as LayoutElement, { it: LayoutSettings ->
         it.alignHorizontallyCenter()
      })
      directionalLayoutWidget.addChild(
         MultiLineTextWidget(FcText.INSTANCE.translate("fc.config.restart.sync") as Component, Minecraft.getInstance().font).setCentered(true).setMaxWidth(180) as LayoutElement,
         { it: LayoutSettings ->
            it.alignHorizontallyCenter()
         }
      )
      directionalLayoutWidget.addChild(CustomButtonWidget.Companion.builder(FcText.INSTANCE.translate("menu.quit") as Component, { it: CustomButtonWidget ->
         `this$0`.onClose()
         if (`this$0`.minecraft != null) {
            `this$0`.minecraft.stop()
         }
      }).dimensions(0, 0, 180, 20).build() as LayoutElement, { it: LayoutSettings ->
         it.alignHorizontallyCenter()
      })
      directionalLayoutWidget.addChild(
         CustomButtonWidget.Companion.builder(FcText.INSTANCE.translate("fc.button.restart.cancel") as Component, { it: CustomButtonWidget ->
            `this$0`.onClose()
            `this$0`.disconnect()
         }).dimensions(0, 0, 180, 20).build() as LayoutElement, { it: LayoutSettings ->
            it.alignHorizontallyCenter()
         }
      )
      this.layout.visitWidgets({ it: AbstractWidget ->
         `this$0`.addRenderableWidget(it as GuiEventListener)
      })
   }

   private fun disconnect() {
      if (this.minecraft != null) {
         val c: Minecraft = this.minecraft
         val sp: Boolean = this.minecraft.isLocalServer()
         val serverInfo: ServerData = c.getCurrentServer()
         if (c.level != null) {
            c.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE)
         }

         val titleScreen: TitleScreen = TitleScreen()
         if (sp) {
            c.disconnect(titleScreen as Screen, false, true)
         } else if (serverInfo != null && serverInfo.isRealm()) {
            c.disconnect(RealmsMainScreen(titleScreen as Screen) as Screen, false, true)
         } else {
            c.disconnect(JoinMultiplayerScreen(titleScreen as Screen) as Screen, false, true)
         }
      }
   }

   private fun initLayout() {
      this.layout.arrangeElements()
   }

   public open fun shouldCloseOnEsc(): Boolean {
      return false
   }
}
