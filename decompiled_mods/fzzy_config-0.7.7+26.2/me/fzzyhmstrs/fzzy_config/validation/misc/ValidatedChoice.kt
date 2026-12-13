package me.fzzyhmstrs.fzzy_config.validation.misc

import java.util.ArrayList
import java.util.function.BiFunction
import java.util.function.Consumer
import java.util.function.Predicate
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.Ref.IntRef
import me.fzzyhmstrs.fzzy_config.entry.EntryHandler
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.screen.entry.WidgetEntry
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutClickableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomPressableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.internal.NavigableTextFieldWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedChoiceList
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.peanuuutz.tomlkt.TomlElement
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nValidatedChoice.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedChoice.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedChoice\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,537:1\n777#2:538\n873#2,2:539\n1#3:541\n*S KotlinDebug\n*F\n+ 1 ValidatedChoice.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedChoice\n*L\n324#1:538\n324#1:539,2\n*E\n"])
public open class ValidatedChoice<T> @JvmOverloads  public constructor(defaultValue: Any,
      choices: List<Any>,
      handler: EntryHandler<Any>,
      translationProvider: BiFunction<Any, String, MutableComponent> = { t: Any, var1: java.lang.String ->
            FcText.INSTANCE.transLit(t, java.lang.String.valueOf(t))
         },
      descriptionProvider: BiFunction<Any, String, Component> = { t: Any, var1: java.lang.String ->
            FcText.INSTANCE.descLit(t, "")
         },
      widgetType: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedChoice.WidgetType = ValidatedChoice.WidgetType.POPUP
   ) : ValidatedField(defaultValue, null, 2),
   EntryOpener {
   private final val choices: List<Any>
   private final val handler: EntryHandler<Any>
   private final val widgetType: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedChoice.WidgetType
   private final val entryTranslationProvider: BiFunction<Any, String, MutableComponent>
   private final val entryDescriptionProvider: BiFunction<Any, String, Component>

   init {
      this.choices = choices
      this.handler = handler
      this.widgetType = widgetType
      this.entryTranslationProvider = translationProvider
      this.entryDescriptionProvider = descriptionProvider
      if (!this.choices.contains(defaultValue)) {
         throw IllegalStateException("Default value [$defaultValue] of ValidatedChoices not within valid choice lists [${this.choices}]")
      } else if (this.choices.isEmpty()) {
         throw IllegalStateException("ValidatedChoice can't have empty choice list")
      }
   }

   public constructor(defaultValue: Any,
      choices: List<Any>,
      handler: EntryHandler<Any>,
      widgetType: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedChoice.WidgetType
   ) : this((T)defaultValue, choices, handler, { t: Any, var1: java.lang.String ->
         FcText.INSTANCE.transLit(t, java.lang.String.valueOf(t))
      }, { t: Any, var1: java.lang.String ->
         FcText.INSTANCE.descLit(t, "")
      }, widgetType)
   @JvmOverloads
   public constructor(choices: List<Any>,
      handler: EntryHandler<Any>,
      translationProvider: BiFunction<Any, String, MutableComponent> = { t: Any, var1: java.lang.String ->
            FcText.INSTANCE.transLit(t, java.lang.String.valueOf(t))
         },
      descriptionProvider: BiFunction<Any, String, Component> = { t: Any, var1: java.lang.String ->
            FcText.INSTANCE.descLit(t, java.lang.String.valueOf(t))
         },
      widgetType: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedChoice.WidgetType = ValidatedChoice.WidgetType.POPUP
   ) : this((T)choices.get(0), choices, handler, translationProvider, descriptionProvider, widgetType)
   public constructor(choices: List<Any>, handler: EntryHandler<Any>, widgetType: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedChoice.WidgetType) : this(
         (T)choices.get(0), choices, handler, widgetType
      )
   public constructor(handler: EntryHandler<Any>, vararg choice: Any) : this(ArraysKt.toList(choice), handler, null, null, null, 28, null)
   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Any> {
      var errors: ValidationResult
      try {
         val var6: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Error(s) found deserializing choice [$fieldName]")
         errors = ValidationResult.Companion
            .ofMutable(ValidationResult.Companion.attachTo(this.handler.deserializeEntry(toml, fieldName, (byte)65), var6).get(), var6)
         } catch (var5: java.lang.Throwable) {
         errors = ValidationResult.Companion
            .error(this.getStoredValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing choice [$fieldName]", var5)
         }

      return errors
   }

   @Internal
   public override fun serialize(input: Any): ValidationResult<TomlElement> {
      return this.handler.serializeEntry((T)input, (byte)1)
   }

   @Internal
   public override fun validateEntry(input: Any, type: ValidationType): ValidationResult<Any> {
      return ValidationResult.Companion.also$default(
         ValidationResult.Companion,
         this.handler.validateEntry((T)input, type),
         this.choices.contains(input),
         ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
         "[$input] not a valid choice: [${this.choices}]",
         null,
         8,
         null
      )
   }

   public open fun instanceEntry(): ValidatedChoice<Any> {
      return ValidatedField.copyProvidersTo(
         this,
         ValidatedChoice<>(this.copyStoredValue(), this.choices, this.handler, this.entryTranslationProvider, this.entryDescriptionProvider, this.widgetType)
      )
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      if (input == null) {
         return false
      } else {
         var var2: Boolean
         try {
            val var10000: Class = input.getClass()
            val var10001: Any = this.getDefaultValue()
            var2 = var10000 == var10001.getClass() && this.validateEntry((T)input, EntryValidator.ValidationType.STRONG).isValid()
         } catch (var4: java.lang.Throwable) {
            var2 = false
         }

         return var2
      }
   }

   public override fun copyValue(input: Any): Any {
      return this.handler.copyValue((T)input)
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<Any>): AbstractWidget {
      var var10000: AbstractWidget
      when (ValidatedChoice.WhenMappings.$EnumSwitchMapping$0[this.widgetType.ordinal()]) {
         1 -> var10000 = ValidatedChoice.ChoicePopupButtonWidget(Translatable.translation$default(this, null, 1, null) as Component, choicePredicate)
         2 -> var10000 = ValidatedChoice.CyclingOptionsWidget<>(choicePredicate, this)
         3 -> {
            val layout: LayoutWidget = LayoutWidget.Builder().paddingBoth(0).spacingBoth(0).clampWidth(110).build()
            val var3: java.util.Iterator = this.choices.iterator()
            var var4: Int = 0

            while (var3.hasNext()) {
               layout.add("choice${var4++}", ValidatedChoice.ChoiceOptionWidget<Object>(var3.next(), 110, { c: Any ->
                  !(c == `this$0`.get())
               }, this, { it: Any ->
                  `this$0`.accept(it)
               }) as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_CENTER)
            }

            var10000 = LayoutClickableWidget(0, 0, 110, 20 * this.choices.size(), layout).withNarrationAppender({ builder: NarrationElementOutput ->
               val var10001: NarratedElementType = NarratedElementType.TITLE
               val var10002: FcText = FcText.INSTANCE
               val var2: Array<Any> = arrayOfNulls(1)
               val var10006: Any = `this$0`.entryTranslationProvider.apply((T)`this$0`.get(), `this$0`.translationKey())
               var2[0] = var10006
               builder.add(var10001, var10002.translate("fc.validated_field.current", var2).append(". ") as Component)
            })
            break
         }
         4 -> var10000 = ValidatedChoice.ChoiceScrollablePopupButtonWidget(Translatable.translation$default(this, null, 1, null) as Component, choicePredicate)
         else -> throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   @Internal
   public override fun open(args: List<String>) {
      openPopup$default(this, Translatable.translation$default(this, null, 1, null) as Component, null, null, null, null, 30, null)
   }

   public override fun toString(): String {
      return "Validated Choice[value=${this.getStoredValue()}, choices=${this.choices}]"
   }

   @JvmOverloads
   public fun toChoiceList(
      selectedChoices: List<Any> = CollectionsKt.emptyList(),
      widgetType: ValidatedChoiceList.WidgetType = if (this.widgetType === ValidatedChoice.WidgetType.POPUP)
            ValidatedChoiceList.WidgetType.POPUP
            else
            ValidatedChoiceList.WidgetType.INLINE
   ): ValidatedChoiceList<Any> {
      return ValidatedChoiceList<>(selectedChoices, this.choices, this.handler, this.entryTranslationProvider, this.entryDescriptionProvider, widgetType)
   }

   private fun openPopup(
      name: Component,
      choicePredicate: ChoiceValidator<Any> = ChoiceValidator.Companion.any(),
      choiceOptionRunnable: Runnable = { 
         },
      xPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center(),
      yPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center()
   ) {
      val var10000: Font = Minecraft.getInstance().font
      val textRenderer: Font = var10000
      val buttonWidth: IntRef = IntRef()
      buttonWidth.element = 86
      val spec: java.lang.Iterable = this.choices
      val entryList: java.util.Collection = ArrayList()

      for (`element$iv$iv` in spec) {
         if (choicePredicate.validateEntry(`element$iv$iv`, EntryValidator.ValidationType.STRONG).isValid()) {
            entryList.add(`element$iv$iv`)
         }
      }

      val choices: java.util.List = entryList as java.util.List
      val var18: java.util.List = ArrayList()

      for (var22 in choices) {
         buttonWidth.element = Math.max(
            buttonWidth.element, textRenderer.width(this.entryTranslationProvider.apply((T)var22, this.translationKey()) as FormattedText)
         )
      }

      if (choices.size() <= 6) {
         buttonWidth.element += 10
      }

      val var20: java.util.Iterator = choices.iterator()
      var var23: Int = 0

      while (var20.hasNext()) {
         var18.add(
            { list: DynamicListWidget, var6: Int ->
               val button: ValidatedChoice.ChoiceOptionWidget = ValidatedChoice.ChoiceOptionWidget<>(`$const`, `$buttonWidth`.element, { c: Any ->
                  !(c == `this$0`.get())
               }, `this$0`, { it: Any ->
                  `this$0`.accept(it)
                  `$choiceOptionRunnable`.run()
                  PopupWidget.Api.pop()
               })
               val var10000: Any = `this$0`.entryTranslationProvider.apply((T)`$const`, `this$0`.translationKey())
               val n: MutableComponent = var10000 as MutableComponent
               val var10: Any = `this$0`.entryDescriptionProvider.apply((T)`$const`, `this$0`.descriptionKey())
               WidgetEntry(
                  list,
                  "choice$`$index`",
                  Translatable.Utils.createResult$default(
                     Translatable.Utils, n as Component, (if (!((var10 as Component).getString() == "")) var10 else null) as Component, null, 4, null
                  ),
                  20,
                  (T)(button as NarratableEntry)
               )
            }
         )
      }

      var var21: Int = buttonWidth.element
      val var33: DynamicListWidget.ListSpec
      if (var18.size() > 6) {
         var21 += 10
         var33 = DynamicListWidget.ListSpec(0, 4, 0, 0, 0, false, "fc.narrator.position.entry", 56, null)
      } else {
         var33 = DynamicListWidget.ListSpec(0, -6, 0, 0, 0, false, "fc.narrator.position.entry", 56, null)
      }

      val var10002: Minecraft = Minecraft.getInstance()
      val var26: DynamicListWidget = DynamicListWidget(var10002, var18, 0, 0, var21, 120, var33)
      val var28: PopupWidget.Builder = PopupWidget.Builder(name, 0, 0, 6, null)
      var28.add("choice_list", var26 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT)
      if (var18.size() > 6) {
         val var35: Font = Minecraft.getInstance().font
         val var30: NavigableTextFieldWidget = NavigableTextFieldWidget(var35, var21, 20, FcText.INSTANCE.EMPTY)
         var30.setMaxLength(100)
         var30.setValue("")
         var30.setResponder({ s: java.lang.String ->
            openPopup$setColor(`$searchField`, `$entryList`.search(s))
         })
         var30.setTooltip(Tooltip.create(FcText.INSTANCE.translate("fc.config.search.desc") as Component))
         var28.add("choice_search", var30 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_JUSTIFY_WEAK)
      }

      var28.positionX(xPosition)
      var28.positionY(yPosition)
      val var10001: FcText = FcText.INSTANCE
      val var31: Array<Any> = arrayOfNulls(1)
      val var10005: Any = this.entryTranslationProvider.apply(this.get(), this.translationKey())
      var31[0] = var10005
      var28.additionalNarration(var10001.translate("fc.validated_field.current", var31) as Component)
      PopupWidget.Api.push$default(PopupWidget.Api, var28.build(), null, null, 6, null)
   }

   @JvmOverloads
   open fun ValidatedChoice(
      defaultValue: T,
      choices: MutableList<T>,
      handler: EntryHandler<T>,
      translationProvider: BiFunction<T, java.lang.String, MutableComponent>,
      descriptionProvider: BiFunction<T, java.lang.String, Component>
   ) {
      this(defaultValue, choices, handler, translationProvider, descriptionProvider, null, 32, null)
   }

   @JvmOverloads
   open fun ValidatedChoice(
      defaultValue: T, choices: MutableList<T>, handler: EntryHandler<T>, translationProvider: BiFunction<T, java.lang.String, MutableComponent>
   ) {
      this(defaultValue, choices, handler, translationProvider, null, null, 48, null)
   }

   @JvmOverloads
   open fun ValidatedChoice(defaultValue: T, choices: MutableList<T>, handler: EntryHandler<T>) {
      this(defaultValue, choices, handler, null, null, null, 56, null)
   }

   @JvmOverloads
   open fun ValidatedChoice(
      choices: MutableList<T>,
      handler: EntryHandler<T>,
      translationProvider: BiFunction<T, java.lang.String, MutableComponent>,
      descriptionProvider: BiFunction<T, java.lang.String, Component>
   ) {
      this(choices, handler, translationProvider, descriptionProvider, null, 16, null)
   }

   @JvmOverloads
   open fun ValidatedChoice(choices: MutableList<T>, handler: EntryHandler<T>, translationProvider: BiFunction<T, java.lang.String, MutableComponent>) {
      this(choices, handler, translationProvider, null, null, 24, null)
   }

   @JvmOverloads
   open fun ValidatedChoice(choices: MutableList<T>, handler: EntryHandler<T>) {
      this(choices, handler, null, null, null, 28, null)
   }

   @JvmOverloads
   fun toChoiceList(selectedChoices: MutableList<T>): ValidatedChoiceList<T> {
      toChoiceList$default(this, selectedChoices, null, 2, null)
   }

   @JvmOverloads
   fun toChoiceList(): ValidatedChoiceList<T> {
      toChoiceList$default(this, null, null, 3, null)
   }

   @JvmStatic
   fun `openPopup$setColor`(searchField: NavigableTextFieldWidget, entries: Int) {
      if (entries > 0) {
         searchField.setTextColor(-1)
      } else {
         searchField.setTextColor(-43691)
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedChoice.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedChoice.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedChoice$ChoiceOptionWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,537:1\n1#2:538\n*E\n"])
   private class ChoiceOptionWidget<T>(thisVal: Any, width: Int, activePredicate: Predicate<Any>, entry: ValidatedChoice<Any>, valueApplier: Consumer<Any>)
      : CustomPressableWidget {
      private final val thisVal: Any
      private final val activePredicate: Predicate<Any>
      private final val entry: ValidatedChoice<Any>
      private final val valueApplier: Consumer<Any>

      init {
         val var10005: Any = entry.entryTranslationProvider.apply((T)thisVal, entry.translationKey())
         super(0, 0, width, 20, var10005 as Component)
         this.thisVal = (T)thisVal
         this.activePredicate = activePredicate
         this.entry = entry
         this.valueApplier = valueApplier
         val var6: Any = this.entry.entryDescriptionProvider.apply(this.thisVal, this.entry.descriptionKey())
         val var10000: Component = (if (!((var6 as Component).getString() == "")) var6 else null) as Component
         if (var10000 != null) {
            this.setTooltip(Tooltip.create(var10000))
         }
      }

      public override fun renderCustom(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
         this.active = this.activePredicate.test(this.thisVal)
         super.renderCustom(context, x, y, width, height, mouseX, mouseY, delta)
      }

      protected open fun createNarrationMessage(): MutableComponent {
         val var10000: Any = this.entry.entryTranslationProvider.apply(this.thisVal, this.entry.translationKey())
         return var10000 as MutableComponent
      }

      public override fun onPress() {
         this.valueApplier.accept(this.thisVal)
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedChoice.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedChoice.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedChoice$ChoicePopupButtonWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,537:1\n1#2:538\n777#3:539\n873#3,2:540\n*S KotlinDebug\n*F\n+ 1 ValidatedChoice.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedChoice$ChoicePopupButtonWidget\n*L\n412#1:539\n412#1:540,2\n*E\n"])
   private inner class ChoicePopupButtonWidget(name: Component, choicePredicate: ChoiceValidator<Any>) : CustomPressableWidget(
         0, 0, 110, 20, FcText.INSTANCE.empty() as Component
      ) {
      private final val name: Component
      private final val choicePredicate: ChoiceValidator<Any>

      init {
         this.name = name
         this.choicePredicate = choicePredicate
         this.constructTooltip()
      }

      public open fun getMessage(): Component {
         val var10000: Any = ValidatedChoice.this.entryTranslationProvider.apply(ValidatedChoice.this.get(), ValidatedChoice.this.translationKey())
         return var10000 as Component
      }

      protected override fun updateWidgetNarration(builder: NarrationElementOutput) {
         builder.add(NarratedElementType.TITLE, FcText.INSTANCE.translate("fc.validated_field.current", this.getMessage()).append(". ") as Component)
      }

      private fun constructTooltip() {
         var totalText: Component = FcText.INSTANCE.descLit(ValidatedChoice.this, "")
         var var10000: Component = if (!(totalText.getString() == "")) totalText else null
         val text1: MutableComponent = if (var10000 != null) var10000.copy() else null
         totalText = ValidatedChoice.this.entryDescriptionProvider.apply(ValidatedChoice.this.get(), ValidatedChoice.this.descriptionKey())
         val text2: Component = if (!(totalText.getString() == "")) totalText else null
         if (text1 != null) {
            val var9: MutableComponent = if (text2 != null) text1.append(FcText.INSTANCE.lit("; ") as Component).append(text2) else text1
            var10000 = var9 as Component
         } else {
            var10000 = text2
            if (text2 == null) {
               var10000 = FcText.INSTANCE.empty() as Component
            }
         }

         if (!(var10000.getString() == "")) {
            this.setTooltip(Tooltip.create(var10000))
         }
      }

      public override fun onPress() {
         val builder: PopupWidget.Builder = PopupWidget.Builder(this.name, 0, 0, 2, null)
         val var10000: Font = Minecraft.getInstance().font
         val textRenderer: Font = var10000
         var buttonWidth: Int = 86
         val index: java.lang.Iterable = ValidatedChoice.this.choices
         val var8: java.util.Collection = ArrayList()

         for (`element$iv$iv` in index) {
            if (this.choicePredicate.validateEntry((T)`element$iv$iv`, EntryValidator.ValidationType.STRONG).isValid()) {
               var8.add(`element$iv$iv`)
            }
         }

         for (var18 in var8 as java.util.List) {
            buttonWidth = Math.max(
               buttonWidth,
               textRenderer.width(ValidatedChoice.this.entryTranslationProvider.apply((T)var18, ValidatedChoice.this.translationKey()) as FormattedText)
            )
         }

         buttonWidth = Math.max(150, buttonWidth + 4)
         val var16: java.util.Iterator = (var8 as java.util.List).iterator()
         var var19: Int = 0

         while (var16.hasNext()) {
            builder.add("choice${var19++}", ValidatedChoice.ChoiceOptionWidget<Object>(var16.next(), buttonWidth, { c: Any ->
               !(c == `this$0`.get())
            }, ValidatedChoice.this, { it: Any ->
               `this$0`.accept(it)
               `this$1`.constructTooltip()
               PopupWidget.Api.pop()
            }) as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_CENTER)
         }

         builder.positionX(PopupWidget.Builder.Positioners.popupContext({ w: Int ->
            `this$0`.getX() + `this$0`.width / 2 - w / 2
         }))
         builder.positionY(PopupWidget.Builder.Positioners.popupContext({ it: Int ->
            `this$0`.getY() - 20
         }))
         val var24: FcText = FcText.INSTANCE
         val var17: Array<Any> = arrayOfNulls(1)
         val var10005: Any = ValidatedChoice.this.entryTranslationProvider.apply(ValidatedChoice.this.get(), ValidatedChoice.this.translationKey())
         var17[0] = var10005
         builder.additionalNarration(var24.translate("fc.validated_field.current", var17) as Component)
         PopupWidget.Api.push$default(PopupWidget.Api, builder.build(), null, null, 6, null)
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedChoice.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedChoice.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedChoice$ChoiceScrollablePopupButtonWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,537:1\n1#2:538\n*E\n"])
   private inner class ChoiceScrollablePopupButtonWidget(name: Component, choicePredicate: ChoiceValidator<Any>) : CustomPressableWidget(
         0, 0, 110, 20, FcText.INSTANCE.empty() as Component
      ) {
      private final val name: Component
      private final val choicePredicate: ChoiceValidator<Any>

      init {
         this.name = name
         this.choicePredicate = choicePredicate
         this.constructTooltip()
      }

      public open fun getMessage(): Component {
         val var10000: Any = ValidatedChoice.this.entryTranslationProvider.apply(ValidatedChoice.this.get(), ValidatedChoice.this.translationKey())
         return var10000 as Component
      }

      protected override fun updateWidgetNarration(builder: NarrationElementOutput) {
         builder.add(NarratedElementType.TITLE, FcText.INSTANCE.translate("fc.validated_field.current", this.getMessage()).append(". ") as Component)
      }

      private fun constructTooltip() {
         var totalText: Component = FcText.INSTANCE.descLit(ValidatedChoice.this, "")
         var var10000: Component = if (!(totalText.getString() == "")) totalText else null
         val text1: MutableComponent = if (var10000 != null) var10000.copy() else null
         totalText = ValidatedChoice.this.entryDescriptionProvider.apply(ValidatedChoice.this.get(), ValidatedChoice.this.descriptionKey())
         val text2: Component = if (!(totalText.getString() == "")) totalText else null
         if (text1 != null) {
            val var9: MutableComponent = if (text2 != null) text1.append(FcText.INSTANCE.lit("; ") as Component).append(text2) else text1
            var10000 = var9 as Component
         } else {
            var10000 = text2
            if (text2 == null) {
               var10000 = FcText.INSTANCE.empty() as Component
            }
         }

         if (!(var10000.getString() == "")) {
            this.setTooltip(Tooltip.create(var10000))
         }
      }

      public override fun onPress() {
         ValidatedChoice.this.openPopup(this.name, this.choicePredicate, { 
            `this$0`.constructTooltip()
         }, PopupWidget.Builder.Positioners.popupContext({ w: Int ->
            `this$0`.getX() + `this$0`.width / 2 - w / 2
         }), PopupWidget.Builder.Positioners.popupContext({ it: Int ->
            `this$0`.getY() - 72
         }))
      }
   }

   @Internal
   public companion object {
      @JvmOverloads
      public fun <T> translate(suffix: String = ""): BiFunction<T, String, MutableComponent> {
         return if (suffix.length() == 0) { t: Any, u: java.lang.String ->
            FcText.INSTANCE.translatable("$u.$t")
         } else { t: Any, u: java.lang.String ->
            FcText.INSTANCE.translatable("$u.$t.$`$suffix`")
         }
      }

      @JvmOverloads
      fun <T> translate(): BiFunction<T, java.lang.String, MutableComponent> {
         translate$default(this, null, 1, null)
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedChoice.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedChoice.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedChoice$CyclingOptionsWidget\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,537:1\n777#2:538\n873#2,2:539\n1#3:541\n*S KotlinDebug\n*F\n+ 1 ValidatedChoice.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedChoice$CyclingOptionsWidget\n*L\n500#1:538\n500#1:539,2\n*E\n"])
   private class CyclingOptionsWidget<T>(choicePredicate: ChoiceValidator<Any>, entry: ValidatedChoice<Any>) : CustomPressableWidget {
      private final val entry: ValidatedChoice<Any>
      private final val choices: List<Any>

      init {
         val var10005: Any = entry.entryTranslationProvider.apply((T)entry.get(), entry.translationKey())
         super(0, 0, 110, 20, var10005 as Component)
         this.entry = entry
         val `$this$filter$iv`: java.lang.Iterable = this.entry.choices
         val `destination$iv$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv` in `$this$filter$iv`) {
            if (choicePredicate.validateEntry(`element$iv$iv`, EntryValidator.ValidationType.STRONG).isValid()) {
               `destination$iv$iv`.add(`element$iv$iv`)
            }
         }

         this.choices = `destination$iv$iv` as MutableList<T>
         this.constructTooltip()
      }

      private fun constructTooltip() {
         var totalText: Component = FcText.INSTANCE.descLit(this.entry, "")
         var var10000: Component = if (!(totalText.getString() == "")) totalText else null
         val text1: MutableComponent = if (var10000 != null) var10000.copy() else null
         totalText = this.entry.entryDescriptionProvider.apply(this.entry.get(), this.entry.descriptionKey())
         val text2: Component = if (!(totalText.getString() == "")) totalText else null
         if (text1 != null) {
            val var9: MutableComponent = if (text2 != null) text1.append(FcText.INSTANCE.lit("; ") as Component).append(text2) else text1
            var10000 = var9 as Component
         } else {
            var10000 = text2
            if (text2 == null) {
               var10000 = FcText.INSTANCE.empty() as Component
            }
         }

         if (!(var10000.getString() == "")) {
            this.setTooltip(Tooltip.create(var10000))
         }
      }

      protected open fun createNarrationMessage(): MutableComponent {
         val var10000: FcText = FcText.INSTANCE
         val var1: Array<Any> = arrayOfNulls(1)
         val var10004: MutableComponent = this.entry.entryTranslationProvider.apply(this.entry.get(), this.entry.translationKey()).append(". ")
         var1[0] = var10004
         return var10000.translate("fc.validated_field.current", var1)
      }

      public override fun onPress() {
         val var3: Int = this.choices.indexOf(this.entry.get()) + 1
         val var10000: Int = if (var3.intValue() < this.choices.size()) var3 else null
         val newConst: Any = this.choices.get(var10000 ?: 0)
         this.message = this.entry.entryTranslationProvider.apply((T)newConst, this.entry.translationKey()) as Component
         this.entry.accept((T)newConst)
         this.constructTooltip()
      }
   }

   public enum class WidgetType {
      POPUP,
      CYCLING,
      INLINE,
      SCROLLABLE;

      @JvmStatic
      fun getEntries(): EnumEntries<ValidatedChoice.WidgetType> {
         $ENTRIES
      }
   }
}
