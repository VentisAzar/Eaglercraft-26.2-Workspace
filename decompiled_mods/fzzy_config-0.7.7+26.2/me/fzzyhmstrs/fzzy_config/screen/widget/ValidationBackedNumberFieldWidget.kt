package me.fzzyhmstrs.fzzy_config.screen.widget

import java.text.DecimalFormat
import java.util.ArrayList
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

@SourceDebugExtension(["SMAP\nValidationBackedNumberFieldWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidationBackedNumberFieldWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/ValidationBackedNumberFieldWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,241:1\n1#2:242\n1586#3:243\n1661#3,3:244\n1586#3:247\n1661#3,3:248\n*S KotlinDebug\n*F\n+ 1 ValidationBackedNumberFieldWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/ValidationBackedNumberFieldWidget\n*L\n146#1:243\n146#1:244,3\n153#1:247\n153#1:248,3\n*E\n"])
public open class ValidationBackedNumberFieldWidget<T extends java.lang.Number>(width: Int,
      height: Int,
      wrappedValue: Supplier<Any>,
      choiceValidator: ChoiceValidator<Any>,
      validationProvider: Function<Double, ValidationResult<Any>>,
      applier: Consumer<Any> = { var0: java.lang.Number ->
         },
      renderStatus: Boolean = true,
      increment: Double = 0.0
   ) : EditBox(Minecraft.getInstance().font, 0, 0, width, height, FcText.INSTANCE.EMPTY),
   TooltipChild {
   private final val wrappedValue: Supplier<Any>
   private final val choiceValidator: ChoiceValidator<Any>
   private final val validationProvider: Function<Double, ValidationResult<Any>>
   private final val applier: Consumer<Any>
   private final val renderStatus: Boolean
   private final val increment: Double
   private final var cachedWrappedValue: Any
   private final var storedValue: Any
   private final var lastChangedTime: Long
   private final var isValid: Boolean
   private final var confirmActive: Boolean
   private final var error: List<Component>
   private final var format: DecimalFormat

   init {
      this.wrappedValue = wrappedValue
      this.choiceValidator = choiceValidator
      this.validationProvider = validationProvider
      this.applier = applier
      this.renderStatus = renderStatus
      this.increment = increment
      var var10001: Any = this.wrappedValue.get()
      this.cachedWrappedValue = (T)var10001
      var10001 = this.wrappedValue.get()
      this.storedValue = (T)var10001
      this.isValid = true
      this.error = CollectionsKt.emptyList()
      val `$this$format_u24lambda_u240`: ValidationBackedNumberFieldWidget = this
      val f: DecimalFormat = DecimalFormat("0")
      f.setMaximumFractionDigits(340)
      this.format = f
      this.setValue(this.wrappedValue.get().toString())
      this.setResponder({ s: java.lang.String ->
         `this$0`.isValid = `this$0`.isValidTest(s)
      })
   }

   public fun setFormat(format: DecimalFormat) {
      this.format = format
   }

   public fun isIntType(): Boolean {
      return this.storedValue is Int || this.storedValue is java.lang.Long || this.storedValue is java.lang.Short || this.storedValue is java.lang.Byte
   }

   private fun isValidChar(chr: Char): Boolean {
      return if (this.isIntType()) '0' <= chr && chr < ':' || chr == '-' else '0' <= chr && chr < ':' || chr == '.' || chr == '-'
   }

   public open fun charTyped(input: CharacterEvent): Boolean {
      val var2: Int = input.codepoint()
      if (var2 < 0 || var2 > 65535) {
         throw IllegalArgumentException("Invalid Char code: $var2")
      } else {
         return this.isValidChar((char)var2) && super.charTyped(input)
      }
   }

   private fun ongoingChanges(): Boolean {
      return System.currentTimeMillis() - this.lastChangedTime <= 350L
   }

   public open fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      val var10000: Any = this.wrappedValue.get()
      val testValue: java.lang.Number = var10000 as java.lang.Number
      if (!(this.cachedWrappedValue == var10000 as java.lang.Number)) {
         this.storedValue = (T)testValue
         this.cachedWrappedValue = (T)testValue
         this.setValue(if (this.isIntType()) this.format.format(this.storedValue.longValue()) else this.format.format(this.storedValue.doubleValue()))
      }

      if (this.isChanged() && this.lastChangedTime != 0L && !this.ongoingChanges()) {
         this.cachedWrappedValue = this.storedValue
         this.applier.accept(this.storedValue)
      }

      super.extractWidgetRenderState(context, mouseX, mouseY, delta)
      if (this.renderStatus) {
         RenderUtil.INSTANCE
            .drawTex(
               context,
               if (this.isValid)
                  (if (this.ongoingChanges()) TextureIds.INSTANCE.ENTRY_ONGOING else TextureIds.INSTANCE.ENTRY_OK)
                  else
                  TextureIds.INSTANCE.ENTRY_ERROR,
               this.getX() + this.width - 20,
               this.getY(),
               20,
               20
            )
         }
   }

   public open fun getInnerWidth(): Int {
      return super.getInnerWidth() - 11
   }

   private fun isValidTest(s: String): Boolean {
      val test: java.lang.Double = StringsKt.toDoubleOrNull(s)
      if (test == null) {
         this.error = CollectionsKt.listOf(FcText.INSTANCE.translate("fc.validated_field.number.textbox.invalid"))
         this.setTextColor(-43691)
         return false
      } else {
         val var10000: Any = this.validationProvider.apply(test)
         val result: ValidationResult = var10000 as ValidationResult
         val var35: Boolean
         if ((var10000 as ValidationResult).isError()) {
            val result2: java.util.List = ArrayList()
            result.logPlain({ s: java.lang.String, var2: java.lang.Throwable ->
               `$this_apply`.add(s)
            })
            val var16: java.lang.Iterable = result2
            val `$this$mapTo$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(result2, 10))

            for (`item$iv$iv` in var16) {
               `$this$mapTo$iv$iv`.add(FcText.INSTANCE.lit(`item$iv$iv` as java.lang.String))
            }

            this.error = `$this$mapTo$iv$iv` as MutableList<Component>
            this.setTextColor(-43691)
            var35 = false
         } else {
            this.error = CollectionsKt.emptyList()
            val var17: ValidationResult = this.choiceValidator.validateEntry((T)result.get(), EntryValidator.ValidationType.STRONG)
            if (var17.isError()) {
               val var19: java.util.List = ArrayList()
               var17.logPlain({ s: java.lang.String, var2: java.lang.Throwable ->
                  `$this_apply`.add(s)
               })
               val var20: java.lang.Iterable = var19
               val var26: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var19, 10))

               for (var29 in var20) {
                  var26.add(FcText.INSTANCE.lit(var29 as java.lang.String))
               }

               this.error = var26 as MutableList<Component>
               this.setTextColor(-43691)
               var35 = false
            } else {
               this.storedValue = (T)result.get()
               this.lastChangedTime = System.currentTimeMillis()
               this.confirmActive = this.isChanged()
               this.setTextColor(-1)
               var35 = true
            }
         }

         return var35
      }
   }

   public open fun keyPressed(input: KeyEvent): Boolean {
      var var10000: Double
      when (input.input()) {
         262 -> var10000 = this.increment
         263 -> var10000 = -this.increment
         else -> var10000 = 0.0
      }

      if (var10000 != 0.0) {
         val var8: Any = this.validationProvider.apply(this.storedValue.doubleValue() + var10000)
         val testResult: ValidationResult = var8 as ValidationResult
         if ((var8 as ValidationResult).isError()) {
            if (!(testResult.get() == this.storedValue)) {
               this.applier.accept((T)testResult.get())
            }
         } else {
            val testResult2: ValidationResult = this.choiceValidator.validateEntry((T)testResult.get(), EntryValidator.ValidationType.STRONG)
            if (!(testResult2.get() == this.storedValue)) {
               this.applier.accept((T)testResult2.get())
            }
         }

         return true
      } else {
         return super.keyPressed(input)
      }
   }

   private fun isChanged(): Boolean {
      return !(this.storedValue == this.wrappedValue.get())
   }

   public fun setResponder(changedListener: Consumer<String>) {
      super.setResponder(changedListener)
   }

   protected open fun createNarrationMessage(): MutableComponent {
      return FcText.INSTANCE.translate("gui.narrate.editBox", "", "")
   }

   public open fun updateWidgetNarration(builder: NarrationElementOutput) {
      builder.add(NarratedElementType.TITLE, this.createNarrationMessage() as Component)
      builder.nest().add(NarratedElementType.TITLE, "${this.getValue()}. ")
      if (this.increment != 0.0) {
         if (this.isFocused()) {
            builder.nest()
               .add(
                  NarratedElementType.USAGE,
                  arrayOf(
                     FcText.INSTANCE.translate("fc.validated_field.number.editBox.usage"),
                     FcText.INSTANCE.translate("fc.validated_field.number.slider.usage")
                  )
               )
            } else {
            builder.nest().add(NarratedElementType.USAGE, FcText.INSTANCE.translate("fc.validated_field.number.editBox.usage") as Component)
         }
      }
   }

   public fun appendValueNarrations(builder: NarrationElementOutput) {
      builder.nest().add(NarratedElementType.TITLE, FcText.INSTANCE.translate("fc.validated_field.current", "") as Component)
      builder.nest().nest().add(NarratedElementType.TITLE, "${this.getValue()}. ")
   }

   public override fun provideTooltipLines(mouseX: Int, mouseY: Int, parentSelected: Boolean, keyboardFocused: Boolean): List<Component> {
      return if (!parentSelected) TooltipChild.Companion.EMPTY else this.error
   }
}
