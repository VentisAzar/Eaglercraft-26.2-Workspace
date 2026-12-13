package me.fzzyhmstrs.fzzy_config.validation.number

import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedNumber.WidgetType
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import org.jetbrains.annotations.Nullable
import org.jetbrains.annotations.ApiStatus.Internal

public class ValidatedFloat @JvmOverloads  public constructor(defaultValue: Float,
   maxValue: Float,
   minValue: Float,
   widgetType: WidgetType = if (maxValue != java.lang.Float.MAX_VALUE && minValue != -java.lang.Float.MAX_VALUE)
         ValidatedNumber.WidgetType.SLIDER
         else
         ValidatedNumber.WidgetType.TEXTBOX
) : ValidatedNumber(defaultValue, minValue, maxValue, widgetType) {
   @Internal
   @Nullable
   protected open var increment: Float?

   @JvmOverloads
   public constructor(minValue: Float, maxValue: Float, widgetType: WidgetType = ValidatedNumber.WidgetType.SLIDER) : this(
         minValue, maxValue, minValue, widgetType
      )
   public constructor(defaultValue: Float) : this(defaultValue, java.lang.Float.MAX_VALUE, -java.lang.Float.MAX_VALUE, ValidatedNumber.WidgetType.TEXTBOX)
   public constructor() : this(0.0F, java.lang.Float.MAX_VALUE, -java.lang.Float.MAX_VALUE, ValidatedNumber.WidgetType.TEXTBOX)
   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Float> {
      var var3: ValidationResult
      try {
         var3 = ValidationResult.Companion.success(TomlElementKt.toFloat(TomlElementKt.asTomlLiteral(toml)))
      } catch (var5: java.lang.Throwable) {
         var3 = ValidationResult.Companion
            .error(this.getDefaultValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing float [$fieldName]", var5)
         }

      return var3
   }

   @Internal
   public open fun serialize(input: Float): ValidationResult<TomlElement> {
      return ValidationResult.Companion.success(TomlElementKt.TomlLiteral(input))
   }

   public open fun instanceEntry(): ValidatedFloat {
      return ValidatedField.copyProvidersTo(
         this as ValidatedField<java.lang.Float>,
         ValidatedFloat(this.getDefaultValue().floatValue(), this.getMaxValue().floatValue(), this.getMinValue().floatValue(), this.getWidgetType())
      )
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input is java.lang.Float && this.validateEntry(input as java.lang.Number, EntryValidator.ValidationType.STRONG).isValid()
   }

   @Internal
   protected override fun convert(input: Double): ValidationResult<Float> {
      return ValidationResult.Companion
         .predicated(
            (float)input,
            input <= java.lang.Float.MAX_VALUE && input >= -java.lang.Float.MAX_VALUE,
            ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
            { b: ValidationResult.ErrorEntry.Builder ->
               b.content("[$`$input`] out of Bounds for float value (-1.4E-45 to 3.4028235E38 )")
            }
         )
      }

   @Internal
   protected open fun minBound(): Float {
      return -java.lang.Float.MAX_VALUE
   }

   @Internal
   protected open fun maxBound(): Float {
      return java.lang.Float.MIN_VALUE
   }

   public override fun toString(): String {
      return "Validated Float[value=${this.getStoredValue()}, validation=${if (this.getMinValue().floatValue() == -java.lang.Float.MAX_VALUE
            && this.getMaxValue().floatValue() == java.lang.Float.MAX_VALUE)
         "Unbounded"
         else
         (
            if (this.getMinValue().floatValue() == -java.lang.Float.MAX_VALUE)
               "less than ${this.getMaxValue()}"
               else
               (
                  if (this.getMaxValue().floatValue() == java.lang.Float.MAX_VALUE)
                     "greater than ${this.getMinValue()}"
                     else
                     "between ${this.getMinValue()} and ${this.getMaxValue()}"
               )
         )}]"
   }

   @JvmOverloads
   fun ValidatedFloat(defaultValue: Float, maxValue: Float, minValue: Float) {
      this(defaultValue, maxValue, minValue, null, 8, null)
   }

   @JvmOverloads
   fun ValidatedFloat(minValue: Float, maxValue: Float) {
      this(minValue, maxValue, null, 4, null)
   }

   @Retention(RetentionPolicy.RUNTIME)
   annotation class Restrict(
      val min: Float = -java.lang.Float.MAX_VALUE,
      val max: Float = java.lang.Float.MAX_VALUE,
      val type: WidgetType = ValidatedNumber.WidgetType.SLIDER
   )
}
