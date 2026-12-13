package me.fzzyhmstrs.fzzy_config.validation.collection

import java.util.ArrayList
import java.util.function.BiFunction
import java.util.function.Function
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.entry.Entry
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.screen.SuggestionWindowListener
import me.fzzyhmstrs.fzzy_config.screen.SuggestionWindowProvider
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.ContainerObjectSelectionList
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

internal class ListListWidget<T>(entryList: List<Entry<Any, *>>,
      entrySupplier: Entry<Any, *>,
      entryValidator: BiFunction<ListListWidget<Any>, me.fzzyhmstrs.fzzy_config.validation.collection.ListListWidget.ListEntry<Any>?, ChoiceValidator<Any>>
   ) : ContainerObjectSelectionList(Minecraft.getInstance(), 144, 160, 0, 22),
   SuggestionWindowListener {
   private final var suggestionWindowElement: GuiEventListener?

   public fun getRawList(skip: me.fzzyhmstrs.fzzy_config.validation.collection.ListListWidget.ListEntry<Any>? = null): List<Any> {
      val list: java.util.List = ArrayList()

      for (var10000 in this.children()) {
         val e: ListListWidget.ListEntry = var10000 as ListListWidget.ListEntry
         if (var10000 as ListListWidget.ListEntry is ListListWidget.ExistingEntry && !(var10000 as ListListWidget.ListEntry == skip)) {
            list.add((e as ListListWidget.ExistingEntry).get())
         }
      }

      return CollectionsKt.toList(list)
   }

   public fun getList(): List<Any> {
      val list: java.util.List = ArrayList()

      for (var10000 in this.children()) {
         val e: ListListWidget.ListEntry = var10000 as ListListWidget.ListEntry
         if (var10000 as ListListWidget.ListEntry is ListListWidget.ExistingEntry
            && ((var10000 as ListListWidget.ListEntry) as ListListWidget.ExistingEntry).isValid()) {
            list.add((e as ListListWidget.ExistingEntry).get())
         }
      }

      return CollectionsKt.toList(list)
   }

   public override fun setSuggestionWindowElement(element: GuiEventListener?) {
      this.suggestionWindowElement = element
   }

   protected open fun extractListSeparators(context: GuiGraphicsExtractor) {
   }

   protected open fun extractListBackground(context: GuiGraphicsExtractor) {
   }

   public open fun getRowWidth(): Int {
      return 134
   }

   public open fun getRowLeft(): Int {
      return this.getX()
   }

   protected open fun scrollBarX(): Int {
      return this.getX() + this.width - 6
   }

   private fun makeVisible(entry: me.fzzyhmstrs.fzzy_config.validation.collection.ListListWidget.ListEntry<Any>) {
      this.scrollToEntry(entry as net.minecraft.client.gui.components.AbstractSelectionList.Entry)
   }

   public open fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
      return this.suggestionWindowElement != null && this.suggestionWindowElement.mouseClicked(click, doubled) || super.mouseClicked(click, doubled)
   }

   public open fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
      return (
            if (this.suggestionWindowElement != null)
               this.suggestionWindowElement.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
               else
               this.getChildAt(mouseX, mouseY).filter({ p0: Any ->
                  `$tmp0`(p0)
               }).isPresent()
         )
         || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
      }

   public open fun keyPressed(input: KeyEvent): Boolean {
      return this.suggestionWindowElement != null && this.suggestionWindowElement.keyPressed(input) || super.keyPressed(input)
   }

   @SourceDebugExtension(["SMAP\nListListWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ListListWidget.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ListListWidget$ExcludeSelfChoiceValidator\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,214:1\n1#2:215\n*E\n"])
   internal class ExcludeSelfChoiceValidator<T>(self: me.fzzyhmstrs.fzzy_config.validation.collection.ListListWidget.ListEntry<Any>?,
      disallowed: Function<me.fzzyhmstrs.fzzy_config.validation.collection.ListListWidget.ListEntry<Any>?, List<Any>>
   ) : ChoiceValidator(ChoiceValidator.ValuesPredicate<>(null, null)) {
      private final val self: me.fzzyhmstrs.fzzy_config.validation.collection.ListListWidget.ListEntry<Any>?
      private final val disallowed: Function<me.fzzyhmstrs.fzzy_config.validation.collection.ListListWidget.ListEntry<Any>?, List<Any>>

      init {
         this.self = self
         this.disallowed = disallowed
      }

      public override fun validateEntry(input: Any, type: ValidationType): ValidationResult<Any> {
         if (this.self == null) {
            return ValidationResult.Companion.success((T)input)
         } else {
            val var3: ValidationResult = ValidationResult.Companion
               .predicated(
                  input,
                  !this.disallowed.apply(this.self).contains(input),
                  ValidationResult.Errors.INSTANCE.INVALID,
                  { b: ValidationResult.ErrorEntry.Builder ->
                     b.content("No duplicate values in a set")
                  }
               )
               this.self.isValid = var3.isValid()
            return var3
         }
      }
   }

   @SourceDebugExtension(["SMAP\nListListWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ListListWidget.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ListListWidget$ExistingEntry\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,214:1\n1#2:215\n*E\n"])
   private class ExistingEntry<T>(entry: Entry<Any, *>,
         parent: ListListWidget<Any>,
         validator: BiFunction<ListListWidget<Any>, me.fzzyhmstrs.fzzy_config.validation.collection.ListListWidget.ListEntry<Any>?, ChoiceValidator<Any>>
      )
      : ListListWidget.ListEntry<T> {
      private final val entry: Entry<Any, *>
      private final val parent: ListListWidget<Any>
      private final var clickedWidget: GuiEventListener?
      private final val entryWidget: AbstractWidget
      private final val deleteWidget: CustomButtonWidget

      init {
         this.entry = entry
         this.parent = parent
         val var10001: Entry = this.entry
         val var10002: Any = validator.apply(this.parent, this)
         val var4: AbstractWidget = var10001.widgetAndTooltipEntry(var10002 as ChoiceValidator<T>)
         if (var4 is SuggestionWindowProvider) {
            (var4 as SuggestionWindowProvider).addListener(this.parent)
         }

         this.entryWidget = var4
         this.deleteWidget = CustomButtonWidget.Companion
            .builder({ it: CustomButtonWidget ->
               ListListWidget.access$removeEntry(`this$0`.parent, `this$0`)
            })
            .textures(TextureIds.INSTANCE.DELETE, TextureIds.INSTANCE.DELETE_INACTIVE, TextureIds.INSTANCE.DELETE_HIGHLIGHTED)
            .tooltip(TextureIds.INSTANCE.DELETE_LANG as Component)
            .narrationSupplier({ var0: Boolean, var1: Supplier ->
               TextureIds.INSTANCE.DELETE_LANG
            })
            .size(20, 20)
            .build()
         }

      public fun get(): Any {
         return this.entry.get()
      }

      public open fun children(): MutableList<out GuiEventListener> {
         return CollectionsKt.mutableListOf(arrayOf(this.entryWidget, this.deleteWidget))
      }

      public open fun narratables(): MutableList<out NarratableEntry> {
         return CollectionsKt.mutableListOf(arrayOf(this.entryWidget, this.deleteWidget))
      }

      public open fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
         this.getChildAt(click.x(), click.y()).ifPresentOrElse({ p0: Any ->
            `$tmp0`(p0)
         }, { 
            `this$0`.clickedWidget = null
         })
         return super.mouseClicked(click, doubled)
      }

      public open fun mouseReleased(click: MouseButtonEvent): Boolean {
         if (this.clickedWidget != null) {
            val var2: Boolean = if (this.clickedWidget != null) this.clickedWidget.mouseReleased(click) else super.mouseReleased(click)
            this.clickedWidget = null
            return var2
         } else {
            return super.mouseReleased(click)
         }
      }

      public open fun extractContent(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, hovered: Boolean, tickDelta: Float) {
         this.entryWidget.setPosition(this.getX(), this.getY())
         this.entryWidget.extractRenderState(context, mouseX, mouseY, tickDelta)
         this.deleteWidget.setPosition(this.getX() + 114, this.getY())
         this.deleteWidget.extractRenderState(context, mouseX, mouseY, tickDelta)
      }
   }

   public abstract class ListEntry<T> : net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry<ListListWidget.ListEntry<T>> {
      public final var isValid: Boolean = true
         internal set
   }

   private class NewEntry<T>(entrySupplier: Entry<Any, *>,
         parent: ListListWidget<Any>,
         validator: BiFunction<ListListWidget<Any>, me.fzzyhmstrs.fzzy_config.validation.collection.ListListWidget.ListEntry<Any>?, ChoiceValidator<Any>>
      )
      : ListListWidget.ListEntry<T> {
      private final val entrySupplier: Entry<Any, *>
      private final val parent: ListListWidget<Any>
      private final val validator: BiFunction<
         ListListWidget<Any>,
         me.fzzyhmstrs.fzzy_config.validation.collection.ListListWidget.ListEntry<Any>?,
         ChoiceValidator<Any>
      >
      private final val addWidget: CustomButtonWidget

      init {
         this.entrySupplier = entrySupplier
         this.parent = parent
         this.validator = validator
         this.addWidget = CustomButtonWidget.Companion
            .builder({ it: CustomButtonWidget ->
               ListListWidget.access$removeEntry(`this$0`.parent, `this$0`)
               val var10000: ListListWidget = `this$0`.parent
               val var10003: Entry = `this$0`.entrySupplier.instanceEntry()
               ListListWidget.access$addEntry(var10000, ListListWidget.ExistingEntry<>(var10003, `this$0`.parent, `this$0`.validator))
               ListListWidget.access$addEntry(`this$0`.parent, `this$0`)
               `this$0`.parent.makeVisible(`this$0`)
            })
            .textures(TextureIds.INSTANCE.ADD, TextureIds.INSTANCE.ADD_INACTIVE, TextureIds.INSTANCE.ADD_HIGHLIGHTED)
            .tooltip(TextureIds.INSTANCE.ADD_LANG as Component)
            .narrationSupplier({ var0: Boolean, var1: Supplier ->
               TextureIds.INSTANCE.ADD_LANG
            })
            .size(20, 20)
            .build()
         }

      public open fun children(): MutableList<out GuiEventListener> {
         return CollectionsKt.mutableListOf(arrayOf(this.addWidget))
      }

      public open fun narratables(): MutableList<out NarratableEntry> {
         return CollectionsKt.mutableListOf(arrayOf(this.addWidget))
      }

      public open fun extractContent(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, hovered: Boolean, tickDelta: Float) {
         this.addWidget.setPosition(this.getX() + 114, this.getY())
         this.addWidget.extractRenderState(context, mouseX, mouseY, tickDelta)
      }
   }
}
