package me.fzzyhmstrs.fzzy_config.screen.widget

import com.mojang.brigadier.suggestion.Suggestions
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.screen.PopupController
import me.fzzyhmstrs.fzzy_config.screen.SuggestionWindowListener
import me.fzzyhmstrs.fzzy_config.screen.SuggestionWindowProvider
import me.fzzyhmstrs.fzzy_config.screen.internal.SuggestionWindow
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent

@SourceDebugExtension(["SMAP\nSuggestionBackedTextFieldWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SuggestionBackedTextFieldWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/SuggestionBackedTextFieldWidget\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,209:1\n31#2:210\n31#2:211\n*S KotlinDebug\n*F\n+ 1 SuggestionBackedTextFieldWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/SuggestionBackedTextFieldWidget\n*L\n117#1:210\n139#1:211\n*E\n"])
public class SuggestionBackedTextFieldWidget(width: Int,
      height: Int,
      wrappedValue: Supplier<String>,
      choiceValidator: ChoiceValidator<String>,
      validator: EntryValidator<String>,
      applier: Consumer<String>,
      suggestionProvider: me.fzzyhmstrs.fzzy_config.screen.widget.SuggestionBackedTextFieldWidget.SuggestionProvider,
      closePopup: Boolean
   ) : ValidationBackedTextFieldWidget(width, height, wrappedValue, choiceValidator, validator, applier),
   SuggestionWindowProvider {
   private final val suggestionProvider: me.fzzyhmstrs.fzzy_config.screen.widget.SuggestionBackedTextFieldWidget.SuggestionProvider
   private final val closePopup: Boolean
   private final var pendingSuggestions: CompletableFuture<Suggestions>?
   private final var lastSuggestionText: String
   private final var shownText: String
   private final var window: SuggestionWindow?
   private final var closeWindow: Boolean
   private final var needsUpdating: Boolean
   private final var suggestionWindowListener: SuggestionWindowListener?

   init {
      this.suggestionProvider = suggestionProvider
      this.closePopup = closePopup
      this.lastSuggestionText = ""
      this.shownText = ""
   }

   public constructor(width: Int,
      height: Int,
      wrappedValue: Supplier<String>,
      choiceValidator: ChoiceValidator<String>,
      validator: EntryValidator<String>,
      applier: Consumer<String>,
      suggestionProvider: me.fzzyhmstrs.fzzy_config.screen.widget.SuggestionBackedTextFieldWidget.SuggestionProvider
   ) : this(width, height, wrappedValue, choiceValidator, validator, applier, suggestionProvider, true)
   public override fun addListener(listener: SuggestionWindowListener) {
      this.suggestionWindowListener = listener
   }

   protected override fun isValidTest(s: String): Boolean {
      if (!(s == this.lastSuggestionText)) {
         this.pendingSuggestions = this.suggestionProvider.getSuggestions(s, this.getCursorPosition(), this.getChoiceValidator())
         this.lastSuggestionText = s
      }

      return super.isValidTest(s)
   }

   public override fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      val var10000: Any = this.getWrappedValue().get()
      val testValue: java.lang.String = var10000 as java.lang.String
      if (!(this.getCachedWrappedValue() == var10000 as java.lang.String) || this.needsUpdating) {
         this.needsUpdating = false
         this.setStoredValue(testValue)
         this.setCachedWrappedValue(testValue)
         this.setValue(this.getStoredValue())
      }

      if (this.isChanged() && this.getLastChangedTime() != 0L && !this.ongoingChanges()) {
         this.getApplier().accept(this.getStoredValue())
      }

      super.extractWidgetRenderState(context, mouseX, mouseY, delta)
      if (this.isValid()) {
         if (this.ongoingChanges()) {
            RenderUtil.INSTANCE.drawTex(context, TextureIds.INSTANCE.ENTRY_ONGOING, this.getX() + this.width - 20, this.getY(), 20, 20)
         } else {
            RenderUtil.INSTANCE.drawTex(context, TextureIds.INSTANCE.ENTRY_OK, this.getX() + this.width - 20, this.getY(), 20, 20)
         }
      } else {
         RenderUtil.INSTANCE.drawTex(context, TextureIds.INSTANCE.ENTRY_ERROR, this.getX() + this.width - 20, this.getY(), 20, 20)
      }

      if (this.pendingSuggestions != null && this.pendingSuggestions.isDone()) {
         val suggestions: Suggestions = if (this.pendingSuggestions != null) this.pendingSuggestions.get() else null
         if (suggestions != null && !suggestions.isEmpty() && !(this.shownText == this.lastSuggestionText)) {
            this.shownText = this.lastSuggestionText
            this.addSuggestionWindow(suggestions)
         }
      }

      if (this.window != null) {
         val var9: Any = Minecraft.getInstance().gui.screen()
         if (var9 != null) {
            var var10: PopupController = (PopupController)var9
            if (var9 !is PopupController) {
               var10 = null
            }

            var10 = var10
            if (var10 != null) {
               var10.suggestionWindow = this.window
            }
         }
      }
   }

   private fun addSuggestionWindow(suggestions: Suggestions) {
      val applier: Consumer = { s: java.lang.String ->
         try {
            `this$0`.getApplier().accept(s)
            `this$0`.needsUpdating = true
         } catch (var3: java.lang.Throwable) {
         }
      }
      val closer: Consumer = { it: SuggestionWindow ->
         `this$0`.closeWindow = true
      }
      val var10001: SuggestionWindow.Companion = SuggestionWindow.Companion
      val var10002: Int = this.getX()
      val var10003: Int = this.getY()
      val var10005: java.lang.String = this.getValue()
      this.window = var10001.createSuggestionWindow(var10002, var10003, suggestions, var10005, this.getCursorPosition(), applier, closer)
      if (this.suggestionWindowListener != null) {
         this.suggestionWindowListener.setSuggestionWindowElement(this as GuiEventListener)
      }
   }

   public open fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
      val bl: Boolean = if (this.window != null)
         this.window.mouseClicked((int)click.x(), (int)click.y(), click.button())
         else
         super.mouseClicked(click, doubled)
         if (this.closeWindow) {
         this.pendingSuggestions = null
         this.window = null
         val var10000: Any = Minecraft.getInstance().gui.screen()
         if (var10000 != null) {
            var var6: PopupController = (PopupController)var10000
            if (var10000 !is PopupController) {
               var6 = null
            }

            var6 = var6
            if (var6 != null) {
               var6.suggestionWindow = null
            }
         }

         if (this.suggestionWindowListener != null) {
            this.suggestionWindowListener.setSuggestionWindowElement(null)
         }

         this.closeWindow = false
      }

      return bl || super.mouseClicked(click, doubled)
   }

   public open fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
      return if (this.window != null)
         this.window.mouseScrolled((int)mouseX, (int)mouseY, verticalAmount)
         else
         super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
      }

   public open fun isMouseOver(mouseX: Double, mouseY: Double): Boolean {
      return super.isMouseOver(mouseX, mouseY) || this.window != null && this.window.isMouseOver((int)mouseX, (int)mouseY)
   }

   public open fun keyPressed(input: KeyEvent): Boolean {
      val bl: Boolean = if (this.window != null) this.window.keyPressed(input.input(), input.scancode(), input.modifiers()) else super.keyPressed(input)
      if (this.closeWindow) {
         this.pendingSuggestions = null
         this.window = null
         if (this.suggestionWindowListener != null) {
            this.suggestionWindowListener.setSuggestionWindowElement(null)
         }

         this.closeWindow = false
      }

      if (input.isConfirmation() || input.isCycleFocus() && bl) {
         this.pushChanges()
         if (this.closePopup) {
            PopupWidget.Api.pop()
         }
      }

      return bl || super.keyPressed(input)
   }

   public fun pushChanges() {
      if (this.isChanged() && !this.needsUpdating) {
         this.getApplier().accept(this.getStoredValue())
      }
   }

   public fun interface SuggestionProvider {
      public abstract fun getSuggestions(s: String, cursor: Int, choiceValidator: ChoiceValidator<String>): CompletableFuture<Suggestions> {
      }
   }
}
