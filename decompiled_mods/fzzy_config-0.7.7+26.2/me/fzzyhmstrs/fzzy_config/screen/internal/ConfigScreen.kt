package me.fzzyhmstrs.fzzy_config.screen.internal

import java.util.concurrent.TimeUnit
import java.util.function.Supplier
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KMutableProperty
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig
import me.fzzyhmstrs.fzzy_config.registry.ClientConfigRegistry
import me.fzzyhmstrs.fzzy_config.screen.PopupWidgetScreen
import me.fzzyhmstrs.fzzy_config.screen.context.ContextAction
import me.fzzyhmstrs.fzzy_config.screen.context.ContextHandler
import me.fzzyhmstrs.fzzy_config.screen.context.ContextInput
import me.fzzyhmstrs.fzzy_config.screen.context.ContextProvider
import me.fzzyhmstrs.fzzy_config.screen.context.ContextResultBuilder
import me.fzzyhmstrs.fzzy_config.screen.context.ContextType
import me.fzzyhmstrs.fzzy_config.screen.context.Position
import me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.Sidebar
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutClickableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.Popups
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.internal.ChangesWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.internal.NavigableTextFieldWidget
import me.fzzyhmstrs.fzzy_config.updates.UpdateManager
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import me.fzzyhmstrs.fzzy_config.util.TriState
import net.minecraft.client.GameNarrator
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.layouts.LayoutSettings
import net.minecraft.client.gui.layouts.LinearLayout
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.resources.Identifier
import net.minecraft.util.Util

