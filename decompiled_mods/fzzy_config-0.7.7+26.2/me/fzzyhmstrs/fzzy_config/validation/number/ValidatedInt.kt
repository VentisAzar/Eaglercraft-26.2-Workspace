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

public class ValidatedInt @JvmOverloads  public constructor(defaultValue: Int,
   maxValue: Int,
   minValue: Int,
   widgetType: WidgetType = if (maxValue != Integer.MAX_VALUE && minValue != Integer.MIN_VALUE)
         ValidatedNumber.WidgetType.SLIDER
         else
         ValidatedNumber.WidgetType.TEXTBOX
) : ValidatedNumber(defaultValue, minValue, maxValue, widgetType) {
   @Internal
   @Nullable
   protected open var increment: Int?

   @JvmOverloads
   public constructor(defaultValue: Int, range: IntRange, widgetType: WidgetType = ValidatedNumber.WidgetType.SLIDER) : this(
         defaultValue, range.getLast(), range.getFirst(), widgetType
      )
   @JvmOverloads
   public constructor(range: IntRange, widgetType: WidgetType = ValidatedNumber.WidgetType.SLIDER) : this(
         range.getFirst(), range.getLast(), range.getFirst(), widgetType
      )
   @JvmOverloads
   public constructor(minValue: Int, maxValue: Int, widgetType: WidgetType = ValidatedNumber.WidgetType.SLIDER) : this(minValue, maxValue, minValue, widgetType)
   public constructor(defaultValue: Int) : this(defaultValue, Integer.MAX_VALUE, Integer.MIN_VALUE, ValidatedNumber.WidgetType.TEXTBOX)
   public constructor() : this(0, Integer.MAX_VALUE, Integer.MIN_VALUE, ValidatedNumber.WidgetType.TEXTBOX)
   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Int> {
      var var3: ValidationResult
      try {
         var3 = ValidationResult.Companion.success(TomlElementKt.toInt(TomlElementKt.asTomlLiteral(toml)))
      } catch (var5: java.lang.Throwable) {
         var3 = ValidationResult.Companion
            .error(this.getDefaultValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing int [$fieldName]", var5)
         }

      return var3
   }

   @Internal
   public open fun serialize(input: Int): ValidationResult<TomlElement> {
      return ValidationResult.Companion.success(TomlElementKt.TomlLiteral(input))
   }

   public open fun instanceEntry(): ValidatedInt {
      return ValidatedField.copyProvidersTo(
         this as ValidatedField<Integer>,
         ValidatedInt(this.getDefaultValue().intValue(), this.getMaxValue().intValue(), this.getMinValue().intValue(), this.getWidgetType())
      )
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input is Int && this.validateEntry(input as java.lang.Number, EntryValidator.ValidationType.STRONG).isValid()
   }

   @Internal
   protected override fun convert(input: Double): ValidationResult<Int> {
      return ValidationResult.Companion
         .predicated(
            (int)input,
            input % (double)1 == 0.0 && (long)input == (long)((int)input),
            ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
            { b: ValidationResult.ErrorEntry.Builder ->
               b.content("[$`$input`] not a valid Int")
            }
         )
      }

   @Internal
   protected open fun minBound(): Int {
      return Integer.MIN_VALUE
   }

   @Internal
   protected open fun maxBound(): Int {
      return Integer.MAX_VALUE
   }

   public override fun toString(): String {
      return "Validated Int[value=${this.getStoredValue()}, validation=${if (this.getMinValue().intValue() == Integer.MIN_VALUE
            && this.getMaxValue().intValue() == Integer.MAX_VALUE)
         "Unbounded"
         else
         (
            if (this.getMinValue().intValue() == Integer.MIN_VALUE)
               "less than ${this.getMaxValue()}"
               else
               (
                  if (this.getMaxValue().intValue() == Integer.MAX_VALUE)
                     "greater than ${this.getMinValue()}"
                     else
                     "between ${this.getMinValue()} and ${this.getMaxValue()}"
               )
         )}]"
   }

   @JvmOverloads
   fun ValidatedInt(defaultValue: Int, maxValue: Int, minValue: Int) {
      this(defaultValue, maxValue, minValue, null, 8, null)
   }

   @JvmOverloads
   fun ValidatedInt(defaultValue: Int, range: IntRange) {
      this(defaultValue, range, null, 4, null)
   }

   @JvmOverloads
   fun ValidatedInt(range: IntRange) {
      this(range, null, 2, null)
   }

   @JvmOverloads
   fun ValidatedInt(minValue: Int, maxValue: Int) {
      this(minValue, maxValue, null, 4, null)
   }

   @Retention(RetentionPolicy.RUNTIME)
   annotation class Restrict(
      val min: Int = Integer.MIN_VALUE,
      val max: Int = Integer.MAX_VALUE,
      val type: WidgetType = ValidatedNumber.WidgetType.SLIDER
   )
}
