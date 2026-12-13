package me.fzzyhmstrs.fzzy_config.validation.misc

import java.util.function.Consumer
import java.util.function.Supplier
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.ValidationBackedTextFieldWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomPressableWidget
import me.fzzyhmstrs.fzzy_config.util.Expression
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import org.jetbrains.annotations.ApiStatus.Internal

public open class ValidatedExpression @JvmOverloads  public constructor(defaultValue: String,
      validVars: Set<Char> = SetsKt.emptySet(),
      validator: EntryValidator<String> = object : EntryValidator<String> {
            public open fun validateEntry(input: String, type: ValidationType): ValidationResult<String> {
               return ValidationResult.Companion.wrap(Expression.Impl.tryTest(input, var2), input)
            }

            public override fun toString(): String {
               return "Dummy test with valid variable chars"
            }
         } as EntryValidator
   ) : ValidatedField(defaultValue, null, 2),
   Expression,
   EntryOpener {
   private final val validVars: Set<Char>
   private final val validator: EntryValidator<String>
   private final var parsedString: String
   private final var parsedExpression: Expression

   init {
      this.validVars = validVars
      this.validator = validator
      this.parsedString = defaultValue
      this.parsedExpression = Expression.Impl.parse(defaultValue, defaultValue)
   }

   public constructor() : this("0", null, null, 6, null)
   @Deprecated(message = "Where possible use safeEval() to avoid throwing exceptions on evaluation failure")
   public override fun eval(vars: Map<Char, Double>): Double {
      if (!(this.parsedString == this.getStoredValue())) {
         var var3: Expression
         try {
            var3 = Expression.Impl.parse(this.getStoredValue())
         } catch (var5: java.lang.Throwable) {
            var3 = this.parsedExpression
         }

         this.parsedExpression = var3
      }

      return this.parsedExpression.eval(vars)
   }

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<String> {
      var string: ValidationResult
      try {
         string = ValidationResult.Companion.success(toml.toString())
      } catch (var5: java.lang.Throwable) {
         string = ValidationResult.Companion
            .error(this.getStoredValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing math expression [$fieldName]", var5)
         }

      return string
   }

   @Internal
   public open fun serialize(input: String): ValidationResult<TomlElement> {
      return ValidationResult.Companion.success(TomlElementKt.TomlLiteral(input))
   }

   @Internal
   public open fun correctEntry(input: String, type: ValidationType): ValidationResult<String> {
      val result: ValidationResult = this.validator.validateEntry(input, type)
      return if (result.isError())
         ValidationResult.Companion.error$default(
            ValidationResult.Companion,
            this.getStoredValue(),
            ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
            "Invalid math expression [$input] found, using current value [${this.getStoredValue()}]",
            null,
            8,
            null
         )
         else
         result
      }

   @Internal
   public open fun validateEntry(input: String, type: ValidationType): ValidationResult<String> {
      return this.validator.validateEntry(input, type)
   }

   @Internal
   protected override fun trySetFromString(input: String?) {
      if (input != null) {
         val r: ValidationResult = this.validateEntry(input, EntryValidator.ValidationType.STRONG)
         if (r.isValid()) {
            this.setAndUpdate((java.lang.String)r.get())
         }
      }
   }

   public open fun instanceEntry(): ValidatedExpression {
      return ValidatedField.copyProvidersTo(
         this as ValidatedField<java.lang.String>, ValidatedExpression(this.copyStoredValue(), this.validVars, this.validator)
      )
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input is java.lang.String && this.validateEntry(input as java.lang.String, EntryValidator.ValidationType.STRONG).isValid()
   }

   public open fun copyValue(input: String): String {
      val var10002: CharArray = input.toCharArray()
      return java.lang.String(var10002)
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<String>): AbstractWidget {
      return ValidatedExpression.ExpressionButtonWidget(choicePredicate)
   }

   @Internal
   public override fun open(args: List<String>) {
      openExpressionEditPopup$default(this, null, 1, null)
   }

   public override fun toString(): String {
      return "Validated Expression[value=${this.parsedExpression}, vars=${this.validVars}, validation=${this.validator}]"
   }

   private fun openExpressionEditPopup(choiceValidator: ChoiceValidator<String> = ChoiceValidator.Companion.any()) {
      val editBox: ValidationBackedTextFieldWidget = ValidationBackedTextFieldWidget(
         176, 20, this as Supplier<java.lang.String>, choiceValidator, this as EntryValidator<java.lang.String>, this as Consumer<java.lang.String>
      )
      val popup: PopupWidget.Builder = PopupWidget.Builder(FcText.INSTANCE.translate("fc.validated_field.expression") as Component, 0, 0, 6, null)
         .add(
            "ln",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("ln") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "ln()", 3)
            }).size(56, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.ln.tip") as Component)).build() as LayoutElement,
            LayoutWidget.Position.Impl.BELOW,
            LayoutWidget.Position.Impl.ALIGN_LEFT
         )
         .add(
            "min",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("min") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "min(, )", 4)
            }).size(56, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.min.tip") as Component)).build() as LayoutElement,
            "ln",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "max",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("max") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "max(, )", 4)
            }).size(56, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.max.tip") as Component)).build() as LayoutElement,
            "min",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "log",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("log") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "log(, )", 4)
            }).size(56, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.log.tip") as Component)).build() as LayoutElement,
            "ln",
            LayoutWidget.Position.Impl.BELOW,
            LayoutWidget.Position.Impl.ALIGN_LEFT
         )
         .add(
            "log10",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("log10") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "log10()", 6)
            }).size(56, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.log10.tip") as Component)).build() as LayoutElement,
            "log",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "log2",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("log2") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "log2()", 5)
            }).size(56, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.log2.tip") as Component)).build() as LayoutElement,
            "log10",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "sqrt",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("sqrt") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "sqrt()", 5)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.sqrt.tip") as Component)).build() as LayoutElement,
            "log",
            LayoutWidget.Position.Impl.BELOW,
            LayoutWidget.Position.Impl.ALIGN_LEFT
         )
         .add(
            "abs",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("abs") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "abs()", 4)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.abs.tip") as Component)).build() as LayoutElement,
            "sqrt",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "sin",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("sin") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "sin()", 4)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.sin.tip") as Component)).build() as LayoutElement,
            "abs",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "cos",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("cos") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "cos()", 4)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.cos.tip") as Component)).build() as LayoutElement,
            "sin",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "pow",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("^") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, " ^ ", 3)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.pow.tip") as Component)).build() as LayoutElement,
            "cos",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "paren",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("(_)") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "()", 1)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.paren.tip") as Component)).build() as LayoutElement,
            "sqrt",
            LayoutWidget.Position.Impl.BELOW,
            LayoutWidget.Position.Impl.ALIGN_LEFT
         )
         .add(
            "incr",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("incr") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "incr(, )", 5)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.incr.tip") as Component)).build() as LayoutElement,
            "paren",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "ciel",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("ciel") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "ciel()", 5)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.ciel.tip") as Component)).build() as LayoutElement,
            "incr",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "flr",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("flr") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "floor()", 6)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.flr.tip") as Component)).build() as LayoutElement,
            "ciel",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "rnd",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("rnd") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, "round()", 6)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.rnd.tip") as Component)).build() as LayoutElement,
            "flr",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "plus",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("+") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, " + ", 3)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.plus.tip") as Component)).build() as LayoutElement,
            "paren",
            LayoutWidget.Position.Impl.BELOW,
            LayoutWidget.Position.Impl.ALIGN_LEFT
         )
         .add(
            "minus",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("-") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, " - ", 3)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.minus.tip") as Component)).build() as LayoutElement,
            "plus",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "times",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("*") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, " * ", 3)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.times.tip") as Component)).build() as LayoutElement,
            "minus",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "div",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("/") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, " / ", 3)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.div.tip") as Component)).build() as LayoutElement,
            "times",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add(
            "mod",
            CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit("%") as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, " % ", 3)
            }).size(32, 20).tooltip(Tooltip.create(FcText.INSTANCE.translate("fc.validated_field.expression.mod.tip") as Component)).build() as LayoutElement,
            "div",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         val var31: Int = this.validVars.size()
      if (var31 > 0) {
         if (var31 == 1) {
            val list: Char = CollectionsKt.toList(this.validVars).get(0) as Character
            popup.add("var", CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit(java.lang.String.valueOf(list)) as Component, { it: CustomButtonWidget ->
               openExpressionEditPopup$add(`$editBox`, java.lang.String.valueOf(`$chr`), 0)
            }).size(176, 20).build() as LayoutElement, "plus", LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT)
         } else {
            val var32: java.util.List = CollectionsKt.toList(this.validVars)
            val var35: Char = var32.get(0) as Character
            val buttonWidth: Int = (176 - (var31 - 1) * 4) / var31
            popup.add(
               "var",
               CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit(java.lang.String.valueOf(var35)) as Component, { it: CustomButtonWidget ->
                  openExpressionEditPopup$add(`$editBox`, java.lang.String.valueOf(`$chr`), 0)
               }).size((176 - (var31 - 1) * 4) / var31, 20).build() as LayoutElement,
               "plus",
               LayoutWidget.Position.Impl.BELOW,
               LayoutWidget.Position.Impl.ALIGN_LEFT
            )

            for (var36 in 1..var31) {
               val chri: Char = var32.get(var36) as Character
               popup.add(
                  "var$var36",
                  CustomButtonWidget.Companion.builder(FcText.INSTANCE.lit(java.lang.String.valueOf(chri)) as Component, { it: CustomButtonWidget ->
                     openExpressionEditPopup$add(`$editBox`, java.lang.String.valueOf(`$chri`), 0)
                  }).size(buttonWidth, 20).build() as LayoutElement,
                  LayoutWidget.Position.Impl.RIGHT,
                  LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
               )
            }
         }
      }

      if (var31 > 0) {
         popup.add("edit_box", editBox as LayoutElement, "var", LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT)
      } else {
         popup.add("edit_box", editBox as LayoutElement, "plus", LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT)
      }

      PopupWidget.Builder.addDoneWidget$default(popup, null, null, 0, 7, null)
      popup.noCloseOnClick()
      PopupWidget.Api.push$default(PopupWidget.Api, popup.build(), null, null, 6, null)
   }

   @JvmOverloads
   open fun ValidatedExpression(defaultValue: java.lang.String, validVars: MutableSet<Character>) {
      this(defaultValue, validVars, null, 4, null)
   }

   @JvmOverloads
   open fun ValidatedExpression(defaultValue: java.lang.String) {
      this(defaultValue, null, null, 6, null)
   }

   @JvmStatic
   fun `openExpressionEditPopup$add`(editBox: ValidationBackedTextFieldWidget, s: java.lang.String, moveCursor: Int) {
      val var10000: java.lang.String = editBox.getHighlighted()
      val var7: Int
      if (!(var10000 == "")) {
         val var6: java.lang.String = editBox.getValue()
         var7 = StringsKt.indexOf$default(var6, var10000, 0, false, 6, null)
      } else {
         var7 = editBox.getCursorPosition()
      }

      editBox.setValue(
         StringBuilder(editBox.getValue()).replace(var7, if (!(var10000 == "")) var7 + var10000.length() else editBox.getCursorPosition(), s).toString()
      )
      editBox.moveCursorTo(var7 + moveCursor, false)
      if (Minecraft.getInstance().getLastInputType().isMouse()) {
         PopupWidget.Api.focusElement(editBox as GuiEventListener)
      }
   }

   private inner class ExpressionButtonWidget(choiceValidator: ChoiceValidator<String>) : CustomPressableWidget(
         0, 0, 110, 20, FcText.INSTANCE.lit(ValidatedExpression.this.get()) as Component
      ) {
      private final val choiceValidator: ChoiceValidator<String>

      init {
         this.choiceValidator = choiceValidator
      }

      public open fun getMessage(): Component {
         return FcText.INSTANCE.lit(ValidatedExpression.this.get()) as Component
      }

      protected open fun createNarrationMessage(): MutableComponent {
         val var10000: MutableComponent = FcText.INSTANCE
            .translate("fc.validated_field.expression")
            .append(FcText.INSTANCE.lit(", ") as Component)
            .append(this.getMessage())
            return var10000
      }

      public override fun onPress() {
         ValidatedExpression.this.openExpressionEditPopup(this.choiceValidator)
      }
   }
}