@SourceDebugExtension(["SMAP\nConfigScreen.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigScreen.kt\nme/fzzyhmstrs/fzzy_config/screen/internal/ConfigScreen\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,566:1\n296#2,2:567\n296#2,2:569\n31#3:571\n*S KotlinDebug\n*F\n+ 1 ConfigScreen.kt\nme/fzzyhmstrs/fzzy_config/screen/internal/ConfigScreen\n*L\n421#1:567,2\n464#1:569,2\n553#1:571\n*E\n"])
internal class ConfigScreen(title: Component,
      scope: String,
      manager: UpdateManager,
      configList: DynamicListWidget,
      parentScopesButtons: List<Supplier<AbstractWidget>>,
      sidebar: Sidebar,
      onFinalClose: Runnable
   ) : PopupWidgetScreen(title),
   ContextHandler,
   ContextProvider {
   public final val scope: String
   private final val manager: UpdateManager
   private final val configList: DynamicListWidget
   private final val parentScopesButtons: List<Supplier<AbstractWidget>>
   private final val sidebar: Sidebar
   private final val onFinalClose: Runnable
   private final var initialInit: Boolean
   private final var parent: Screen?
   private final var globalInputHandler: ((Int, Boolean, ContextInput, Boolean, Boolean, Boolean) -> TriState)?
   internal final lateinit var layout: HeaderAndFooterLayout
   private final lateinit var searchField: NavigableTextFieldWidget
   private final lateinit var doneButton: CustomButtonWidget
   private final var mX: Double
   private final var mY: Double

   private final val narrator: ConfigScreenNarrator
      private final get() {
         return this.narrator$delegate.getValue() as ConfigScreenNarrator
      }


   private final var elementNarrationStartTime: Long
   private final var screenNarrationStartTime: Long
   private final val menuListBackground: Identifier
   private final val inWorldMenuListBackground: Identifier
   private final var introUsage: Boolean

   init {
      this.scope = scope
      this.manager = manager
      this.configList = configList
      this.parentScopesButtons = parentScopesButtons
      this.sidebar = sidebar
      this.onFinalClose = onFinalClose
      this.narrator$delegate = LazyKt.lazy({ 
         `this$0`.setElementNarrationDelay(TimeUnit.SECONDS.toMillis(2L))
         ConfigScreenNarrator()
      })
      this.elementNarrationStartTime = java.lang.Long.MIN_VALUE
      this.screenNarrationStartTime = java.lang.Long.MAX_VALUE
      this.menuListBackground = Fzzy_configKt.simpleId("textures/gui/menu_list_background.png")
      this.inWorldMenuListBackground = Fzzy_configKt.simpleId("textures/gui/inworld_menu_list_background.png")
      this.introUsage = true
   }

   public fun setGlobalInputHandler(handler: ((Int, Boolean, ContextInput, Boolean, Boolean, Boolean) -> TriState)?) {
      this.globalInputHandler = handler
   }

   public fun setParent(screen: Screen?): ConfigScreen {
      this.parent = screen
      return this
   }

   public fun getCurrentSearch(): String {
      var var1: java.lang.String
      try {
         var var10000: NavigableTextFieldWidget = this.searchField
         if (this.searchField == null) {
            Intrinsics.throwUninitializedPropertyAccessException("searchField")
            var10000 = null
         }

         var1 = var10000.getValue()
         var1 = var1
      } catch (var3: java.lang.Throwable) {
         var1 = ""
      }

      return var1
   }

   public fun scrollToEntry(scope: String) {
      this.configList.scrollToEntry(scope)
   }

   public fun openEntry(rawEntryString: String) {
      if (!this.processEntry(rawEntryString)) {
         val l: java.util.List = StringsKt.split$default(rawEntryString, charArrayOf('.'), false, 0, 6, null)
         if (!l.isEmpty()) {
            this.openEntry(l.get(0) as java.lang.String, if (l.size() > 1) l.subList(1, l.size()) else CollectionsKt.emptyList())
         }
      }
   }

   public fun processEntry(rawEntryString: String): Boolean {
      if (StringsKt.startsWith$default(rawEntryString, "::", false, 2, null) && rawEntryString.length() > 2) {
         var var10000: NavigableTextFieldWidget = this.searchField
         if (this.searchField == null) {
            Intrinsics.throwUninitializedPropertyAccessException("searchField")
            var10000 = null
         }

         val var10001: java.lang.String = rawEntryString.substring(2)
         var10000.setValue(var10001)
         return true
      } else {
         return false
      }
   }

   public fun openEntry(entry: String, args: List<String>) {
      val configScopePair: Pair = ClientConfigRegistry.INSTANCE.getValidClientConfig$fzzy_config(this.scope)
      val var10000: Config = configScopePair.getFirst() as Config
      if (var10000 != null) {
         val returnedScope: java.lang.String = configScopePair.getSecond() as java.lang.String
         ConfigApiImpl.INSTANCE
            .drill$fzzy_config(
               var10000,
               if (returnedScope == this.scope) entry else "${StringsKt.removePrefix(StringsKt.removePrefix(this.scope, returnedScope), ".")}.$entry",
               '.',
               (byte)1,
               { var1: Any, var2: java.lang.String, var3: java.lang.String, thing: Any, var5: KMutableProperty, var6: java.util.List, var7: java.util.List, var8: ConfigApiImpl.WalkCallback ->
                  if (thing is EntryOpener) {
                     (thing as EntryOpener).open(`$args`)
                  }
               }
            )
         }
   }

   public fun scrollToGroup(g: String) {
      this.configList.scrollToGroup(g)
   }

   public open fun onClose() {
      if (this.parent == null || this.parent !is ConfigScreen) {
         this.onFinalClose.run()
         this.minecraft.getNarrator().clear()
      }

      this.minecraft.gui.setScreen(this.parent)
   }

   private fun shiftClose() {
      if (this.parent is ConfigScreen) {
         var parentParent: Screen = (this.parent as ConfigScreen).parent

         while (parentParent is ConfigScreen) {
            parentParent = (parentParent as ConfigScreen).parent
         }

         this.parent = parentParent
      }

      this.onClose()
   }

   public open fun added() {
      this.initialInit = true
      super.added()
   }

   protected open fun init() {
      this.layout = HeaderAndFooterLayout(this)
      super.init()
      this.initHeader()
      this.initFooter()
      this.initBody()
      this.initLayout()
      if (this.isNarratorActive()) {
         this.initNarrator()
      }

      this.initialInit = false
   }

   private fun initHeader() {
      val var10000: LayoutElement = this.layout.addToHeader(LinearLayout.horizontal().spacing(2) as LayoutElement)
      val directionalLayoutWidget: LinearLayout = var10000 as LinearLayout

      for (scopeButton in this.parentScopesButtons) {
         directionalLayoutWidget.addChild(scopeButton.get() as LayoutElement)
         directionalLayoutWidget.addChild(
            StringWidget(this.font.width(FcText.INSTANCE.lit(" > ") as FormattedText), 20, FcText.INSTANCE.lit(" > ") as Component, this.font) as LayoutElement
         )
      }

      directionalLayoutWidget.addChild(StringWidget(this.font.width(this.title as FormattedText), 20, this.title, this.font) as LayoutElement)
   }

   private fun initBody() {
      this.addRenderableWidget(this.configList)
      this.layout.visitWidgets({ drawableElement: AbstractWidget ->
         if (drawableElement is LayoutClickableWidget) {
            for (element in (drawableElement as LayoutClickableWidget).children()) {
               if (element is Renderable && element is NarratableEntry) {
                  `this$0`.addRenderableWidget(element)
               }
            }
         } else {
            `this$0`.addRenderableWidget(drawableElement as GuiEventListener)
         }
      })
      this.configList.onReposition()
   }

   private fun initFooter() {
      val var10000: LayoutElement = this.layout.addToFooter(LinearLayout.horizontal().spacing(8) as LayoutElement)
      val directionalLayoutWidget: LinearLayout = var10000 as LinearLayout
      (var10000 as LinearLayout).addChild(CustomButtonWidget.Companion.builder({ it: CustomButtonWidget ->
         Popups.INSTANCE.openGotoPopup$fzzy_config(`this$0`.sidebar.getAnchors(), `this$0`.sidebar.getAnchorWidth(), `this$0`.height)
      }).size(20, 20).textures(TextureIds.INSTANCE.GOTO_SET).narrationSupplier({ var0: Boolean, var1: Supplier ->
         TextureIds.INSTANCE.GOTO_LANG
      }).activeSupplier({ 
         `this$0`.sidebar.needsSidebar()
      }).tooltip(TextureIds.INSTANCE.GOTO_LANG as Component).build() as LayoutElement, { p: LayoutSettings ->
         p.alignHorizontallyLeft()
      })
      directionalLayoutWidget.addChild(CustomButtonWidget.Companion.builder({ it: CustomButtonWidget ->
         Popups.INSTANCE.openInfoPopup$fzzy_config(`this$0`)
      }).size(20, 20).textures(TextureIds.INSTANCE.INFO_SET).narrationSupplier({ var0: Boolean, var1: Supplier ->
         TextureIds.INSTANCE.INFO_LANG
      }).tooltip(TextureIds.INSTANCE.INFO_LANG as Component).build() as LayoutElement, { p: LayoutSettings ->
         p.alignHorizontallyLeft()
      })
      val var10: java.lang.String
      if (this.searchField != null && (!SearchConfig.Companion.INSTANCE.clearSearch.get() || !this.initialInit)) {
         var var11: NavigableTextFieldWidget = this.searchField
         if (this.searchField == null) {
            Intrinsics.throwUninitializedPropertyAccessException("searchField")
            var11 = null
         }

         var10 = var11.getValue()
      } else {
         var10 = ""
      }

      val var13: java.lang.String
      if (this.searchField != null) {
         var var12: NavigableTextFieldWidget = this.searchField
         if (this.searchField == null) {
            Intrinsics.throwUninitializedPropertyAccessException("searchField")
            var12 = null
         }

         var13 = var12.getValue()
      } else {
         var13 = ""
      }

      val var10003: Font = Minecraft.getInstance().font
      this.searchField = NavigableTextFieldWidget(var10003, 109, 20, FcText.INSTANCE.EMPTY)
      var var14: NavigableTextFieldWidget = this.searchField
      if (this.searchField == null) {
         Intrinsics.throwUninitializedPropertyAccessException("searchField")
         var14 = null
      }

      var14.setMaxLength(100)
      var var15: NavigableTextFieldWidget = this.searchField
      if (this.searchField == null) {
         Intrinsics.throwUninitializedPropertyAccessException("searchField")
         var15 = null
      }

      var15.setResponder({ s: java.lang.String ->
         initFooter$setColor(`this$0`, `this$0`.configList.search(s))
      })
      if (!(var10 == var13) || var10.length() > 0) {
         var var16: NavigableTextFieldWidget = this.searchField
         if (this.searchField == null) {
            Intrinsics.throwUninitializedPropertyAccessException("searchField")
            var16 = null
         }

         var16.setValue(var10)
      }

      var var17: NavigableTextFieldWidget = this.searchField
      if (this.searchField == null) {
         Intrinsics.throwUninitializedPropertyAccessException("searchField")
         var17 = null
      }

      var17.setTooltip(Tooltip.create(FcText.INSTANCE.translate("fc.config.search.desc") as Component))
      val var7: LayoutWidget = LayoutWidget.Builder().paddingBoth(0).spacingBoth(0).build()
      var var10002: NavigableTextFieldWidget = this.searchField
      if (this.searchField == null) {
         Intrinsics.throwUninitializedPropertyAccessException("searchField")
         var10002 = null
      }

      var7.add("search", var10002 as LayoutElement, LayoutWidget.Position.Impl.LEFT, LayoutWidget.Position.Impl.ALIGN_LEFT_AND_JUSTIFY)
      var7.add(
         "menu",
         CustomButtonWidget.Companion
            .builder(TextureIds.INSTANCE.MENU_LANG as Component, { it: CustomButtonWidget ->
               Popups.INSTANCE.openSearchMenuPopup$fzzy_config()
            })
            .noMessage()
            .size(11, 10)
            .tooltip(TextureIds.INSTANCE.MENU_LANG as Component)
            .textures(TextureIds.INSTANCE.MENU, TextureIds.INSTANCE.MENU_DISABLED, TextureIds.INSTANCE.MENU_HIGHLIGHTED)
            .build() as LayoutElement,
         LayoutWidget.Position.Impl.RIGHT,
         LayoutWidget.Position.Impl.ALIGN_RIGHT,
         LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
      )
      var7.add(
         "clear",
         CustomButtonWidget.Companion
            .builder(TextureIds.INSTANCE.MENU_CLEAR_LANG as Component, { it: CustomButtonWidget ->
               var var10000: NavigableTextFieldWidget = `this$0`.searchField
               if (`this$0`.searchField == null) {
                  Intrinsics.throwUninitializedPropertyAccessException("searchField")
                  var10000 = null
               }

               var10000.setValue("")
            })
            .noMessage()
            .size(11, 10)
            .tooltip(TextureIds.INSTANCE.MENU_CLEAR_LANG as Component)
            .textures(TextureIds.INSTANCE.KEYBIND_CLEAR, TextureIds.INSTANCE.KEYBIND_CLEAR_DISABLED, TextureIds.INSTANCE.KEYBIND_CLEAR_HIGHLIGHTED)
            .build() as LayoutElement,
         LayoutWidget.Position.Impl.BELOW,
         LayoutWidget.Position.Impl.ALIGN_RIGHT,
         LayoutWidget.Position.Impl.VERTICAL_TO_LEFT_EDGE
      )
      directionalLayoutWidget.addChild(LayoutClickableWidget(0, 0, 120, 20, var7) as LayoutElement)
      directionalLayoutWidget.addChild(
         CustomButtonWidget.Companion
            .builder({ it: CustomButtonWidget ->
               `this$0`.manager.forwardsHandler()
            })
            .size(20, 20)
            .textures(
               Fzzy_configKt.fcId("widget/action/alert"),
               Fzzy_configKt.fcId("widget/action/alert_inactive"),
               Fzzy_configKt.fcId("widget/action/alert_highlighted")
            )
            .narrationSupplier({ a: Boolean, var1: Supplier ->
               if (a) FcText.INSTANCE.translate("fc.button.alert.active") else FcText.INSTANCE.translate("fc.button.alert.inactive")
            })
            .activeSupplier({ 
               `this$0`.manager.hasForwards()
            })
            .tooltipSupplier({ a: java.lang.Boolean ->
               if (a) FcText.INSTANCE.translate("fc.button.alert.active") as Component else FcText.INSTANCE.translate("fc.button.alert.inactive") as Component
            })
            .build() as LayoutElement,
         { p: LayoutSettings ->
            p.alignHorizontallyLeft()
         }
      )
      directionalLayoutWidget.addChild(ChangesWidget(this.scope, { 
         `this$0`.width
      }, this.manager) as LayoutElement)
      this.doneButton = CustomButtonWidget.Companion
         .builder({ var1: CustomButtonWidget ->
            if (PortingUtils.INSTANCE.isShiftDown()) {
               `this$0`.shiftClose()
            } else {
               `this$0`.onClose()
            }
         })
         .size(78, 20)
         .messageSupplier(
            { 
               if (!PortingUtils.INSTANCE.isShiftDown() && `this$0`.parent is ConfigScreen)
                  FcText.INSTANCE.translate("fc.config.back") as Component
                  else
                  CommonComponents.GUI_DONE
               }
         )
         .tooltipSupplier({ it: java.lang.Boolean ->
            val var10000: Component
            if (`this$0`.parent is ConfigScreen && !PortingUtils.INSTANCE.isShiftDown()) {
               var var2: Array<Any>
               var var10004: Any
               run label25@{
                  var3 = FcText.INSTANCE
                  var2 = arrayOfNulls(1)
                  if (`this$0`.parent != null) {
                     var10004 = `this$0`.parent.getTitle()
                     if (var10004 != null) {
                        return@label25
                     }
                  }

                  var10004 = ""
               }

               var2[0] = var10004
               var10000 = var3.translate("fc.config.back.desc", var2) as Component
            } else {
               var10000 = FcText.INSTANCE.translate("fc.config.done.desc") as Component
            }

            var10000
         })
         .build()
         var var10001: CustomButtonWidget = this.doneButton
      if (this.doneButton == null) {
         Intrinsics.throwUninitializedPropertyAccessException("doneButton")
         var10001 = null
      }

      directionalLayoutWidget.addChild(var10001 as LayoutElement)
   }

   private fun initLayout() {
      this.layout.arrangeElements()
      this.configList.setRectangle(320, this.layout.getContentHeight(), this.width / 2 - 160, this.layout.getHeaderHeight())
   }

   private fun initNarrator() {
      this.narrator.resetNarrateOnce()
      this.setElementNarrationDelay(TimeUnit.SECONDS.toMillis(2L))
   }

   private fun setScreenNarrationDelay(delayMs: Long, restartElementNarration: Boolean) {
      this.screenNarrationStartTime = Util.getMillis() + delayMs
      if (restartElementNarration) {
         this.elementNarrationStartTime = java.lang.Long.MIN_VALUE
      }
   }

   private fun setElementNarrationDelay(delayMs: Long) {
      this.elementNarrationStartTime = Util.getMillis() + delayMs
   }

   public open fun afterMouseMove() {
      this.setScreenNarrationDelay(750L, false)
   }

   public open fun afterMouseAction() {
      this.setScreenNarrationDelay(200L, true)
   }

   public open fun afterKeyboardAction() {
      this.setScreenNarrationDelay(200L, true)
   }

   private fun isNarratorActive(): Boolean {
      if (this.minecraft != null) {
         val var10000: GameNarrator = this.minecraft.getNarrator()
         if (var10000 != null) {
            return var10000.isActive()
         }
      }

      return false
   }

   protected open fun shouldNarrateNavigation(): Boolean {
      val bl: Boolean = this.introUsage
      this.introUsage = false
      return bl
   }

   public open fun updateNarratorStatus(previouslyDisabled: Boolean) {
      if (previouslyDisabled) {
         this.setScreenNarrationDelay(TimeUnit.SECONDS.toMillis(2L), false)
      }

      if (this.narratorButton != null) {
         if (this.narratorButton != null) {
            this.narratorButton.setValue(this.minecraft.options.narrator().get())
         }
      }
   }

   public open fun handleDelayedNarration() {
      if (this.isNarratorActive()) {
         val l: Long = Util.getMillis()
         if (l > this.screenNarrationStartTime && l > this.elementNarrationStartTime) {
            this.narrateScreen(true)
            this.screenNarrationStartTime = java.lang.Long.MAX_VALUE
         }
      }
   }

   public open fun triggerImmediateNarration(onlyChangedNarrations: Boolean) {
      if (this.isNarratorActive()) {
         this.narrateScreen(onlyChangedNarrations)
      }
   }

   private fun narrateScreen(onlyChangedNarrations: Boolean) {
      this.narrator.buildNarrations({ messageBuilder: NarrationElementOutput ->
         `this$0`.updateNarrationState(messageBuilder)
      })
      val string: java.lang.String = this.narrator.buildNarratorText(!onlyChangedNarrations)
      if (string.length() > 0) {
         this.minecraft.getNarrator().saySystemChatQueued(Component.literal(string) as Component)
      }
   }

   protected open fun getUsageNarration(): Component {
      val var10000: Component
      if (this.minecraft.getLastInputType().isKeyboard()) {
         var10000 = super.getUsageNarration()
      } else {
         var10000 = FcText.INSTANCE.translate("narrator.screen.usage") as Component
      }

      return var10000
   }

   public override fun renderContents(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      this.drawMenuListBackground(context)
      super.renderContents(context, mouseX, mouseY, delta)
      this.drawHeaderAndFooterSeparators(context)
   }

   private fun drawHeaderAndFooterSeparators(context: GuiGraphicsExtractor) {
      val identifier2: Identifier = if ((if (this.minecraft != null) this.minecraft.level else null) == null)
         Screen.HEADER_SEPARATOR
         else
         Screen.INWORLD_HEADER_SEPARATOR
         val var4: Identifier = if ((if (this.minecraft != null) this.minecraft.level else null) == null)
         Screen.FOOTER_SEPARATOR
         else
         Screen.INWORLD_FOOTER_SEPARATOR
         RenderUtil.INSTANCE.drawTex(context, identifier2, 0, this.layout.getHeaderHeight() - 2, 0.0F, 0.0F, this.width, 2, 32, 2)
      RenderUtil.INSTANCE.drawTex(context, var4, 0, this.layout.getHeaderHeight() + this.layout.getContentHeight(), 0.0F, 0.0F, this.width, 2, 32, 2)
   }

   private fun drawMenuListBackground(context: GuiGraphicsExtractor) {
      RenderUtil.INSTANCE
         .drawTex(
            context,
            if ((if (this.minecraft != null) this.minecraft.level else null) == null) this.menuListBackground else this.inWorldMenuListBackground,
            0,
            this.layout.getHeaderHeight(),
            0.0F,
            0.0F,
            this.width,
            this.layout.getContentHeight(),
            32,
            32
         )
      }

   public open fun mouseMoved(mouseX: Double, mouseY: Double) {
      this.mX = mouseX
      this.mY = mouseY
      super.mouseMoved(mouseX, mouseY)
   }

   public override fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
      val popup: PopupWidget = this.activeWidget()
      return if (popup != null)
         popup.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
         else
         this.configList.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
      }

   public override fun onClick(click: MouseButtonEvent, doubled: Boolean): Boolean {
      val global: TriState = if (this.globalInputHandler != null)
         this.globalInputHandler(click.button(), false, ContextInput.MOUSE, click.hasControlDown(), click.hasShiftDown(), click.hasAltDown()) as TriState
         else
         null
         if (global != null && global != TriState.DEFAULT) {
         return global.getAsBoolean()
      } else {
         val contextTypes: java.util.List = ContextType.Companion
            .getRelevantContext(click.button(), ContextInput.MOUSE, click.hasControlDown(), click.hasShiftDown(), click.hasAltDown())
            if (contextTypes.isEmpty()) {
            return super.onClick(click, doubled)
         } else {
            val activeWidget: PopupWidget = this.activeWidget()
            if (activeWidget == null && !this.getJustClosedWidget()) {
               var var15: Boolean = false

               for (var18 in contextTypes) {
                  var15 = var15
                     || this.handleContext(
                        var18, Position(ContextInput.MOUSE, (int)click.x(), (int)click.y(), 0, 0, this.width, this.height, this.width, this.height)
                     )
                  }

               return var15 || super.onClick(click, doubled)
            } else {
               for (contextType in contextTypes) {
                  if (contextType == ContextType.Companion.CONTEXT_MOUSE) {
                     if (activeWidget != null) {
                        PopupWidget.Api.popImmediate()
                     }

                     val var10001: java.util.List = this.children()
                     val var10: java.util.Iterator = var10001.iterator()

                     var var10000: Any
                     while (true) {
                        if (var10.hasNext()) {
                           val `element$iv`: Any = var10.next()
                           if (!(`element$iv` as GuiEventListener).isMouseOver(this.mX, this.mY)) {
                              continue
                           }

                           var10000 = `element$iv`
                           break
                        }

                        var10000 = null
                        break
                     }

                     this.setHoveredElement(var10000 as GuiEventListener)
                     val var17: ContextResultBuilder = ContextProvider.Companion
                        .empty(
                           Position(
                              if (Minecraft.getInstance().getLastInputType().isKeyboard()) ContextInput.KEYBOARD else ContextInput.MOUSE,
                              (int)this.mX,
                              (int)this.mY,
                              if (activeWidget != null) activeWidget.x else 0,
                              if (activeWidget != null) activeWidget.y else 0,
                              this.width,
                              this.height,
                              this.width,
                              this.height
                           )
                        )
                        this.provideContext(var17)
                     val var19: Boolean
                     if (var17.isNotEmpty()) {
                        Popups.INSTANCE.openContextMenuPopup(var17, true)
                        var19 = true
                     } else {
                        var19 = false
                     }

                     return var19
                  }
               }

               return super.onClick(click, doubled)
            }
         }
      }
   }

   public override fun mouseReleased(click: MouseButtonEvent): Boolean {
      val global: TriState = if (this.globalInputHandler != null)
         this.globalInputHandler(click.button(), true, ContextInput.MOUSE, click.hasControlDown(), click.hasShiftDown(), click.hasAltDown()) as TriState
         else
         null
         return if (global != null && global != TriState.DEFAULT) global.getAsBoolean() else super.mouseReleased(click)
   }

   public override fun keyPressed(input: KeyEvent): Boolean {
      val global: TriState = if (this.globalInputHandler != null)
         this.globalInputHandler(input.key(), false, ContextInput.KEYBOARD, input.hasControlDown(), input.hasShiftDown(), input.hasAltDown()) as TriState
         else
         null
         if (global != null && global != TriState.DEFAULT) {
         return global.getAsBoolean()
      } else {
         val contextTypes: java.util.List = ContextType.Companion
            .getRelevantContext(input.key(), ContextInput.KEYBOARD, input.hasControlDown(), input.hasShiftDown(), input.hasAltDown())
            if (contextTypes.isEmpty()) {
            return super.keyPressed(input)
         } else {
            val activeWidget: PopupWidget = this.activeWidget()
            if (activeWidget != null) {
               for (var15 in contextTypes) {
                  if (var15 == ContextType.Companion.CONTEXT_KEYBOARD) {
                     PopupWidget.Api.popImmediate()
                     val var10001: java.util.List = this.children()
                     val var9: java.util.Iterator = var10001.iterator()

                     var var20: Any
                     while (true) {
                        if (var9.hasNext()) {
                           val `element$iv`: Any = var9.next()
                           if (!(`element$iv` as GuiEventListener).isMouseOver(this.mX, this.mY)) {
                              continue
                           }

                           var20 = `element$iv`
                           break
                        }

                        var20 = null
                        break
                     }

                     this.setHoveredElement(var20 as GuiEventListener)
                     val var18: ContextResultBuilder = ContextProvider.Companion
                        .empty(
                           Position(
                              if (Minecraft.getInstance().getLastInputType().isKeyboard()) ContextInput.KEYBOARD else ContextInput.MOUSE,
                              (int)this.mX,
                              (int)this.mY,
                              activeWidget.x,
                              activeWidget.y,
                              this.width,
                              this.height,
                              this.width,
                              this.height
                           )
                        )
                        this.provideContext(var18)
                     val var21: Boolean
                     if (var18.isNotEmpty()) {
                        Popups.INSTANCE.openContextMenuPopup(var18, true)
                        var21 = true
                     } else {
                        var21 = false
                     }

                     return var21
                  }
               }

               return super.keyPressed(input)
            } else {
               var bl: Boolean = false
               val inputCtx: ContextInput = if (Minecraft.getInstance().getLastInputType().isKeyboard()) ContextInput.KEYBOARD else ContextInput.MOUSE

               for (contextType in contextTypes) {
                  bl = bl
                     || this.handleContext(contextType, Position(inputCtx, (int)this.mX, (int)this.mY, 0, 0, this.width, this.height, this.width, this.height))
                  }

               val var10000: Boolean
               if (bl) {
                  var10000 = true
               } else {
                  val var16: Boolean = super.keyPressed(input)
                  if (!var16 && contextTypes.contains(ContextType.Companion.BACK) && this.parent is ConfigScreen) {
                     this.onClose()
                     var10000 = true
                  } else {
                     var10000 = var16
                  }
               }

               return var10000
            }
         }
      }
   }

   public override fun keyReleased(input: KeyEvent): Boolean {
      val global: TriState = if (this.globalInputHandler != null)
         this.globalInputHandler(input.key(), true, ContextInput.KEYBOARD, input.hasControlDown(), input.hasShiftDown(), input.hasAltDown()) as TriState
         else
         null
         return if (global != null && global != TriState.DEFAULT) global.getAsBoolean() else super.keyReleased(input)
   }

   public override fun handleContext(contextType: ContextType, position: Position): Boolean {
      val var10000: Boolean
      if (contextType == ContextType.Companion.CONTEXT_KEYBOARD || contextType == ContextType.Companion.CONTEXT_MOUSE) {
         val builder: ContextResultBuilder = ContextProvider.Companion.empty(position)
         this.provideContext(builder)
         if (builder.isNotEmpty()) {
            Popups.openContextMenuPopup$default(Popups.INSTANCE, builder, false, 2, null)
            var10000 = true
         } else {
            var10000 = false
         }
      } else if (contextType == ContextType.Companion.FIND) {
         if (this.searchField != null) {
            var var10001: NavigableTextFieldWidget = this.searchField
            if (this.searchField == null) {
               Intrinsics.throwUninitializedPropertyAccessException("searchField")
               var10001 = null
            }

            this.setFocused(var10001 as GuiEventListener)
            var10000 = true
         } else {
            var10000 = false
         }
      } else if (contextType == ContextType.Companion.SEARCH) {
         if (this.sidebar.needsSidebar()) {
            Popups.INSTANCE.openGotoPopup$fzzy_config(this.sidebar.getAnchors(), this.sidebar.getAnchorWidth(), this.height)
            var10000 = true
         } else {
            var10000 = false
         }
      } else if (contextType == ContextType.Companion.INFO) {
         Popups.INSTANCE.openInfoPopup$fzzy_config(this)
         var10000 = true
      } else if (contextType == ContextType.Companion.SAVE) {
         this.manager.apply(false)
         var10000 = true
      } else if (contextType == ContextType.Companion.UNDO) {
         this.manager.revertLast()
         var10000 = true
      } else if (contextType == ContextType.Companion.FULL_EXIT) {
         this.shiftClose()
         var10000 = true
      } else {
         var10000 = this.configList.handleContext(contextType, position)
      }

      return var10000
   }

   public override fun provideContext(builder: ContextResultBuilder) {
      val var10000: Any = this.getHoveredElement()
      if (var10000 != null) {
         var var6: ContextProvider = (ContextProvider)var10000
         if (var10000 !is ContextProvider) {
            var6 = null
         }

         var6 = var6
         if (var6 != null) {
            var6.provideContext(builder)
         }
      }

      val save: ContextAction.Builder = ContextAction.Builder(FcText.INSTANCE.translate("fc.button.save") as Component, { it: Position ->
         `this$0`.manager.apply(false)
         true
      }).active({ 
         `this$0`.manager.hasChanges()
      }).icon(TextureDeco.INSTANCE.CONTEXT_SAVE)
      val find: ContextAction.Builder = ContextAction.Builder(FcText.INSTANCE.translate("fc.config.search") as Component, { it: Position ->
         val var10000: java.lang.Boolean
         if (`this$0`.searchField != null) {
            var var10001: NavigableTextFieldWidget = `this$0`.searchField
            if (`this$0`.searchField == null) {
               Intrinsics.throwUninitializedPropertyAccessException("searchField")
               var10001 = null
            }

            `this$0`.setFocused(var10001 as GuiEventListener)
            var10000 = true
         } else {
            var10000 = false
         }

         var10000
      }).icon(TextureDeco.INSTANCE.CONTEXT_FIND)
      builder.add("config", ContextType.Companion.SAVE, save)
      builder.add("config", ContextType.Companion.FIND, find)
   }

   @JvmStatic
   fun `initFooter$setColor`(`this$0`: ConfigScreen, entries: Int) {
      if (entries > 0) {
         var var10000: NavigableTextFieldWidget = `this$0`.searchField
         if (`this$0`.searchField == null) {
            Intrinsics.throwUninitializedPropertyAccessException("searchField")
            var10000 = null
         }

         var10000.setTextColor(-1)
      } else if (entries == 0) {
         var var2: NavigableTextFieldWidget = `this$0`.searchField
         if (`this$0`.searchField == null) {
            Intrinsics.throwUninitializedPropertyAccessException("searchField")
            var2 = null
         }

         var2.setTextColor(-43691)
      } else {
         var var3: NavigableTextFieldWidget = `this$0`.searchField
         if (`this$0`.searchField == null) {
            Intrinsics.throwUninitializedPropertyAccessException("searchField")
            var3 = null
         }

         var3.setTextColor(-256)
      }
   }
}
