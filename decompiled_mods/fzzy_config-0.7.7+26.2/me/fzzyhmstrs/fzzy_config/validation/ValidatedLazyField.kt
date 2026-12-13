package me.fzzyhmstrs.fzzy_config.validation

import java.util.function.BiFunction
import java.util.function.Supplier
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import net.peanuuutz.tomlkt.TomlElement

public abstract class ValidatedLazyField<T> : ValidatedField<T> {
   private final val placeholder: Supplier<Any>
   private final var actualStoredValue: Any
   private final var rawInput: TomlElement?
   private final var fieldName: String

   open fun ValidatedLazyField(defaultValue: T, placeholder: Supplier<T>) {
      super(defaultValue, null, 2, null)
      this.placeholder = placeholder
      this.actualStoredValue = (T)defaultValue
      this.fieldName = "Unknown Entry"
   }

   protected abstract val handler: BiFunction<TomlElement, String, ValidationResult<Any>>?

   protected open var storedValue: Any
      protected open get() {
         if (this.handler != null && this.rawInput != null) {
            try {
               val var10001: ValidationResult.Companion = ValidationResult.Companion
               val var10002: BiFunction = this.handler
               val var10003: TomlElement = this.rawInput
               val var3: Any = var10002.apply(var10003, this.fieldName)
               this.actualStoredValue = var10001.<T>reportTo(var3 as ValidationResult<T>, ValidationResult.ErrorEntry.Companion.ENTRY_ERROR_LOGGER).get()
               this.rawInput = null
            } catch (var2: Exception) {
               FC.INSTANCE.LOGGER.error("Unexpected error while deserializing a lazy field")
            }
         }

         return this.actualStoredValue
      }

      protected open set(value) {
         this.actualStoredValue = (T)value
      }


   @Deprecated(message = "Implement the override without an errorBuilder. Scheduled for removal in 0.8.0. In 0.7.0, the provided ValidationResult should encapsulate all encountered errors, and all passed errors will be incorporated into a parent result as applicable.")
   public override fun deserializeEntry(toml: TomlElement, errorBuilder: MutableList<String>, fieldName: String, flags: Byte): ValidationResult<Any> {
      if (this.handler != null) {
         this.rawInput = toml
         this.fieldName = fieldName
         return ValidationResult.Companion.success(this.placeholder.get())
      } else {
         return super.deserializeEntry(toml, errorBuilder, fieldName, flags)
      }
   }

   public override fun deserializeEntry(toml: TomlElement, fieldName: String, flags: Byte): ValidationResult<Any> {
      if (this.handler != null) {
         this.rawInput = toml
         this.fieldName = fieldName
         return ValidationResult.Companion.success(this.placeholder.get())
      } else {
         return super.deserializeEntry(toml, fieldName, flags)
      }
   }
}
