package me.fzzyhmstrs.fzzy_config.validation.misc

import java.util.ArrayList
import java.util.function.Function
import java.util.function.Predicate
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.util.ValidationResult

public open class ChoiceValidator<T>(predicate: me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator.ValuesPredicate<Any>) : EntryValidator<T> {
   private final val predicate: me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator.ValuesPredicate<Any>

   init {
      this.predicate = predicate
   }

   public override fun validateEntry(input: Any, type: ValidationType): ValidationResult<Any> {
      return ValidationResult.Companion
         .predicated((T)input, this.predicate.test((T)input), ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, { b: ValidationResult.ErrorEntry.Builder ->
            b.content("Value not allowed")
         })
      }

   public fun <N> convert(disallowedConverter: Function<in Any, N>?, allowableConverter: Function<in Any, N>?): ChoiceValidator<N> {
      return ChoiceValidator(this.predicate.convert(disallowedConverter, allowableConverter))
   }

   public companion object {
      public fun <T> any(): ChoiceValidator<T> {
         return ChoiceValidator<>(ChoiceValidator.ValuesPredicate<>(null, null))
      }
   }

   @SourceDebugExtension(["SMAP\nChoiceValidator.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ChoiceValidator.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ChoiceValidator$ValuesPredicate\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,74:1\n1586#2:75\n1661#2,3:76\n1586#2:79\n1661#2,3:80\n1586#2:83\n1661#2,3:84\n1586#2:87\n1661#2,3:88\n*S KotlinDebug\n*F\n+ 1 ChoiceValidator.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ChoiceValidator$ValuesPredicate\n*L\n54#1:75\n54#1:76,3\n59#1:79\n59#1:80,3\n63#1:83\n63#1:84,3\n63#1:87\n63#1:88,3\n*E\n"])
   public class ValuesPredicate<T>(disallowedValues: List<Any>?, allowableValues: List<Any>?) : Predicate<T> {
      private final val disallowedValues: List<Any>?
      private final val allowableValues: List<Any>?

      init {
         this.disallowedValues = disallowedValues
         this.allowableValues = allowableValues
      }

      public override fun test(t: Any): Boolean {
         return if (this.disallowedValues != null)
            (if (this.allowableValues != null) !this.disallowedValues.contains(t) && this.allowableValues.contains(t) else !this.disallowedValues.contains(t))
            else
            this.allowableValues == null || this.allowableValues.contains(t)
         }

      public fun <N> convert(disallowedConverter: Function<in Any, N>?, allowableConverter: Function<in Any, N>?): me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator.ValuesPredicate<
            N
         > {
         val var10000: ChoiceValidator.ValuesPredicate
         if (this.disallowedValues == null) {
            if (this.allowableValues == null) {
               var10000 = ChoiceValidator.ValuesPredicate(null, null)
            } else {
               if (allowableConverter == null) {
                  throw IllegalStateException("Allowable converter null")
               }

               val `$this$map$iv`: java.lang.Iterable = this.allowableValues
               val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.allowableValues, 10))

               for (`item$iv$iv` in `$this$map$iv`) {
                  `destination$iv$iv`.add(allowableConverter.apply(`item$iv$iv`))
               }

               var10000 = ChoiceValidator.ValuesPredicate(null, `destination$iv$iv` as MutableList<T>)
            }
         } else if (this.allowableValues == null) {
            if (disallowedConverter == null) {
               throw IllegalStateException("Disallowed converter null")
            }

            val var26: java.lang.Iterable = this.disallowedValues
            val var29: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.disallowedValues, 10))

            for (var38 in var26) {
               var29.add(disallowedConverter.apply(var38))
            }

            var10000 = ChoiceValidator.ValuesPredicate(var29 as MutableList<T>, null)
         } else {
            if (allowableConverter == null) {
               throw IllegalStateException("Allowable converter null")
            }

            if (disallowedConverter == null) {
               throw IllegalStateException("Disallowed converter null")
            }

            val var27: java.lang.Iterable = this.disallowedValues
            var var30: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.disallowedValues, 10))

            for (var39 in var27) {
               var30.add(disallowedConverter.apply(var39))
            }

            val var52: java.util.List = var30 as java.util.List
            val var22: java.lang.Iterable = this.allowableValues
            var30 = ArrayList(CollectionsKt.collectionSizeOrDefault(this.allowableValues, 10))

            for (var40 in var22) {
               var30.add(allowableConverter.apply(var40))
            }

            var10000 = ChoiceValidator.ValuesPredicate(var52, var30 as MutableList<T>)
         }

         return var10000
      }
   }
}
