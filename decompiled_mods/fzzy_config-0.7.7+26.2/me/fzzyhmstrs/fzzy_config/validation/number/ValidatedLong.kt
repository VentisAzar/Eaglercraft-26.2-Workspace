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

public class ValidatedLong @JvmOverloads  public constructor(defaultValue: Long,
   maxValue: Long,
   minValue: Long,
   widgetType: WidgetType = if (maxValue != java.lang.Long.MAX_VALUE && minValue != java.lang.Long.MIN_VALUE)
         ValidatedNumber.WidgetType.SLIDER
         else
         ValidatedNumber.WidgetType.TEXTBOX
) : ValidatedNumber(defaultValue, minValue, maxValue, widgetType) {
   @Internal
   @Nullable
   protected open var increment: Long?

   @JvmOverloads
   public constructor(defaultValue: Long, range: LongRange, widgetType: WidgetType = ValidatedNumber.WidgetType.SLIDER) : this(
         defaultValue, range.getLast(), range.getFirst(), widgetType
      )
   @JvmOverloads
   public constructor(range: LongRange, widgetType: WidgetType = ValidatedNumber.WidgetType.SLIDER) : this(
         range.getFirst(), range.getLast(), range.getFirst(), widgetType
      )
   @JvmOverloads
   public constructor(minValue: Long, maxValue: Long, widgetType: WidgetType = ValidatedNumber.WidgetType.SLIDER) : this(
         minValue, maxValue, minValue, widgetType
      )
   public constructor(defaultValue: Long) : this(defaultValue, java.lang.Long.MAX_VALUE, java.lang.Long.MIN_VALUE, ValidatedNumber.WidgetType.TEXTBOX)
   public constructor() : this(0L, java.lang.Long.MAX_VALUE, java.lang.Long.MIN_VALUE, ValidatedNumber.WidgetType.TEXTBOX)
   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Long> {
      var var3: ValidationResult
      try {
         var3 = ValidationResult.Companion.success(TomlElementKt.toLong(TomlElementKt.asTomlLiteral(toml)))
      } catch (var5: java.lang.Throwable) {
         var3 = ValidationResult.Companion
            .error(this.getDefaultValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing long [$fieldName]", var5)
         }

      return var3
   }

   @Internal
   public open fun serialize(input: Long): ValidationResult<TomlElement> {
      return ValidationResult.Companion.success(TomlElementKt.TomlLiteral(input))
   }

   public open fun instanceEntry(): ValidatedLong {
      return ValidatedField.copyProvidersTo(
         this as ValidatedField<java.lang.Long>,
         ValidatedLong(this.getDefaultValue().longValue(), this.getMaxValue().longValue(), this.getMinValue().longValue(), this.getWidgetType())
      )
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input is java.lang.Long && this.validateEntry(input as java.lang.Number, EntryValidator.ValidationType.STRONG).isValid()
   }

   @Internal
   protected override fun convert(input: Double): ValidationResult<Long> {
      return ValidationResult.Companion
         .predicated((long)input, input % (double)1 == 0.0, ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, { b: ValidationResult.ErrorEntry.Builder ->
            b.content("[$`$input`] not a valid Long")
         })
      }

   @Internal
   protected open fun minBound(): Long {
      return java.lang.Long.MIN_VALUE
   }

   @Internal
   protected open fun maxBound(): Long {
      return java.lang.Long.MAX_VALUE
   }

   public override fun toString(): String {
      return "Validated Long[value=${this.getStoredValue()}, validation=${if (this.getMinValue().longValue() == java.lang.Long.MIN_VALUE
            && this.getMaxValue().longValue() == java.lang.Long.MAX_VALUE)
         "Unbounded"
         else
         (
            if (this.getMinValue().longValue() == java.lang.Long.MIN_VALUE)
               "less than ${this.getMaxValue()}"
               else
               (
                  if (this.getMaxValue().longValue() == java.lang.Long.MAX_VALUE)
                     "greater than ${this.getMinValue()}"
                     else
                     "between ${this.getMinValue()} and ${this.getMaxValue()}"
               )
         )}]"
   }

   @JvmOverloads
   fun ValidatedLong(defaultValue: Long, maxValue: Long, minValue: Long) {
      this(defaultValue, maxValue, minValue, null, 8, null)
   }

   @JvmOverloads
   fun ValidatedLong(defaultValue: Long, range: LongRange) {
      this(defaultValue, range, null, 4, null)
   }

   @JvmOverloads
   fun ValidatedLong(range: LongRange) {
      this(range, null, 2, null)
   }

   @JvmOverloads
   fun ValidatedLong(minValue: Long, maxValue: Long) {
      this(minValue, maxValue, null, 4, null)
   }

   @Retention(RetentionPolicy.RUNTIME)
   annotation class Restrict(
      val min: Long = java.lang.Long.MIN_VALUE,
      val max: Long = java.lang.Long.MAX_VALUE,
      val type: WidgetType = ValidatedNumber.WidgetType.SLIDER
   )
}
