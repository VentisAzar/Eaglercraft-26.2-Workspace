package me.fzzyhmstrs.fzzy_config.entry

import java.util.ArrayList
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import net.peanuuutz.tomlkt.TomlElement

@FunctionalInterface
public fun interface EntrySerializer<T> {
   @Deprecated(message = "Implement the override using ValidationResult.ErrorEntry.Mutable. Scheduled for removal in 0.8.0.")
   public abstract fun serializeEntry(input: Any?, errorBuilder: MutableList<String>, flags: Byte): TomlElement {
   }

   public open fun serializeEntry(input: Any?, flags: Byte): ValidationResult<TomlElement> {
      val errors: java.util.List = ArrayList()
      val result: TomlElement = this.serializeEntry((T)input, errors, flags)
      if (errors.isEmpty()) {
         return ValidationResult.Companion.success(result)
      } else {
         val err: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable$default(ValidationResult.Companion, null, 1, null)

         for (error in errors) {
            ValidationResult.ErrorEntry.Mutable.addError$default(err, ValidationResult.Errors.INSTANCE.SERIALIZATION, error, null, 4, null)
         }

         return ValidationResult.Companion.ofMutable(result, err)
      }
   }
}
