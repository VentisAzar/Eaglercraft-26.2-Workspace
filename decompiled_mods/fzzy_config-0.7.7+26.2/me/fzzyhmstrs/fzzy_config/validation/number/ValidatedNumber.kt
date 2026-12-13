package me.fzzyhmstrs.fzzy_config.validation.number

import java.text.DecimalFormat
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier
import kotlin.enums.EnumEntries
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutClickableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds
import me.fzzyhmstrs.fzzy_config.screen.widget.ValidationBackedNumberFieldWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomPressableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.KeyEvent
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.sounds.SoundManager
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier
import net.minecraft.util.Mth
import net.minecraft.util.Util
import org.jetbrains.annotations.ApiStatus.Internal

public sealed class ValidatedNumber<T extends java.lang.Number & java.lang.Comparable<? super T>> protected constructor(defaultValue: Any,
   minValue: Any,
   maxValue: Any,
   widgetType: me.fzzyhmstrs.fzzy_config.validation.number.ValidatedNumber.WidgetType
) : ValidatedField(defaultValue, null, 2) {
   protected final val minValue: Any
   protected final val maxValue: Any
   protected final val widgetType: me.fzzyhmstrs.fzzy_config.validation.number.ValidatedNumber.WidgetType

   protected final var format: DecimalFormat?
      internal set

   init {
      this.minValue = (T)minValue
      this.maxValue = (T)maxValue
      this.widgetType = widgetType
      if (this.minValue.compareTo(this.maxValue) >= 0) {
         throw IllegalStateException("Min value ${this.minValue} can't be >= Max value ${this.maxValue}")
      }
   }

   protected abstract var increment: Any?
      internal final set

   @Internal
   public open fun correctEntry(input: Any, type: ValidationType): ValidationResult<Any> {
      if ((input as java.lang.Comparable).compareTo(this.minValue) < 0) {
         return ValidationResult.Companion.error$default(
            ValidationResult.Companion,
            this.minValue,
            ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
            "Validated number [$input] below the valid range [${this.minValue}] to [${this.maxValue}]",
            null,
            8,
            null
         )
      } else {
         return if ((input as java.lang.Comparable).compareTo(this.maxValue) > 0)
            ValidationResult.Companion.error$default(
               ValidationResult.Companion,
               this.maxValue,
               ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
               "Validated number [$input] above the valid range [${this.minValue}] to [${this.maxValue}]",
               null,
               8,
               null
            )
            else
            ValidationResult.Companion.success((T)input)
         }
   }

   @Internal
   public open fun validateEntry(input: Any, type: ValidationType): ValidationResult<Any> {
      if ((input as java.lang.Comparable).compareTo(this.minValue) < 0) {
         return ValidationResult.Companion.error$default(
            ValidationResult.Companion,
            input,
            ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
            "Validated number [$input] below the valid range [${this.minValue}] to [${this.maxValue}]",
            null,
            8,
            null
         )
      } else {
         return if ((input as java.lang.Comparable).compareTo(this.maxValue) > 0)
            ValidationResult.Companion.error$default(
               ValidationResult.Companion,
               input,
               ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
               "Validated number [$input] above the valid range [${this.minValue}] to [${this.maxValue}]",
               null,
               8,
               null
            )
            else
            ValidationResult.Companion.success((T)input)
         }
   }

   protected abstract fun convert(input: Double): ValidationResult<Any> {
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<Any>): AbstractWidget {
      var var10000: AbstractWidget
      when (ValidatedNumber.WhenMappings.$EnumSwitchMapping$0[this.widgetType.ordinal()]) {
         1 -> {
            val var6: ValidatedNumber.ConfirmButtonSliderWidget = ValidatedNumber.ConfirmButtonSliderWidget<>(
               this, this.increment, this.minValue, this.maxValue, choicePredicate, { d: java.lang.Double ->
                  `this$0`.convert(d).get() as java.lang.Number
               }, { it: java.lang.Number ->
                  `this$0`.setAndUpdate((T)it)
               }
            )
            if (this.format != null) {
               var6.setFormat(this.format)
            }

            var10000 = var6
            break
         }
         2 -> {
            val var2: ValidatedNumber.ConfirmButtonTextFieldWidget = ValidatedNumber.ConfirmButtonTextFieldWidget(
               this, choicePredicate, this.validator(), { it: java.lang.Number ->
                  `this$0`.setAndUpdate((T)it)
               }, 0, false, 0.0, 112, null
            )
            if (this.format != null) {
               var2.setFormat(this.format)
            }

            var10000 = var2 as AbstractWidget
            break
         }
         3 -> var10000 = this.prepareTextboxWithButtons(choicePredicate, this.increment)
         else -> throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   @Internal
   public override fun description(fallback: String?): MutableComponent {
      return if (PortingUtils.INSTANCE.langKeyExists(this.descriptionKey())) super.description(fallback) else this.genericDescription()
   }

   private fun genericDescription(): MutableComponent {
      return if (this.minValue.compareTo(this.minBound()) == 0)
         (
            if (this.maxValue.compareTo(this.maxBound()) == 0)
               FcText.INSTANCE.translate("fc.validated_field.number.desc.fallback.any")
               else
               FcText.INSTANCE.translate("fc.validated_field.number.desc.fallback.min", this.maxValue)
         )
         else
         (
            if (this.maxValue.compareTo(this.maxBound()) == 0)
               FcText.INSTANCE.translate("fc.validated_field.number.desc.fallback.max", this.minValue)
               else
               FcText.INSTANCE.translate("fc.validated_field.number.desc.fallback", this.minValue, this.maxValue)
         )
      }

   public override fun hasDescription(): Boolean {
      return true
   }

   protected override fun trySetFromString(input: String?) {
      if (input != null) {
         val var10000: java.lang.Double = StringsKt.toDoubleOrNull(input)
         if (var10000 != null) {
            val var10001: java.lang.Number = this.convert(var10000).getOrNull()
            if (var10001 != null) {
               this.trySet(var10001)
            }
         }
      }
   }

   @Internal
   protected abstract fun minBound(): Any {
   }

   @Internal
   protected abstract fun maxBound(): Any {
   }

   protected fun validator(): Function<Double, ValidationResult<Any>> {
      return { d: java.lang.Double ->
         val mutable: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Number validation found errors")
         ValidationResult.Companion
            .ofMutable(
               ValidationResult.Companion
                  .attachTo(
                     `this$0`.correctEntry(ValidationResult.Companion.<T>attachTo(`this$0`.convert(d), mutable).get(), EntryValidator.ValidationType.STRONG),
                     mutable
                  )
                  .get(),
               mutable
            )
         }
   }

   private fun prepareTextboxWithButtons(choicePredicate: ChoiceValidator<Any>, incr: Any?): AbstractWidget {
      val increment: Double = if (incr != null)
         incr.doubleValue()
         else
         Math.max(
            (this.maxValue.doubleValue() - this.minValue.doubleValue()) / 100.0,
            if (prepareTextboxWithButtons$isIntType(this))
               Math.max(1.0, prepareTextboxWithButtons$split(this.maxValue.doubleValue() - this.minValue.doubleValue()))
               else
               Math.min(1.0, prepareTextboxWithButtons$split(this.maxValue.doubleValue() - this.minValue.doubleValue()))
         )
         val layout: LayoutWidget = LayoutWidget.Companion.builder().paddingW(0).paddingH(0).spacingW(0).spacingH(0).build()
      val var7: ValidatedNumber.ConfirmButtonTextFieldWidget = ValidatedNumber.ConfirmButtonTextFieldWidget<>(
         this, choicePredicate, this.validator(), { it: java.lang.Number ->
            `this$0`.setAndUpdate((T)it)
         }, 99, false, increment
      )
      if (this.format != null) {
         var7.setFormat(this.format)
      }

      layout.add("textbox", var7 as LayoutElement, LayoutWidget.Position.Impl.LEFT, LayoutWidget.Position.Impl.ALIGN_LEFT_AND_JUSTIFY)
      layout.add(
         "up",
         CustomButtonWidget.Companion
            .builder(
               FcText.INSTANCE.translate("fc.button.up") as Component,
               { it: CustomButtonWidget ->
                  `this$0`.setAndUpdate(
                     (T)`this$0`.convert(
                           Mth.clamp(
                              (`this$0`.get() as java.lang.Number).doubleValue() + `$increment`,
                              `this$0`.minValue.doubleValue(),
                              `this$0`.maxValue.doubleValue()
                           )
                        )
                        .get()
                  )
               }
            )
            .noMessage()
            .narrationAppender({ builder: NarrationElementOutput ->
               `$numberWidget`.appendValueNarrations(builder)
            })
            .size(11, 10)
            .active(!(this.maxValue == this.minValue))
            .textures(TextureIds.INSTANCE.INCREMENT_UP, TextureIds.INSTANCE.INCREMENT_UP_DISABLED, TextureIds.INSTANCE.INCREMENT_UP_HIGHLIGHTED)
            .build() as LayoutElement,
         LayoutWidget.Position.Impl.RIGHT,
         LayoutWidget.Position.Impl.ALIGN_RIGHT,
         LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
      )
      layout.add(
         "down",
         CustomButtonWidget.Companion
            .builder(
               FcText.INSTANCE.translate("fc.button.down") as Component,
               { it: CustomButtonWidget ->
                  `this$0`.setAndUpdate(
                     (T)`this$0`.convert(
                           Mth.clamp(
                              (`this$0`.get() as java.lang.Number).doubleValue() - `$increment`,
                              `this$0`.minValue.doubleValue(),
                              `this$0`.maxValue.doubleValue()
                           )
                        )
                        .get()
                  )
               }
            )
            .noMessage()
            .size(11, 10)
            .active(!(this.maxValue == this.minValue))
            .textures(TextureIds.INSTANCE.INCREMENT_DOWN, TextureIds.INSTANCE.INCREMENT_DOWN_DISABLED, TextureIds.INSTANCE.INCREMENT_DOWN_HIGHLIGHTED)
            .build() as LayoutElement,
         LayoutWidget.Position.Impl.BELOW,
         LayoutWidget.Position.Impl.ALIGN_RIGHT,
         LayoutWidget.Position.Impl.VERTICAL_TO_LEFT_EDGE
      )
      return LayoutClickableWidget(0, 0, 110, 20, layout)
   }

   @JvmStatic
   fun <T extends java.lang.Number & java.lang.Comparable<? super T>> `prepareTextboxWithButtons$isIntType`(`this$0`: ValidatedNumber<T>): Boolean {
      `this$0`.maxValue is Int || `this$0`.maxValue is java.lang.Long || `this$0`.maxValue is java.lang.Short || `this$0`.maxValue is java.lang.Byte
   }

   @JvmStatic
   fun `prepareTextboxWithButtons$split`(range: Double): Double {
      var d: Double = range

      while (d < 16.0) {
         d *= 100.0
      }

      d = Math.rint(d)
      if ((int)d % 16 == 0) range / 16.0 else (if ((int)d % 12 == 0) range / 12.0 else range / 10.0)
   }

   public companion object {
      public fun <T, F : ValidatedNumber<T>> F.withIncrement(increment: T): F {
         `$this$withIncrement`.increment = increment as java.lang.Number
         return (F)`$this$withIncrement`
      }

      public fun <T, F : ValidatedNumber<T>> F.setFormat(format: DecimalFormat): F {
         `$this$setFormat`.format = format
         return (F)`$this$setFormat`
      }
   }

   protected class ConfirmButtonSliderWidget<T extends java.lang.Number>(wrappedValue: Supplier<Any>,
      incr: Any?,
      minValue: Any,
      maxValue: Any,
      validator: ChoiceValidator<Any>,
      converter: Function<Double, Any>,
      valueApplier: Consumer<Any>
   ) : CustomPressableWidget(0, 0, 110, 20, FcText.INSTANCE.lit(wrappedValue.get().toString()) as Component) {
      private final val wrappedValue: Supplier<Any>
      private final val minValue: Any
      private final val maxValue: Any
      private final val validator: ChoiceValidator<Any>
      private final val converter: Function<Double, Any>
      private final val valueApplier: Consumer<Any>
      private final var DECIMAL_FORMAT: DecimalFormat
      private final var confirmActive: Boolean
      private final var cachedWrappedValue: Any
      private final var value: Any
      private final val increment: Double
      private final var isValid: Boolean

      init {
         this.wrappedValue = wrappedValue
         this.minValue = (T)minValue
         this.maxValue = (T)maxValue
         this.validator = validator
         this.converter = converter
         this.valueApplier = valueApplier
         val var8: Any = Util.make(DecimalFormat("#.##"), { p0: Any ->
            `$tmp0`(p0)
         })
         this.DECIMAL_FORMAT = var8 as DecimalFormat
         val var10001: FcText = FcText.INSTANCE
         val var10002: java.lang.String = this.DECIMAL_FORMAT.format(this.wrappedValue.get())
         this.setMessage(var10001.lit(var10002) as Component)
         var var9: Any = this.wrappedValue.get()
         this.cachedWrappedValue = (T)var9
         var9 = this.wrappedValue.get()
         this.value = (T)var9
         this.increment = if (incr != null)
            incr.doubleValue()
            else
            Math.max(
               (this.maxValue.doubleValue() - this.minValue.doubleValue()) / 102.0,
               if (this.isIntType())
                  Math.max(1.0, this.split(this.maxValue.doubleValue() - this.minValue.doubleValue()))
                  else
                  Math.min(1.0, this.split(this.maxValue.doubleValue() - this.minValue.doubleValue()))
            )
            val var11: ChoiceValidator = this.validator
         val var12: Any = this.wrappedValue.get()
         this.isValid = var11.validateEntry(var12, EntryValidator.ValidationType.STRONG).isValid()
      }

      public fun setFormat(format: DecimalFormat) {
         this.DECIMAL_FORMAT = format
      }

      private fun split(range: Double): Double {
         var d: Double = range

         while (d < 16.0) {
            d *= 100.0
         }

         d = Math.rint(d)
         return if ((int)d % 16 == 0) range / 16.0 else (if ((int)d % 12 == 0) range / 12.0 else range / 10.0)
      }

      private fun isIntType(): Boolean {
         return this.maxValue is Int || this.maxValue is java.lang.Long || this.maxValue is java.lang.Short || this.maxValue is java.lang.Byte
      }

      private fun isChanged(): Boolean {
         return !(this.value == this.wrappedValue.get())
      }

      private fun getTexture(): Identifier {
         return if (this.isFocused()) HIGHLIGHTED_TEXTURE else TEXTURE
      }

      private fun getHandleTexture(): Identifier {
         return if (!this.isHovered && !this.isFocused()) HANDLE_TEXTURE else HANDLE_HIGHLIGHTED_TEXTURE
      }

      protected override fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
         val var10000: Any = this.wrappedValue.get()
         val testValue: java.lang.Number = var10000 as java.lang.Number
         if (!(this.cachedWrappedValue == var10000 as java.lang.Number)) {
            this.value = (T)testValue
            this.cachedWrappedValue = (T)testValue
            val var10001: FcText = FcText.INSTANCE
            val var10002: java.lang.String = this.DECIMAL_FORMAT.format(this.value)
            this.setMessage(var10001.lit(var10002) as Component)
         }

         this.confirmActive = this.isChanged() && this.isValid
         val var9: Minecraft = Minecraft.getInstance()
         RenderUtil.INSTANCE.drawTex(context, this.getTexture(), this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.alpha)
         RenderUtil.INSTANCE
            .drawTex(
               context,
               this.getHandleTexture(),
               this.getX()
                  + (int)(Mth.inverseLerp(this.value.doubleValue(), this.minValue.doubleValue(), this.maxValue.doubleValue()) * (double)(this.width - 8)),
               this.getY(),
               8,
               this.getHeight()
            )
            val var10: Font = var9.font
         this.drawScrollableText(context, var10, 2, -1)
      }

      public fun drawScrollableText(context: GuiGraphicsExtractor, textRenderer: Font, xMargin: Int, color: Int) {
         this.drawScrollableText(context, textRenderer, this.getX(), this.getY(), this.width, this.height, xMargin, color)
      }

      protected open fun createNarrationMessage(): MutableComponent {
         val var10000: FcText = FcText.INSTANCE
         val var1: Array<Any> = arrayOfNulls(1)
         val var10004: Component = this.message
         var1[0] = var10004
         return var10000.translatable("gui.narrate.slider", var1)
      }

      protected override fun updateWidgetNarration(builder: NarrationElementOutput) {
         builder.add(NarratedElementType.TITLE, this.createNarrationMessage() as Component)
         if (this.active) {
            if (this.isFocused()) {
               builder.add(
                  NarratedElementType.USAGE,
                  arrayOf(
                     FcText.INSTANCE.translate("fc.validated_field.number.slider.usage"),
                     FcText.INSTANCE.translate("fc.validated_field.number.slider.usage2")
                  )
               )
            } else {
               builder.add(NarratedElementType.USAGE, FcText.INSTANCE.translate("fc.validated_field.number.slider.usage.unfocused") as Component)
            }
         }
      }

      public override fun onKey(event: KeyEvent): Boolean {
         val bl: Boolean = event.isLeft()
         if (!bl && !event.isRight()) {
            return false
         } else {
            val f: Double = if (bl) -this.increment else this.increment
            this.setValue(Mth.clamp(this.value.doubleValue() + f, this.minValue.doubleValue(), this.maxValue.doubleValue()))
            this.isValid = this.validator.validateEntry(this.value, EntryValidator.ValidationType.STRONG).isValid()
            if (this.isChanged() && this.isValid) {
               this.cachedWrappedValue = this.value
               this.valueApplier.accept(this.value)
               this.confirmActive = this.isChanged() && this.isValid
            }

            return true
         }
      }

      private fun setValueFromMouse(mouseX: Double) {
         this.setValue(
            Mth.clampedMap((mouseX - (double)(this.getX() + 4)) / (double)(this.width - 8), 0.0, 1.0, this.minValue.doubleValue(), this.maxValue.doubleValue())
         )
      }

      private fun setValue(value: Double) {
         val var10001: Any = this.converter.apply(value)
         this.value = (T)var10001
         val var3: FcText = FcText.INSTANCE
         val var10002: java.lang.String = this.DECIMAL_FORMAT.format(this.value)
         this.setMessage(var3.lit(var10002) as Component)
      }

      public override fun onMouse(event: MouseEvent): Boolean {
         this.setValueFromMouse(event.x())
         return true
      }

      public override fun onMouseDrag(event: MouseEvent): Boolean {
         this.setValueFromMouse(event.x())
         return true
      }

      public open fun playDownSound(soundManager: SoundManager) {
      }

      public override fun onMouseRelease(event: MouseEvent): Boolean {
         this.isValid = this.validator.validateEntry(this.value, EntryValidator.ValidationType.STRONG).isValid()
         if (this.isChanged() && this.isValid) {
            this.cachedWrappedValue = this.value
            this.valueApplier.accept(this.value)
            this.confirmActive = this.isChanged() && this.isValid
         }

         super.playDownSound(Minecraft.getInstance().getSoundManager())
         return true
      }

      public companion object {
         private final val TEXTURE: Identifier
         private final val HIGHLIGHTED_TEXTURE: Identifier
         private final val HANDLE_TEXTURE: Identifier
         private final val HANDLE_HIGHLIGHTED_TEXTURE: Identifier
      }
   }

   protected class ConfirmButtonTextFieldWidget<T extends java.lang.Number>(wrappedValue: Supplier<Any>,
      choiceValidator: ChoiceValidator<Any>,
      validationProvider: Function<Double, ValidationResult<Any>>,
      valueApplier: Consumer<Any>,
      width: Int = 110,
      renderStatus: Boolean = true,
      increment: Double = 0.0
   ) : ValidationBackedNumberFieldWidget(width, 20, wrappedValue, choiceValidator, validationProvider, valueApplier, renderStatus, increment)

   public enum class WidgetType {
      SLIDER,
      TEXTBOX,
      TEXTBOX_WITH_BUTTONS;

      @JvmStatic
      fun getEntries(): EnumEntries<ValidatedNumber.WidgetType> {
         $ENTRIES
      }
   }
}
