package me.fzzyhmstrs.fzzy_config.screen.widget

import java.util.ArrayList
import java.util.function.Consumer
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
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

@SourceDebugExtension(["SMAP\nValidationBackedTextFieldWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidationBackedTextFieldWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/ValidationBackedTextFieldWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,150:1\n1#2:151\n1586#3:152\n1661#3,3:153\n1586#3:156\n1661#3,3:157\n*S KotlinDebug\n*F\n+ 1 ValidationBackedTextFieldWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/ValidationBackedTextFieldWidget\n*L\n83#1:152\n83#1:153,3\n90#1:156\n90#1:157,3\n*E\n"])
public open class ValidationBackedTextFieldWidget(width: Int,
   height: Int,
   wrappedValue: Supplier<String>,
   choiceValidator: ChoiceValidator<String>,
   validator: EntryValidator<String>,
   applier: Consumer<String>
) : EditBox(Minecraft.getInstance().font, 0, 0, width, height, FcText.INSTANCE.EMPTY) {
   protected final val wrappedValue: Supplier<String>
   protected final val choiceValidator: ChoiceValidator<String>
   private final val validator: EntryValidator<String>
   protected final val applier: Consumer<String>

   protected final var cachedWrappedValue: String
      internal set

   protected final var storedValue: String
      internal set

   protected final var lastChangedTime: Long
      internal set

   protected final var isValid: Boolean
      internal set

   init {
      this.wrappedValue = wrappedValue
      this.choiceValidator = choiceValidator
      this.validator = validator
      this.applier = applier
      var var10001: Any = this.wrappedValue.get()
      this.cachedWrappedValue = var10001 as java.lang.String
      var10001 = this.wrappedValue.get()
      this.storedValue = var10001 as java.lang.String
      this.isValid = true
      this.setMaxLength(1000)
      this.setValue(this.wrappedValue.get())
      this.setResponder({ s: java.lang.String ->
         `this$0`.isValid = `this$0`.isValidTest(s)
      })
   }

   protected fun ongoingChanges(): Boolean {
      return System.currentTimeMillis() - this.lastChangedTime <= 350L
   }

   public open fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      val var10000: Any = this.wrappedValue.get()
      val testValue: java.lang.String = var10000 as java.lang.String
      if (!(this.cachedWrappedValue == var10000 as java.lang.String)) {
         this.storedValue = testValue
         this.cachedWrappedValue = testValue
         this.setValue(this.storedValue)
      }

      if (this.isChanged() && this.lastChangedTime != 0L && !this.ongoingChanges()) {
         this.applier.accept(this.storedValue)
         this.cachedWrappedValue = this.storedValue
      }

      super.extractWidgetRenderState(context, mouseX, mouseY, delta)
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

   protected open fun isValidTest(s: String): Boolean {
      val result: ValidationResult = this.validator.validateEntry(s, EntryValidator.ValidationType.STRONG)
      val var10000: Boolean
      if (result.isError()) {
         val var10001: FcText = FcText.INSTANCE
         val result2: java.util.List = ArrayList()
         result.logPlain({ s: java.lang.String, var2: java.lang.Throwable ->
            `$this_apply`.add(s)
         })
         val var16: java.lang.Iterable = result2
         val `$this$mapTo$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(result2, 10))

         for (`item$iv$iv` in var16) {
            `$this$mapTo$iv$iv`.add(FcText.INSTANCE.lit(`item$iv$iv` as java.lang.String))
         }

         this.setTooltip(Tooltip.create(var10001.toLinebreakText(`$this$mapTo$iv$iv` as MutableList<Component>) as Component))
         this.setTextColor(-43691)
         var10000 = false
      } else {
         this.setTooltip(null)
         val var17: ValidationResult = this.choiceValidator.validateEntry((java.lang.String)result.get(), EntryValidator.ValidationType.STRONG)
         if (var17.isError()) {
            val var42: FcText = FcText.INSTANCE
            val var19: java.util.List = ArrayList()
            var17.logPlain({ s: java.lang.String, var2: java.lang.Throwable ->
               `$this_apply`.add(s)
            })
            val var20: java.lang.Iterable = var19
            val var26: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var19, 10))

            for (var29 in var20) {
               var26.add(FcText.INSTANCE.lit(var29 as java.lang.String))
            }

            this.setTooltip(Tooltip.create(var42.toLinebreakText(var26 as MutableList<Component>) as Component))
            this.setTextColor(-43691)
            var10000 = false
         } else {
            this.storedValue = result.get() as java.lang.String
            this.lastChangedTime = System.currentTimeMillis()
            this.setTextColor(-1)
            var10000 = true
         }
      }

      return var10000
   }

   public open fun getInnerWidth(): Int {
      return super.getInnerWidth() - 11
   }

   protected fun isChanged(): Boolean {
      return !(this.storedValue == this.wrappedValue.get())
   }

   public fun setResponder(changedListener: Consumer<String>) {
      super.setResponder(changedListener)
   }

   public fun setMaxLength(maxLength: Int) {
      super.setMaxLength(maxLength)
   }

   protected open fun createNarrationMessage(): MutableComponent {
      return FcText.INSTANCE.translate("gui.narrate.editBox", "", "")
   }

   public open fun updateWidgetNarration(builder: NarrationElementOutput) {
      builder.add(NarratedElementType.TITLE, this.createNarrationMessage() as Component)
      builder.nest().add(NarratedElementType.TITLE, "${this.getValue()}. ")
   }

   public fun appendValueNarrations(builder: NarrationElementOutput) {
      builder.nest().add(NarratedElementType.TITLE, FcText.INSTANCE.translate("fc.validated_field.current", "") as Component)
      builder.nest().nest().add(NarratedElementType.TITLE, "${this.getValue()}. ")
   }
}
