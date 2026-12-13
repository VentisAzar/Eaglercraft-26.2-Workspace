package me.fzzyhmstrs.fzzy_config.entry

import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import net.peanuuutz.tomlkt.TomlElement

public interface EntryHandler<T> : EntrySerializer<T>, EntryDeserializer<T>, EntryValidator<T>, EntryCorrector<T> {
   public open fun copyValue(input: Any): Any {
      return (T)input
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun <T> copyValue(`$this`: EntryHandler<T>, input: T): T {
         `$this`.copyValue(input)
      }

      @Deprecated
      @JvmStatic
      fun <T> serializeEntry(`$this`: EntryHandler<T>, input: T?, flags: Byte): ValidationResult<TomlElement> {
         `$this`.serializeEntry(input, flags)
      }

      @Deprecated
      @JvmStatic
      fun <T> deserializeEntry(`$this`: EntryHandler<T>, toml: TomlElement, fieldName: java.lang.String, flags: Byte): ValidationResult<T> {
         `$this`.deserializeEntry(toml, fieldName, flags)
      }

      @Deprecated
      @JvmStatic
      fun <T> deserializedChanged(`$this`: EntryHandler<T>, old: Any?, var2: Any?): Boolean {
         `$this`.deserializedChanged(old, var2)
      }
   }
}
