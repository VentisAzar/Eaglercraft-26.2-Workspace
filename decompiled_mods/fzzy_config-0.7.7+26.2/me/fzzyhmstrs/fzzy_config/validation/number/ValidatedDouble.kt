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

public class ValidatedDouble @JvmOverloads  public constructor(defaultValue: Double,
   maxValue: Double,
   minValue: Double,
   widgetType: WidgetType = if (maxValue != java.lang.Double.MAX_VALUE && minValue != -java.lang.Double.MAX_VALUE)
         ValidatedNumber.WidgetType.SLIDER
         else
         ValidatedNumber.WidgetType.TEXTBOX
) : ValidatedNumber(defaultValue, minValue, maxValue, widgetType) {
   @Internal
   @Nullable
   protected open var increment: Double?

   @JvmOverloads
   public constructor(minValue: Double, maxValue: Double, widgetType: WidgetType = ValidatedNumber.WidgetType.SLIDER) : this(
         minValue, maxValue, minValue, widgetType
      )
   public constructor(defaultValue: Double) : this(defaultValue, java.lang.Double.MAX_VALUE, -java.lang.Double.MAX_VALUE, ValidatedNumber.WidgetType.TEXTBOX)
   public constructor() : this(0.0, java.lang.Double.MAX_VALUE, -java.lang.Double.MAX_VALUE, ValidatedNumber.WidgetType.TEXTBOX)
   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Double> {
      var var3: ValidationResult
      try {
         var3 = ValidationResult.Companion.success(TomlElementKt.toDouble(TomlElementKt.asTomlLiteral(toml)))
      } catch (var5: java.lang.Throwable) {
         var3 = ValidationResult.Companion
            .error(this.getDefaultValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing double [$fieldName]", var5)
         }

      return var3
   }

   @Internal
   public open fun serialize(input: Double): ValidationResult<TomlElement> {
      return ValidationResult.Companion.success(TomlElementKt.TomlLiteral(input))
   }

   public open fun instanceEntry(): ValidatedDouble {
      return ValidatedField.copyProvidersTo(
         this as ValidatedField<java.lang.Double>,
         ValidatedDouble(this.copyStoredValue().doubleValue(), this.getMaxValue().doubleValue(), this.getMinValue().doubleValue(), this.getWidgetType())
      )
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input is java.lang.Double && this.validateEntry(input as java.lang.Number, EntryValidator.ValidationType.STRONG).isValid()
   }

   @Internal
   protected override fun convert(input: Double): ValidationResult<Double> {
      return ValidationResult.Companion.success(input)
   }

   @Internal
   protected open fun minBound(): Double {
      return -java.lang.Double.MAX_VALUE
   }

   @Internal
   protected open fun maxBound(): Double {
      return java.lang.Double.MAX_VALUE
   }

   public override fun toString(): String {
      return "Validated Double[value=${this.getStoredValue()}, validation=${if (this.getMinValue().doubleValue() == -java.lang.Double.MAX_VALUE
            && this.getMaxValue().doubleValue() == java.lang.Double.MAX_VALUE)
         "Unbounded"
         else
         (
            if (this.getMinValue().doubleValue() == -java.lang.Double.MAX_VALUE)
               "less than ${this.getMaxValue()}"
               else
               (
                  if (this.getMaxValue().doubleValue() == java.lang.Double.MAX_VALUE)
                     "greater than ${this.getMinValue()}"
                     else
                     "between ${this.getMinValue()} and ${this.getMaxValue()}"
               )
         )}]"
   }

   @JvmOverloads
   fun ValidatedDouble(defaultValue: Double, maxValue: Double, minValue: Double) {
      this(defaultValue, maxValue, minValue, null, 8, null)
   }

   @JvmOverloads
   fun ValidatedDouble(minValue: Double, maxValue: Double) {
      this(minValue, maxValue, null, 4, null)
   }

   @Retention(RetentionPolicy.RUNTIME)
   annotation class Restrict(
      val min: Double = -java.lang.Double.MAX_VALUE,
      val max: Double = java.lang.Double.MAX_VALUE,
      val type: WidgetType = ValidatedNumber.WidgetType.SLIDER
   )
}
