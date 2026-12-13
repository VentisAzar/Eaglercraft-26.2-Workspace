package me.fzzyhmstrs.fzzy_config.entry

import java.util.function.Predicate
import kotlin.enums.EnumEntries
import me.fzzyhmstrs.fzzy_config.util.ValidationResult

@FunctionalInterface
public fun interface EntryValidator<T> {
   public abstract fun validateEntry(input: Any, type: me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType): ValidationResult<Any> {
   }

   public abstract class AbstractBuilder<T, E extends EntryValidator.AbstractBuilder<T, E>> {
      private final var ifStrong: EntryValidator<Any> = { i: Any, var1: EntryValidator.ValidationType ->
         ValidationResult.Companion.success(i)
      }

      private final var ifWeak: EntryValidator<Any> = { i: Any, var1: EntryValidator.ValidationType ->
         ValidationResult.Companion.success(i)
      }

      protected abstract fun builder(): Any {
      }

      public fun strong(validator: EntryValidator<Any>): Any {
         this.ifStrong = validator
         return this.builder()
      }

      public fun strong(predicate: Predicate<Any>, errorMsg: String = ...): Any {
         this.ifStrong = { i: Any, var3: EntryValidator.ValidationType ->
            if (`$predicate`.test(i))
               ValidationResult.Companion.success(i)
               else
               ValidationResult.Companion.error$default(ValidationResult.Companion, i, ValidationResult.Errors.INSTANCE.BASIC, `$errorMsg`, null, 8, null)
            }
         return this.builder()
      }

      public fun weak(validator: EntryValidator<Any>): Any {
         this.ifWeak = validator
         return this.builder()
      }

      public fun weak(predicate: Predicate<Any>, errorMsg: String = ...): Any {
         this.ifWeak = { i: Any, var3: EntryValidator.ValidationType ->
            if (`$predicate`.test(i))
               ValidationResult.Companion.success(i)
               else
               ValidationResult.Companion.error$default(ValidationResult.Companion, i, ValidationResult.Errors.INSTANCE.BASIC, `$errorMsg`, null, 8, null)
            }
         return this.builder()
      }

      public fun both(validator: EntryValidator<Any>): Any {
         this.ifStrong = validator
         this.ifWeak = validator
         return this.builder()
      }

      public fun both(predicate: Predicate<Any>, errorMsg: String = ...): Any {
         this.ifStrong = { i: Any, var3: EntryValidator.ValidationType ->
            if (`$predicate`.test(i))
               ValidationResult.Companion.success(i)
               else
               ValidationResult.Companion.error$default(ValidationResult.Companion, i, ValidationResult.Errors.INSTANCE.BASIC, `$errorMsg`, null, 8, null)
            }
         this.ifWeak = { i: Any, var3: EntryValidator.ValidationType ->
            if (`$predicate`.test(i))
               ValidationResult.Companion.success(i)
               else
               ValidationResult.Companion.error$default(ValidationResult.Companion, i, ValidationResult.Errors.INSTANCE.BASIC, `$errorMsg`, null, 8, null)
            }
         return this.builder()
      }

      public fun buildValidator(): EntryValidator<Any> {
         return { i: Any, t: EntryValidator.ValidationType ->
            if (t === EntryValidator.ValidationType.WEAK) `this$0`.ifWeak.validateEntry((T)i, t) else `this$0`.ifStrong.validateEntry((T)i, t)
         }
      }
   }

   public class Builder<T> : EntryValidator.AbstractBuilder<T, EntryValidator.Builder<T>> {
      protected open fun builder(): me.fzzyhmstrs.fzzy_config.entry.EntryValidator.Builder<Any> {
         return this
      }
   }

   public enum class ValidationType {
      WEAK,
      STRONG;

      @JvmStatic
      fun getEntries(): EnumEntries<EntryValidator.ValidationType> {
         $ENTRIES
      }
   }
}
