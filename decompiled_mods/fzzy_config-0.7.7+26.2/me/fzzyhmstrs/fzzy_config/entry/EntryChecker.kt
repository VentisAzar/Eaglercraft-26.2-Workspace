package me.fzzyhmstrs.fzzy_config.entry

import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.util.ValidationResult

public interface EntryChecker<T> : EntryValidator<T>, EntryCorrector<T> {
   @JvmStatic
   EntryChecker.Companion Companion = EntryChecker.Companion.$$INSTANCE;

   public companion object {
      public fun <T> any(): EntryChecker<T> {
         return EntryChecker.Impl<>({ s: Any, var1: EntryValidator.ValidationType ->
            ValidationResult.Companion.success(s)
         }, { s: Any, var1: EntryValidator.ValidationType ->
            ValidationResult.Companion.success(s)
         })
      }
   }

   public class Impl<T>(validator: EntryValidator<Any>, corrector: EntryCorrector<Any>) : EntryChecker<T> {
      private final val validator: EntryValidator<Any>
      private final val corrector: EntryCorrector<Any>

      init {
         this.validator = validator
         this.corrector = corrector
      }

      public override fun validateEntry(input: Any, type: ValidationType): ValidationResult<Any> {
         return this.validator.validateEntry((T)input, type)
      }

      public override fun correctEntry(input: Any, type: ValidationType): ValidationResult<Any> {
         return this.corrector.correctEntry((T)input, type)
      }
   }
}
