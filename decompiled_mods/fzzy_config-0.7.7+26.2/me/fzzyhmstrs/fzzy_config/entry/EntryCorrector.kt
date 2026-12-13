package me.fzzyhmstrs.fzzy_config.entry

import java.util.function.Predicate
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.util.ValidationResult

@FunctionalInterface
public fun interface EntryCorrector<T> {
   public abstract fun correctEntry(input: Any, type: ValidationType): ValidationResult<Any> {
   }

   public abstract class AbstractBuilder<T, E extends EntryCorrector.AbstractBuilder<T, E>> {
      private final var ifStrong: EntryCorrector<Any> = { i: Any, var1: EntryValidator.ValidationType ->
         ValidationResult.Companion.success(i)
      }

      private final var ifWeak: EntryCorrector<Any> = { i: Any, var1: EntryValidator.ValidationType ->
         ValidationResult.Companion.success(i)
      }

      protected abstract fun builder(): Any {
      }

      public fun strong(corrector: EntryCorrector<Any>): Any {
         this.ifStrong = corrector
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

      public fun weak(corrector: EntryCorrector<Any>): Any {
         this.ifWeak = corrector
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

      public fun both(corrector: EntryCorrector<Any>): Any {
         this.ifStrong = corrector
         this.ifWeak = corrector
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

      public fun buildCorrector(): EntryCorrector<Any> {
         return { i: Any, t: EntryValidator.ValidationType ->
            if (t === EntryValidator.ValidationType.WEAK) `this$0`.ifWeak.correctEntry((T)i, t) else `this$0`.ifStrong.correctEntry((T)i, t)
         }
      }
   }

   public class Builder<T> : EntryCorrector.AbstractBuilder<T, EntryCorrector.Builder<T>> {
      protected open fun builder(): me.fzzyhmstrs.fzzy_config.entry.EntryCorrector.Builder<Any> {
         return this
      }
   }
}
