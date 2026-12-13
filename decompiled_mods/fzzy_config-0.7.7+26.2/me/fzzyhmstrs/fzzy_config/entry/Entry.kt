package me.fzzyhmstrs.fzzy_config.entry

import java.util.function.Consumer
import java.util.function.Supplier
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.client.gui.components.AbstractWidget
import net.peanuuutz.tomlkt.TomlElement

public interface Entry<T, E extends Entry<T, E>> : EntryHandler<T>, EntryWidget<T>, EntryFlag, Consumer<T>, Supplier<T> {
   public abstract fun instanceEntry(): Any {
   }

   public abstract fun isValidEntry(input: Any?): Boolean {
   }

   public abstract fun trySet(input: Any?) {
   }

   public open fun trySetQuiet(input: Any?) {
      this.trySet(input)
   }

   public abstract fun listenToEntry(listener: Consumer<Entry<Any, *>>) {
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun <T, E extends Entry<T, E>> trySetQuiet(`$this`: Entry<T, E>, input: Any?) {
         `$this`.trySetQuiet(input)
      }

      @Deprecated
      @JvmStatic
      fun <T, E extends Entry<T, E>> copyValue(`$this`: Entry<T, E>, input: T): T {
         `$this`.copyValue(input)
      }

      @Deprecated
      @JvmStatic
      fun <T, E extends Entry<T, E>> serializeEntry(`$this`: Entry<T, E>, input: T?, flags: Byte): ValidationResult<TomlElement> {
         `$this`.serializeEntry(input, flags)
      }

      @Deprecated
      @JvmStatic
      fun <T, E extends Entry<T, E>> deserializeEntry(`$this`: Entry<T, E>, toml: TomlElement, fieldName: java.lang.String, flags: Byte): ValidationResult<T> {
         `$this`.deserializeEntry(toml, fieldName, flags)
      }

      @Deprecated
      @JvmStatic
      fun <T, E extends Entry<T, E>> deserializedChanged(`$this`: Entry<T, E>, old: Any?, var2: Any?): Boolean {
         `$this`.deserializedChanged(old, var2)
      }

      @Deprecated
      @JvmStatic
      fun <T, E extends Entry<T, E>> widgetAndTooltipEntry(`$this`: Entry<T, E>, choicePredicate: ChoiceValidator<T>): AbstractWidget {
         `$this`.widgetAndTooltipEntry(choicePredicate)
      }

      @Deprecated
      @JvmStatic
      fun <T, E extends Entry<T, E>> setFlag(`$this`: Entry<T, E>, flag: EntryFlag.Flag) {
         `$this`.setFlag(flag)
      }

      @Deprecated
      @JvmStatic
      fun <T, E extends Entry<T, E>> hasFlag(`$this`: Entry<T, E>, flag: EntryFlag.Flag): Boolean {
         `$this`.hasFlag(flag)
      }

      @Deprecated
      @JvmStatic
      fun <T, E extends Entry<T, E>> flags(`$this`: Entry<T, E>): Byte {
         `$this`.flags()
      }
   }
}
