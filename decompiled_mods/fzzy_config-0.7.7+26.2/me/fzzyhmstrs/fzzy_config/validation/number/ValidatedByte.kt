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

public class ValidatedByte @JvmOverloads  public constructor(defaultValue: Byte,
   maxValue: Byte,
   minValue: Byte,
   widgetType: WidgetType = if (maxValue != 127 && minValue != -128) ValidatedNumber.WidgetType.SLIDER else ValidatedNumber.WidgetType.TEXTBOX
) : ValidatedNumber(defaultValue, minValue, maxValue, widgetType) {
   @Internal
   @Nullable
   protected open var increment: Byte?

   @JvmOverloads
   public constructor(minValue: Byte, maxValue: Byte, widgetType: WidgetType = ValidatedNumber.WidgetType.SLIDER) : this(
         minValue, maxValue, minValue, widgetType
      )
   public constructor(defaultValue: Byte) : this(defaultValue, (byte)127, (byte)-128, ValidatedNumber.WidgetType.TEXTBOX)
   public constructor() : this((byte)0, (byte)127, (byte)-128, ValidatedNumber.WidgetType.TEXTBOX)
   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Byte> {
      var var3: ValidationResult
      try {
         var3 = ValidationResult.Companion.success(TomlElementKt.toByte(TomlElementKt.asTomlLiteral(toml)))
      } catch (var5: java.lang.Throwable) {
         var3 = ValidationResult.Companion
            .error(this.getDefaultValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing byte [$fieldName]", var5)
         }

      return var3
   }

   @Internal
   public open fun serialize(input: Byte): ValidationResult<TomlElement> {
      return ValidationResult.Companion.success(TomlElementKt.TomlLiteral(input))
   }

   public open fun instanceEntry(): ValidatedByte {
      return ValidatedField.copyProvidersTo(
         this as ValidatedField<java.lang.Byte>,
         ValidatedByte(this.copyStoredValue().byteValue(), this.getMaxValue().byteValue(), this.getMinValue().byteValue(), this.getWidgetType())
      )
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input is java.lang.Byte && this.validateEntry(input as java.lang.Number, EntryValidator.ValidationType.STRONG).isValid()
   }

   @Internal
   protected override fun convert(input: Double): ValidationResult<Byte> {
      return ValidationResult.Companion
         .predicated(
            (byte)((int)input),
            input % (double)1 == 0.0 && (long)input == (long)((byte)((int)input)),
            ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
            { b: ValidationResult.ErrorEntry.Builder ->
               b.content("[$`$input`] not a valid Byte")
            }
         )
      }

   @Internal
   protected open fun minBound(): Byte {
      return (byte)-128
   }

   @Internal
   protected open fun maxBound(): Byte {
      return (byte)127
   }

   public override fun toString(): String {
      return "Validated Byte[value=${this.getStoredValue()}, validation=${if (this.getMinValue().byteValue() == -128 && this.getMaxValue().byteValue() == 127)
         "Unbounded"
         else
         (
            if (this.getMinValue().byteValue() == -128)
               "less than ${this.getMaxValue()}"
               else
               (if (this.getMaxValue().byteValue() == 127) "greater than ${this.getMinValue()}" else "between ${this.getMinValue()} and ${this.getMaxValue()}")
         )}]"
   }

   @JvmOverloads
   fun ValidatedByte(defaultValue: Byte, maxValue: Byte, minValue: Byte) {
      this(defaultValue, maxValue, minValue, null, 8, null)
   }

   @JvmOverloads
   fun ValidatedByte(minValue: Byte, maxValue: Byte) {
      this(minValue, maxValue, null, 4, null)
   }

   @Retention(RetentionPolicy.RUNTIME)
   annotation class Restrict(
      val min: Byte = -128,
      val max: Byte = 127,
      val type: WidgetType = ValidatedNumber.WidgetType.SLIDER
   )
}
