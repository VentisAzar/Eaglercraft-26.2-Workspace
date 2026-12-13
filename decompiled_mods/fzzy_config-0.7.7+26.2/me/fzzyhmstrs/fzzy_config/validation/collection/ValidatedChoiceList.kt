package me.fzzyhmstrs.fzzy_config.validation.collection

import java.util.ArrayList
import java.util.Comparator
import java.util.function.BiFunction
import java.util.function.Consumer
import java.util.function.Predicate
import java.util.function.Supplier
import java.util.function.UnaryOperator
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.CollectionToArray
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.Ref.IntRef
import kotlin.jvm.internal.markers.KMappedMarker
import kotlin.reflect.KAnnotatedElement
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.entry.EntryHandler
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContext
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.screen.context.ContextAction
import me.fzzyhmstrs.fzzy_config.screen.context.ContextType
import me.fzzyhmstrs.fzzy_config.screen.context.Position
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated.DecoratedOffset
import me.fzzyhmstrs.fzzy_config.screen.entry.WidgetEntry
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutClickableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureSet
import me.fzzyhmstrs.fzzy_config.screen.widget.TooltipChild
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomPressableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.internal.NavigableTextFieldWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.ValidatedLazyField
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedMapped
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.util.FormattedCharSequence
import net.peanuuutz.tomlkt.TomlArray
import net.peanuuutz.tomlkt.TomlArrayBuilder
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nValidatedChoiceList.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedChoiceList.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedChoiceList\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,508:1\n1586#2:509\n1661#2,3:510\n1#3:513\n*S KotlinDebug\n*F\n+ 1 ValidatedChoiceList.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedChoiceList\n*L\n219#1:509\n219#1:510,3\n*E\n"])
public open class ValidatedChoiceList<T> @Deprecated(message = "Use toChoiceSet from ValidatedChoice/List/Set when possible") @JvmOverloads  public constructor(defaultValues: List<
               Any
            >,
      choices: List<Any>,
      entryHandler: EntryHandler<Any>,
      translationProvider: BiFunction<Any, String, MutableComponent> = { t: Any, var1: java.lang.String ->
            FcText.INSTANCE.transLit(t, java.lang.String.valueOf(t))
         },
      descriptionProvider: BiFunction<Any, String, Component> = { t: Any, var1: java.lang.String ->
            FcText.INSTANCE.descLit(t, "")
         },
      widgetType: me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedChoiceList.WidgetType = ValidatedChoiceList.WidgetType.POPUP
   ) : ValidatedLazyField(defaultValues, { 
         CollectionsKt.emptyList()
      }),
   java.util.List<T>,
   EntryOpener,
   KMappedMarker {
   private final val choices: List<Any>
   private final val entryHandler: EntryHandler<Any>
   private final val widgetType: me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedChoiceList.WidgetType
   private final val entryTranslationProvider: BiFunction<Any, String, MutableComponent>
   private final val entryDescriptionProvider: BiFunction<Any, String, Component>
   protected open val handler: BiFunction<TomlElement, String, ValidationResult<List<Any>>>?

   init {
      this.choices = choices
      this.entryHandler = entryHandler
      this.widgetType = widgetType
      this.entryTranslationProvider = translationProvider
      this.entryDescriptionProvider = descriptionProvider
      if (!this.choices.containsAll(defaultValues)) {
         throw IllegalStateException("Default value list [$defaultValues] not within valid choice list [${this.choices}]")
      } else if (this.choices.isEmpty()) {
         throw IllegalStateException("ValidatedChoiceSet can't have empty choice list")
      } else {
         this.handler = if (this.entryHandler is ValidatedMapped) { te: TomlElement, fn: java.lang.String ->
            `this$0`.deserialize(te, fn)
         } else null
      }
   }

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<List<Any>> {
      var array: ValidationResult
      try {
         val var13: TomlArray = TomlElementKt.asTomlArray(toml)
         val e: java.util.List = ArrayList()
         val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Error(s) found deserializing choice list $fieldName")
         val var6: java.util.Iterator = var13.getContent().iterator()
         var var7: Int = 0

         while (var6.hasNext()) {
            val index: Int = var7++
            val result: ValidationResult = ValidationResult.Companion
               .attachTo(this.entryHandler.deserializeEntry(var6.next() as TomlElement, "$fieldName[$index]", (byte)65), errors)
               if (result.isValid()) {
               val candidate: Any = result.get()
               if (!this.choices.contains(candidate)) {
                  ValidationResult.ErrorEntry.Mutable.addError$default(
                     errors,
                     ValidationResult.Errors.INSTANCE.DESERIALIZATION,
                     "$fieldName[$index] is not a valid option. Options: ${this.choices}",
                     null,
                     4,
                     null
                  )
               } else {
                  e.add(index, candidate)
               }
            }
         }

         array = ValidationResult.Companion.ofMutable(e, errors)
      } catch (var12: java.lang.Throwable) {
         array = ValidationResult.Companion
            .error(
               this.getDefaultValue(),
               ValidationResult.Errors.INSTANCE.DESERIALIZATION,
               "Exception while deserializing choice list [$fieldName], using defaults",
               var12
            )
         }

      return array
   }

   @Internal
   public open fun serialize(input: List<Any>): ValidationResult<TomlElement> {
      val toml: TomlArrayBuilder = TomlArrayBuilder(0, 1, null)

      try {
         val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Error(s) found serializing choice list")

         for (entry in input) {
            val tomlEntry: ValidationResult = ValidationResult.Companion.attachTo(this.entryHandler.serializeEntry((T)entry, (byte)1), errors)
            val var10000: java.util.List
            if (entry != null) {
               var var8: java.util.List
               try {
                  var8 = ConfigApiImpl.INSTANCE.tomlAnnotations$fzzy_config((entry.getClass()::class) as KAnnotatedElement)
               } catch (var10: java.lang.Throwable) {
                  var8 = CollectionsKt.emptyList()
               }

               var10000 = var8
            } else {
               var10000 = CollectionsKt.emptyList()
            }

            toml.element(tomlEntry.get() as TomlElement, var10000)
         }

         return ValidationResult.Companion.ofMutable(toml.build(), errors)
      } catch (var11: java.lang.Throwable) {
         return ValidationResult.Companion
            .error(toml.build(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception while serializing choice list", var11)
         }
   }

   @Internal
   public override fun deserializedChanged(old: Any?, new: Any?): Boolean {
      if ((old as? java.util.List) == null) {
         return true
      } else if ((var2 as? java.util.List) == null) {
         return true
      } else if ((old as java.util.List).size() != (var2 as java.util.List).size()) {
         return true
      } else {
         val var3: java.util.Iterator = (old as java.lang.Iterable).iterator()
         val var4: Int = 0

         while (var3.hasNext()) {
            if (this.entryHandler.deserializedChanged(var3.next(), (var2 as java.util.List).get(var4++))) {
               return true
            }
         }

         return false
      }
   }

   @Internal
   public open fun correctEntry(input: List<Any>, type: ValidationType): ValidationResult<List<Any>> {
      val list: java.util.List = ArrayList()
      val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Choice List correction found errors")
      val var5: java.util.Iterator = input.iterator()
      var var6: Int = 0

      while (var5.hasNext()) {
         val index: Int = var6++
         val entry: Any = var5.next()
         val result: ValidationResult = ValidationResult.Companion.attachTo(this.entryHandler.correctEntry((T)entry, type), errors)
         if (!this.choices.contains(result.get())) {
            ValidationResult.ErrorEntry.Mutable.addError$default(
               errors,
               ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
               "Entry $entry at index [$index] is not a valid option. Options: ${this.choices}",
               null,
               4,
               null
            )
         }

         list.add(result.get())
      }

      return ValidationResult.Companion.ofMutable(list, errors)
   }

   @Internal
   public open fun validateEntry(input: List<Any>, type: ValidationType): ValidationResult<List<Any>> {
      val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Choice List validation found errors")
      val var4: java.util.Iterator = input.iterator()
      var var5: Int = 0

      while (var4.hasNext()) {
         val index: Int = var5++
         val entry: Any = var4.next()
         ValidationResult.Companion.attachTo(this.entryHandler.validateEntry((T)entry, type), errors)
         if (!this.choices.contains(entry)) {
            ValidationResult.ErrorEntry.Mutable.addError$default(
               errors,
               ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
               "Entry $entry at index [$index] is not a valid option. Options: ${this.choices}",
               null,
               4,
               null
            )
         }
      }

      return ValidationResult.Companion.ofMutable(input, errors)
   }

   public open fun instanceEntry(): ValidatedChoiceList<Any> {
      return ValidatedField.copyProvidersTo(
         this,
         ValidatedChoiceList<>(
            this.copyStoredValue(), this.choices, this.entryHandler, this.entryTranslationProvider, this.entryDescriptionProvider, this.widgetType
         )
      )
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      if (input !is java.util.List) {
         return false
      } else {
         var var2: Boolean
         try {
            var2 = this.validateEntry(input as MutableList<T>, EntryValidator.ValidationType.STRONG).isValid()
         } catch (var4: java.lang.Throwable) {
            var2 = false
         }

         return var2
      }
   }

   public open fun copyValue(input: List<Any>): List<Any> {
      val `$this$mapTo$iv$iv`: java.lang.Iterable = input
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(input, 10))

      for (`item$iv$iv` in `$this$mapTo$iv$iv`) {
         `destination$iv$iv`.add(this.entryHandler.copyValue((T)`item$iv$iv`))
      }

      return `destination$iv$iv` as MutableList<T>
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<List<Any>>): AbstractWidget {
      var var10000: AbstractWidget
      when (ValidatedChoiceList.WhenMappings.$EnumSwitchMapping$0[this.widgetType.ordinal()]) {
         1 -> {
            var10000 = CustomButtonWidget.Companion
               .builder({ b: CustomButtonWidget ->
                  `this$0`.openChoicesEditPopup(b)
               })
               .size(110, 20)
               .messageSupplier(
                  { 
                     `this$0`.provideAttachedValue(Translatable.Provider.Companion.WIDGET_TITLE, FcText.INSTANCE.translate("fc.validated_field.choice_set")) as Component
                  }
               )
               .build()
            }
         2 -> {
            val layout: LayoutWidget = LayoutWidget.Builder().paddingBoth(0).spacingBoth(0).clampWidth(110).build()
            val var3: java.util.Iterator = this.choices.iterator()
            var var4: Int = 0

            while (var3.hasNext()) {
               layout.add("choice${var4++}", ValidatedChoiceList.ChoiceWidget<Object>(var3.next(), 110, { c: Any ->
                  (`this$0`.get() as java.util.List).contains(c)
               }, this, { c: Any ->
                  val newList: java.util.List = CollectionsKt.toMutableList(`this$0`.get() as java.util.Collection)
                  if (!newList.remove(c)) {
                     newList.add(c)
                  }

                  `this$0`.accept(newList)
               }) as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_CENTER)
            }

            var10000 = LayoutClickableWidget(0, 0, 110, 20 * this.choices.size(), layout)
            break
         }
         3 -> {
            var10000 = CustomButtonWidget.Companion.builder(FcText.INSTANCE.translate("fc.validated_field.choice_set") as Component, { b: CustomButtonWidget ->
               `this$0`.openChoicesScrollableEditPopup(PopupWidget.Builder.Positioners.popupContext({ w: Int ->
                  `$b`.getX() + `$b`.getWidth() / 2 - w / 2
               }), PopupWidget.Builder.Positioners.popupContext({ it: Int ->
                  `$b`.getY() - 82
               }))
            }).size(110, 20).build()
         }
         else -> throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   @Internal
   public override fun open(args: List<String>) {
      openChoicesScrollableEditPopup$default(this, null, null, 3, null)
   }

   @Internal
   protected override fun entryDeco(): DecoratedOffset? {
      return Decorated.DecoratedOffset(TextureDeco.INSTANCE.DECO_CHOICE_LIST, 2, 2)
   }

   @Internal
   protected override fun contextActionBuilder(context: CreatorContext): MutableMap<String, MutableMap<ContextType, ContextAction.Builder>> {
      val map: java.util.Map = super.contextActionBuilder(context)
      map.put(
         "collection",
         MapsKt.mutableMapOf(
            arrayOf(
               TuplesKt.to(
                  ContextType.Companion.SELECT_ALL,
                  ContextAction.Builder(FcText.INSTANCE.translate("fc.validated_field.choice_set.select") as Component, { var1: Position ->
                     `this$0`.accept(CollectionsKt.emptyList())
                     true
                  }).withActive({ s: Supplier ->
                     { 
                        `$s`.get() as java.lang.Boolean && `this$0`.isEmpty()
                     }
                  })
               ),
               TuplesKt.to(
                  ContextType.Companion.CLEAR,
                  ContextAction.Builder(FcText.INSTANCE.translate("fc.validated_field.choice_set.deselect") as Component, { var1: Position ->
                     `this$0`.accept(CollectionsKt.emptyList())
                     true
                  }).withActive({ s: Supplier ->
                     { 
                        `$s`.get() as java.lang.Boolean && !`this$0`.isEmpty()
                     }
                  })
               )
            )
         )
      )
      return map
   }

   private fun openChoicesEditPopup(b: CustomButtonWidget) {
      val choiceListTitle: MutableComponent = FcText.INSTANCE.translate("fc.validated_field.choice_set")
      val builder: PopupWidget.Builder = PopupWidget.Builder(choiceListTitle as Component, 0, 0, 6, null)
      val var10000: Font = Minecraft.getInstance().font
      val textRenderer: Font = var10000
      var buttonWidth: Int = var10000.width(choiceListTitle as FormattedText)

      for (var7 in this.choices) {
         buttonWidth = Math.max(buttonWidth, textRenderer.width(this.entryTranslationProvider.apply((T)var7, this.translationKey()) as FormattedText) + 8)
      }

      val var10001: UnaryOperator = UnaryOperator.identity()
      builder.pushSpacing(var10001, { it: Int ->
         0
      })
      val var12: java.util.Iterator = this.choices.iterator()
      var var13: Int = 0

      while (var12.hasNext()) {
         builder.add("choice${var13++}", ValidatedChoiceList.ChoiceWidget<Object>(var12.next(), buttonWidth, { c: Any ->
            (`this$0`.get() as java.util.List).contains(c)
         }, this, { c: Any ->
            val newList: java.util.List = CollectionsKt.toMutableList(`this$0`.get() as java.util.Collection)
            if (!newList.remove(c)) {
               newList.add(c)
            }

            `this$0`.accept(newList)
         }) as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_CENTER)
      }

      builder.positionX(PopupWidget.Builder.Positioners.popupContext({ w: Int ->
         `$b`.getX() + `$b`.getWidth() / 2 - w / 2
      }))
      builder.positionY(PopupWidget.Builder.Positioners.popupContext({ it: Int ->
         `$b`.getY() - 20
      }))
      builder.popSpacing()
      PopupWidget.Builder.addDoneWidget$default(builder, null, null, 0, 7, null)
      PopupWidget.Api.push$default(PopupWidget.Api, builder.build(), null, null, 6, null)
   }

   private fun openChoicesScrollableEditPopup(
      xPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center(),
      yPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center()
   ) {
      val choiceListTitle: MutableComponent = FcText.INSTANCE.translate("fc.validated_field.choice_set")
      val var10000: Font = Minecraft.getInstance().font
      val textRenderer: Font = var10000
      val buttonWidth: IntRef = IntRef()
      buttonWidth.element = var10000.width(choiceListTitle as FormattedText)
      val entries: java.util.List = ArrayList()

      for (spec in this.choices) {
         buttonWidth.element = Math.max(
            buttonWidth.element, textRenderer.width(this.entryTranslationProvider.apply((T)spec, this.translationKey()) as FormattedText) + 8
         )
      }

      if (this.choices.size() <= 6) {
         buttonWidth.element += 10
      }

      val var13: java.util.Iterator = this.choices.iterator()
      var var15: Int = 0

      while (var13.hasNext()) {
         entries.add(
            { list: DynamicListWidget, var5: Int ->
               val button: ValidatedChoiceList.ChoiceWidget = ValidatedChoiceList.ChoiceWidget<>(`$const`, `$buttonWidth`.element, { c: Any ->
                  (`this$0`.get() as java.util.List).contains(c)
               }, `this$0`, { c: Any ->
                  val newList: java.util.List = CollectionsKt.toMutableList(`this$0`.get() as java.util.Collection)
                  if (!newList.remove(c)) {
                     newList.add(c)
                  }

                  `this$0`.accept(newList)
               })
               val var10000: Any = `this$0`.entryTranslationProvider.apply((T)`$const`, `this$0`.translationKey())
               val name: MutableComponent = var10000 as MutableComponent
               val var9: Any = `this$0`.entryDescriptionProvider.apply((T)`$const`, `this$0`.descriptionKey())
               WidgetEntry(
                  list,
                  "choice$`$index`",
                  Translatable.Utils.createResult$default(
                     Translatable.Utils, name as Component, (if (!((var9 as Component).getString() == "")) var9 else null) as Component, null, 4, null
                  ),
                  20,
                  (T)(button as NarratableEntry)
               )
            }
         )
      }

      var var14: Int = buttonWidth.element
      val var20: DynamicListWidget.ListSpec
      if (entries.size() > 6) {
         var14 += 10
         var20 = DynamicListWidget.ListSpec(0, 4, 0, 0, 0, false, "fc.narrator.position.entry", 56, null)
      } else {
         var20 = DynamicListWidget.ListSpec(0, -6, 0, 0, 0, false, "fc.narrator.position.entry", 56, null)
      }

      val var10002: Minecraft = Minecraft.getInstance()
      val var17: DynamicListWidget = DynamicListWidget(var10002, entries, 0, 0, var14, 120, var20)
      val var18: PopupWidget.Builder = PopupWidget.Builder(choiceListTitle as Component, 0, 0, 6, null)
      var18.add("choice_list", var17 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT_AND_JUSTIFY)
      if (entries.size() > 6) {
         val var22: Font = Minecraft.getInstance().font
         val var19: NavigableTextFieldWidget = NavigableTextFieldWidget(var22, var14, 20, FcText.INSTANCE.EMPTY)
         var19.setMaxLength(100)
         var19.setValue("")
         var19.setResponder({ s: java.lang.String ->
            openChoicesScrollableEditPopup$setColor(`$searchField`, `$entryList`.search(s))
         })
         var19.setTooltip(Tooltip.create(FcText.INSTANCE.translate("fc.config.search.desc") as Component))
         var18.add("choice_search", var19 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_JUSTIFY_WEAK)
      }

      var18.positionX(xPosition)
      var18.positionY(yPosition)
      PopupWidget.Builder.addDoneWidget$default(var18, null, null, 0, 7, null)
      PopupWidget.Api.push$default(PopupWidget.Api, var18.build(), null, null, 6, null)
   }

   public override fun toString(): String {
      return "Validated Choice List[enabled=${this.getStoredValue()}, choices=${this.choices}]"
   }

   public open val size: Int
      public open get() {
         return this.getStoredValue().size()
      }


   public override operator fun get(index: Int): Any {
      return (T)this.getStoredValue().get(index)
   }

   public override fun isEmpty(): Boolean {
      return this.getStoredValue().isEmpty()
   }

   public override operator fun iterator(): Iterator<Any> {
      return (java.util.Iterator<T>)this.getStoredValue().iterator()
   }

   public override fun listIterator(): ListIterator<Any> {
      return (java.util.ListIterator<T>)this.getStoredValue().listIterator()
   }

   public override fun listIterator(index: Int): ListIterator<Any> {
      return (java.util.ListIterator<T>)this.getStoredValue().listIterator(index)
   }

   public override fun subList(fromIndex: Int, toIndex: Int): List<Any> {
      return (java.util.List<T>)this.getStoredValue().subList(fromIndex, toIndex)
   }

   public override fun lastIndexOf(element: Any): Int {
      return this.getStoredValue().lastIndexOf(element)
   }

   public override fun indexOf(element: Any): Int {
      return this.getStoredValue().indexOf(element)
   }

   public override fun containsAll(elements: Collection<Any>): Boolean {
      return this.getStoredValue().containsAll(elements)
   }

   public override operator fun contains(element: Any): Boolean {
      return this.getStoredValue().contains(element)
   }

   /** @deprecated */
   @Deprecated(message = "Use toChoiceSet from ValidatedChoice/List/Set when possible")
   @JvmOverloads
   open fun ValidatedChoiceList(
      defaultValues: MutableList<T>,
      choices: MutableList<T>,
      entryHandler: EntryHandler<T>,
      translationProvider: BiFunction<T, java.lang.String, MutableComponent>,
      descriptionProvider: BiFunction<T, java.lang.String, Component>
   ) {
      this(defaultValues, choices, entryHandler, translationProvider, descriptionProvider, null, 32, null)
   }

   /** @deprecated */
   @Deprecated(message = "Use toChoiceSet from ValidatedChoice/List/Set when possible")
   @JvmOverloads
   open fun ValidatedChoiceList(
      defaultValues: MutableList<T>,
      choices: MutableList<T>,
      entryHandler: EntryHandler<T>,
      translationProvider: BiFunction<T, java.lang.String, MutableComponent>
   ) {
      this(defaultValues, choices, entryHandler, translationProvider, null, null, 48, null)
   }

   /** @deprecated */
   @Deprecated(message = "Use toChoiceSet from ValidatedChoice/List/Set when possible")
   @JvmOverloads
   open fun ValidatedChoiceList(defaultValues: MutableList<T>, choices: MutableList<T>, entryHandler: EntryHandler<T>) {
      this(defaultValues, choices, entryHandler, null, null, null, 56, null)
   }

   override fun add(element: T): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun add(index: Int, element: T) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun remove(element: Any): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addAll(elements: MutableCollection<T>): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addAll(index: Int, elements: MutableCollection<T>): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun removeAll(elements: MutableCollection<*>): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun retainAll(elements: MutableCollection<*>): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun clear() {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun set(index: Int, element: T): T {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun remove(index: Int): T {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun replaceAll(p0: UnaryOperator<T>) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun sort(p0: Comparator<in T>) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addFirst(p0: T) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addLast(p0: T) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun removeFirst(): T {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun removeLast(): T {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   @JvmStatic
   fun `openChoicesScrollableEditPopup$setColor`(searchField: NavigableTextFieldWidget, entries: Int) {
      if (entries > 0) {
         searchField.setTextColor(-1)
      } else {
         searchField.setTextColor(-43691)
      }
   }

   override fun <T> toArray(array: Array<T>): Array<T> {
      CollectionToArray.toArray(this, array)
   }

   override fun toArray(): Array<Any> {
      CollectionToArray.toArray(this)
   }

   @SourceDebugExtension(["SMAP\nValidatedChoiceList.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedChoiceList.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedChoiceList$ChoiceWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,508:1\n1#2:509\n*E\n"])
   private class ChoiceWidget<T>(thisVal: Any, width: Int, selectedPredicate: Predicate<Any>, entry: ValidatedChoiceList<Any>, valueApplier: Consumer<Any>)
      : CustomPressableWidget {
      private final val thisVal: Any
      private final val selectedPredicate: Predicate<Any>
      private final val entry: ValidatedChoiceList<Any>
      private final val valueApplier: Consumer<Any>
      protected open val textures: TextureProvider

      public final var choiceSelected: Boolean
         internal set

      init {
         val var10005: Any = entry.entryTranslationProvider.apply((T)thisVal, entry.translationKey())
         super(0, 0, width, 20, var10005 as Component)
         this.thisVal = (T)thisVal
         this.selectedPredicate = selectedPredicate
         this.entry = entry
         this.valueApplier = valueApplier
         val var6: Any = this.entry.entryDescriptionProvider.apply(this.thisVal, this.entry.descriptionKey())
         val var10000: Component = (if (!((var6 as Component).getString() == "")) var6 else null) as Component
         if (var10000 != null) {
            this.setTooltip(Tooltip.create(var10000))
         }

         this.textures = TextureSet.Quad(
            CustomPressableWidget.getTex(),
            CustomPressableWidget.getDisabled(),
            CustomPressableWidget.getHighlighted(),
            Fzzy_configKt.fcId("widget/button_disabled_highlighted")
         )
         this.choiceSelected = this.selectedPredicate.test(this.thisVal)
      }

      public override fun renderBackground(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
         this.choiceSelected = this.selectedPredicate.test(this.thisVal)
         RenderUtil.INSTANCE.drawNineSlice(context, this.textures.get(this.choiceSelected, this.isHoveredOrFocused()), x, y, width, height, this.alpha)
         if (this.choiceSelected) {
            RenderUtil.INSTANCE.drawTex(context, TextureIds.INSTANCE.ENTRY_OK, x + width - 20, y, 20, 20)
         }
      }

      public override fun renderCustom(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
         val var10000: Component = this.message
         val i: Int = this.getWidth() - 4 - (if (this.choiceSelected) 18 else 0)
         val j: Int = Minecraft.getInstance().font.width(var10000 as FormattedText)
         val l: Int = y + (this.getHeight() - Minecraft.getInstance().font.lineHeight + 1) / 2
         val var15: FormattedCharSequence
         if (j > i) {
            val var14: FcText = FcText.INSTANCE
            val var10003: Font = Minecraft.getInstance().font
            var15 = var14.trim(var10000, i, var10003)
         } else {
            var15 = var10000.getVisualOrderText()
         }

         context.text(Minecraft.getInstance().font, var15, x + 4, l, -1)
      }

      public open fun getMessage(): Component {
         val var10000: Any = this.entry.entryTranslationProvider.apply(this.thisVal, this.entry.translationKey())
         return var10000 as Component
      }

      protected open fun createNarrationMessage(): MutableComponent {
         val var3: MutableComponent
         if (this.choiceSelected) {
            val var10000: FcText = FcText.INSTANCE
            val var1: Array<Any> = arrayOfNulls(1)
            val var10004: MutableComponent = super.createNarrationMessage()
            var1[0] = var10004
            var3 = var10000.translatable("fc.validated_field.choice_set.selected", var1)
         } else {
            val var4: FcText = FcText.INSTANCE
            val var2: Array<Any> = arrayOfNulls(1)
            val var5: MutableComponent = super.createNarrationMessage()
            var2[0] = var5
            var3 = var4.translatable("fc.validated_field.choice_set.deselected", var2)
         }

         return var3
      }

      public override fun provideTooltipLines(mouseX: Int, mouseY: Int, parentSelected: Boolean, keyboardFocused: Boolean): List<Component> {
         if ((!parentSelected || !this.isFocused()) && !this.isMouseOver((double)mouseX, (double)mouseY)) {
            return TooltipChild.Companion.EMPTY
         } else {
            val var5: Any = this.entry.entryDescriptionProvider.apply(this.thisVal, this.entry.descriptionKey())
            val var10000: Component = (if (!((var5 as Component).getString() == "")) var5 else null) as Component
            if (var10000 != null) {
               val var10: java.util.List = CollectionsKt.listOf(var10000)
               if (var10 != null) {
                  return var10
               }
            }

            return TooltipChild.Companion.EMPTY
         }
      }

      public override fun onPress() {
         this.valueApplier.accept(this.thisVal)
      }
   }

   public enum class WidgetType {
      POPUP,
      INLINE,
      SCROLLABLE;

      @JvmStatic
      fun getEntries(): EnumEntries<ValidatedChoiceList.WidgetType> {
         $ENTRIES
      }
   }
}
