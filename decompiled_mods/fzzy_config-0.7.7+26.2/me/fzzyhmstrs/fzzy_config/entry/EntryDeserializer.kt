package me.fzzyhmstrs.fzzy_config.entry

import java.util.ArrayList
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import net.peanuuutz.tomlkt.TomlElement

@FunctionalInterface
public fun interface EntryDeserializer<T> {
   @Deprecated(message = "Implement the override without an errorBuilder. Scheduled for removal in 0.8.0. In 0.7.0, the provided ValidationResult should encapsulate all encountered errors, and all passed errors will be incorporated into a parent result as applicable.")
   public abstract fun deserializeEntry(toml: TomlElement, errorBuilder: MutableList<String>, fieldName: String, flags: Byte): ValidationResult<Any> {
   }

   public open fun deserializeEntry(toml: TomlElement, fieldName: String, flags: Byte): ValidationResult<Any> {
      val errors: java.util.List = ArrayList()
      var result: ValidationResult = this.deserializeEntry(toml, errors, fieldName, flags)

      for (error in errors) {
         result = ValidationResult.Companion.also$default(
            ValidationResult.Companion, result, false, ValidationResult.Errors.INSTANCE.DESERIALIZATION, error, null, 8, null
         )
      }

      return result
   }

   public open fun deserializedChanged(old: Any?, new: Any?): Boolean {
      return !(old == var2)
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @java.lang.Deprecated
      @JvmStatic
      fun <T> deserializeEntry(`$this`: EntryDeserializer<T>, toml: TomlElement, fieldName: java.lang.String, flags: Byte): ValidationResult<T> {
         `$this`.deserializeEntry(toml, fieldName, flags)
      }

      @java.lang.Deprecated
      @JvmStatic
      fun <T> deserializedChanged(`$this`: EntryDeserializer<T>, old: Any?, var2: Any?): Boolean {
         `$this`.deserializedChanged(old, var2)
      }
   }
}
