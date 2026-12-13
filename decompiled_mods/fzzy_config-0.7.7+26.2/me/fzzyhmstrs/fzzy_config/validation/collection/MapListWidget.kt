package me.fzzyhmstrs.fzzy_config.validation.collection

import java.util.LinkedHashMap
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

internal class MapListWidget<K, V>(entryMap: Map<Entry<Any, *>, Entry<Any, *>>,
      keySupplier: Entry<Any, *>,
      valueSupplier: Entry<Any, *>,
      entryValidator: BiFunction<
               MapListWidget<Any, Any>,
               me.fzzyhmstrs.fzzy_config.validation.collection.MapListWidget.MapEntry<Any, Any>?,
               ChoiceValidator<Any>
            >
   ) : ContainerObjectSelectionList(Minecraft.getInstance(), 268, 160, 0, 22),
   SuggestionWindowListener {
   private final var suggestionWindowElement: GuiEventListener?

   public fun getRawMap(skip: me.fzzyhmstrs.fzzy_config.validation.collection.MapListWidget.MapEntry<Any, Any>? = null): Map<Any, Any> {
      val map: java.util.Map = LinkedHashMap()

      for (var10000 in this.children()) {
         val e: MapListWidget.MapEntry = var10000 as MapListWidget.MapEntry
         if (var10000 as MapListWidget.MapEntry is MapListWidget.ExistingEntry && !(var10000 as MapListWidget.MapEntry == skip)) {
            val pair: Pair = (e as MapListWidget.ExistingEntry).get()
            map.put(pair.getFirst(), pair.getSecond())
         }
      }

      return MapsKt.toMap(map)
   }

   public override fun setSuggestionWindowElement(element: GuiEventListener?) {
      this.suggestionWindowElement = element
   }

   public fun getMap(): Map<Any, Any> {
      val map: java.util.Map = LinkedHashMap()

      for (var10000 in this.children()) {
         val e: MapListWidget.MapEntry = var10000 as MapListWidget.MapEntry
         if (var10000 as MapListWidget.MapEntry is MapListWidget.ExistingEntry
            && ((var10000 as MapListWidget.MapEntry) as MapListWidget.ExistingEntry).isValid()) {
            val pair: Pair = (e as MapListWidget.ExistingEntry).get()
            map.put(pair.getFirst(), pair.getSecond())
         }
      }

      return MapsKt.toMap(map)
   }

   protected open fun extractListSeparators(context: GuiGraphicsExtractor) {
   }

   protected open fun extractListBackground(context: GuiGraphicsExtractor) {
   }

   public open fun getRowWidth(): Int {
      return 258
   }

   public open fun getRowLeft(): Int {
      return this.getX()
   }

   protected open fun scrollBarX(): Int {
      return this.getX() + this.width - 6
   }

   private fun makeVisible(entry: me.fzzyhmstrs.fzzy_config.validation.collection.MapListWidget.MapEntry<Any, Any>) {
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

   @SourceDebugExtension(["SMAP\nMapListWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MapListWidget.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/MapListWidget$ExcludeSelfChoiceValidator\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,225:1\n1#2:226\n*E\n"])
   internal class ExcludeSelfChoiceValidator<K, V>(self: me.fzzyhmstrs.fzzy_config.validation.collection.MapListWidget.MapEntry<Any, Any>?,
      disallowed: Function<me.fzzyhmstrs.fzzy_config.validation.collection.MapListWidget.MapEntry<Any, Any>?, Map<Any, Any>>
   ) : ChoiceValidator(ChoiceValidator.ValuesPredicate<>(null, null)) {
      private final val self: me.fzzyhmstrs.fzzy_config.validation.collection.MapListWidget.MapEntry<Any, Any>?
      private final val disallowed: Function<me.fzzyhmstrs.fzzy_config.validation.collection.MapListWidget.MapEntry<Any, Any>?, Map<Any, Any>>

      init {
         this.self = self
         this.disallowed = disallowed
      }

      public override fun validateEntry(input: Any, type: ValidationType): ValidationResult<Any> {
         if (this.self == null) {
            return ValidationResult.Companion.success((K)input)
         } else {
            val var3: ValidationResult = ValidationResult.Companion
               .predicated(
                  input,
                  !this.disallowed.apply(this.self).containsKey(input),
                  ValidationResult.Errors.INSTANCE.INVALID,
                  { b: ValidationResult.ErrorEntry.Builder ->
                     b.content("No duplicate map keys")
                  }
               )
               this.self.isValid = var3.isValid()
            return var3
         }
      }
   }

   @SourceDebugExtension(["SMAP\nMapListWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MapListWidget.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/MapListWidget$ExistingEntry\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,225:1\n1#2:226\n*E\n"])
   private class ExistingEntry<K, V>(key: Entry<Any, *>,
         value: Entry<Any, *>,
         parent: MapListWidget<Any, Any>,
         keyValidator: BiFunction<
                  MapListWidget<Any, Any>,
                  me.fzzyhmstrs.fzzy_config.validation.collection.MapListWidget.MapEntry<Any, Any>?,
                  ChoiceValidator<Any>
               >
      )
      : MapListWidget.MapEntry<K, V> {
      private final val key: Entry<Any, *>
      private final val value: Entry<Any, *>
      private final val parent: MapListWidget<Any, Any>
      private final var clickedWidget: GuiEventListener?
      private final val keyWidget: AbstractWidget
      private final val valueWidget: AbstractWidget
      private final val deleteWidget: CustomButtonWidget

      init {
         this.key = key
         this.value = value
         this.parent = parent
         val var10001: Entry = this.key
         val var10002: Any = keyValidator.apply(this.parent, this)
         var var5: AbstractWidget = var10001.widgetAndTooltipEntry(var10002 as ChoiceValidator)
         if (var5 is SuggestionWindowProvider) {
            (var5 as SuggestionWindowProvider).addListener(this.parent)
         }

         this.keyWidget = var5
         var5 = this.value.widgetAndTooltipEntry(ChoiceValidator.Companion.any())
         if (var5 is SuggestionWindowProvider) {
            (var5 as SuggestionWindowProvider).addListener(this.parent)
         }

         this.valueWidget = var5
         this.deleteWidget = CustomButtonWidget.Companion
            .builder({ it: CustomButtonWidget ->
               MapListWidget.access$removeEntry(`this$0`.parent, `this$0`)
            })
            .textures(TextureIds.INSTANCE.DELETE, TextureIds.INSTANCE.DELETE_INACTIVE, TextureIds.INSTANCE.DELETE_HIGHLIGHTED)
            .tooltip(TextureIds.INSTANCE.DELETE_LANG as Component)
            .narrationSupplier({ var0: Boolean, var1: Supplier ->
               TextureIds.INSTANCE.DELETE_LANG
            })
            .size(20, 20)
            .build()
         }

      public fun get(): Pair<Any, Any> {
         return Pair(this.key.get(), this.value.get())
      }

      public open fun children(): MutableList<out GuiEventListener> {
         return CollectionsKt.mutableListOf(arrayOf(this.keyWidget, this.valueWidget, this.deleteWidget))
      }

      public open fun narratables(): MutableList<out NarratableEntry> {
         return CollectionsKt.mutableListOf(arrayOf(this.keyWidget, this.valueWidget, this.deleteWidget))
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
         this.keyWidget.setPosition(this.getX(), this.getY())
         this.keyWidget.extractRenderState(context, mouseX, mouseY, tickDelta)
         context.text(this.parent.minecraft.font, TextureIds.INSTANCE.MAP_ARROW as Component, this.getX() + 115, this.getY() + 5, -1)
         this.valueWidget.setPosition(this.getX() + 124, this.getY())
         this.valueWidget.extractRenderState(context, mouseX, mouseY, tickDelta)
         this.deleteWidget.setPosition(this.getX() + 238, this.getY())
         this.deleteWidget.extractRenderState(context, mouseX, mouseY, tickDelta)
      }
   }

   public abstract class MapEntry<K, V> : net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry<MapListWidget.MapEntry<K, V>> {
      public final var isValid: Boolean = true
         internal set
   }

   private class NewEntry<K, V>(keySupplier: Entry<Any, *>,
         valueSupplier: Entry<Any, *>,
         parent: MapListWidget<Any, Any>,
         validator: BiFunction<
                  MapListWidget<Any, Any>,
                  me.fzzyhmstrs.fzzy_config.validation.collection.MapListWidget.MapEntry<Any, Any>?,
                  ChoiceValidator<Any>
               >
      )
      : MapListWidget.MapEntry<K, V> {
      private final val keySupplier: Entry<Any, *>
      private final val valueSupplier: Entry<Any, *>
      private final val parent: MapListWidget<Any, Any>
      private final val validator: BiFunction<
         MapListWidget<Any, Any>,
         me.fzzyhmstrs.fzzy_config.validation.collection.MapListWidget.MapEntry<Any, Any>?,
         ChoiceValidator<Any>
      >
      private final val addWidget: CustomButtonWidget

      init {
         this.keySupplier = keySupplier
         this.valueSupplier = valueSupplier
         this.parent = parent
         this.validator = validator
         this.addWidget = CustomButtonWidget.Companion
            .builder({ it: CustomButtonWidget ->
               MapListWidget.access$removeEntry(`this$0`.parent, `this$0`)
               val var10000: MapListWidget = `this$0`.parent
               val var10003: Entry = `this$0`.keySupplier.instanceEntry()
               val var10004: Entry = `this$0`.valueSupplier.instanceEntry()
               MapListWidget.access$addEntry(var10000, MapListWidget.ExistingEntry<>(var10003, var10004, `this$0`.parent, `this$0`.validator))
               MapListWidget.access$addEntry(`this$0`.parent, `this$0`)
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
         this.addWidget.setPosition(this.getX() + 238, this.getY())
         this.addWidget.extractRenderState(context, mouseX, mouseY, tickDelta)
      }
   }
}
