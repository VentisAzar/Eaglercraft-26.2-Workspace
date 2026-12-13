package me.fzzyhmstrs.fzzy_config.validation.number

import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedNumber.WidgetType
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import org.jetbrains.annotations.ApiStatus.Internal

public class ValidatedShort @JvmOverloads  public constructor(defaultValue: Short,
   maxValue: Short,
   minValue: Short,
   widgetType: WidgetType = if (maxValue != 32767 && minValue != -32768) ValidatedNumber.WidgetType.SLIDER else ValidatedNumber.WidgetType.TEXTBOX
) : ValidatedNumber(defaultValue, minValue, maxValue, widgetType) {
   protected open var increment: Short?
      internal final set

   @JvmOverloads
   public constructor(minValue: Short, maxValue: Short, widgetType: WidgetType = ValidatedNumber.WidgetType.SLIDER) : this(
         minValue, maxValue, minValue, widgetType
      )
   public constructor(defaultValue: Short) : this(defaultValue, (short)32767, (short)-32768, ValidatedNumber.WidgetType.TEXTBOX)
   public constructor() : this((short)0, (short)32767, (short)-32768, ValidatedNumber.WidgetType.TEXTBOX)
   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Short> {
      var var3: ValidationResult
      try {
         var3 = ValidationResult.Companion.success(TomlElementKt.toShort(TomlElementKt.asTomlLiteral(toml)))
      } catch (var5: java.lang.Throwable) {
         var3 = ValidationResult.Companion.error$default(
            ValidationResult.Companion,
            this.getDefaultValue(),
            ValidationResult.Errors.INSTANCE.DESERIALIZATION,
            "Problem deserializing short [$fieldName]: ${var5.getLocalizedMessage()}",
            null,
            8,
            null
         )
      }

      return var3
   }

   @Internal
   public open fun serialize(input: Short): ValidationResult<TomlElement> {
      return ValidationResult.Companion.success(TomlElementKt.TomlLiteral(input))
   }

   public open fun instanceEntry(): ValidatedShort {
      return ValidatedField.copyProvidersTo(
         this as ValidatedField<java.lang.Short>,
         ValidatedShort(this.getDefaultValue().shortValue(), this.getMaxValue().shortValue(), this.getMinValue().shortValue(), this.getWidgetType())
      )
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input is java.lang.Short && this.validateEntry(input as java.lang.Number, EntryValidator.ValidationType.STRONG).isValid()
   }

   protected override fun convert(input: Double): ValidationResult<Short> {
      return ValidationResult.Companion
         .predicated(
            (short)((int)input),
            input % (double)1 == 0.0 && (long)input == (long)((short)((int)input)),
            ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
            { b: ValidationResult.ErrorEntry.Builder ->
               b.content("[$`$input`] not a valid Short")
            }
         )
      }

   protected open fun minBound(): Short {
      return (short)-32768
   }

   protected open fun maxBound(): Short {
      return (short)32767
   }

   public override fun toString(): String {
      return "Validated Short[value=${this.getStoredValue()}, validation=${if (this.getMinValue().shortValue() == -32768
            && this.getMaxValue().shortValue() == 32767)
         "Unbounded"
         else
         (
            if (this.getMinValue().shortValue() == -32768)
               "less than ${this.getMaxValue()}"
               else
               (
                  if (this.getMaxValue().shortValue() == 32767)
                     "greater than ${this.getMinValue()}"
                     else
                     "between ${this.getMinValue()} and ${this.getMaxValue()}"
               )
         )}]"
   }

   @JvmOverloads
   fun ValidatedShort(defaultValue: Short, maxValue: Short, minValue: Short) {
      this(defaultValue, maxValue, minValue, null, 8, null)
   }

   @JvmOverloads
   fun ValidatedShort(minValue: Short, maxValue: Short) {
      this(minValue, maxValue, null, 4, null)
   }

   @Retention(RetentionPolicy.RUNTIME)
   annotation class Restrict(
      val min: Short = -32768,
      val max: Short = 32767,
      val type: WidgetType = ValidatedNumber.WidgetType.SLIDER
   )
}
