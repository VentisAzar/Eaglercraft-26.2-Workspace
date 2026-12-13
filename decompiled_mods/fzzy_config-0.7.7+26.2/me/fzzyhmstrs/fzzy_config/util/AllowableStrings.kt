package me.fzzyhmstrs.fzzy_config.util

import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import java.util.ArrayList
import java.util.Locale
import java.util.concurrent.CompletableFuture
import java.util.function.Predicate
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.entry.EntryChecker
import me.fzzyhmstrs.fzzy_config.entry.EntrySuggester
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.commands.SharedSuggestionProvider

@SourceDebugExtension(["SMAP\nAllowableStrings.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AllowableStrings.kt\nme/fzzyhmstrs/fzzy_config/util/AllowableStrings\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,110:1\n777#2:111\n873#2,2:112\n*S KotlinDebug\n*F\n+ 1 AllowableStrings.kt\nme/fzzyhmstrs/fzzy_config/util/AllowableStrings\n*L\n69#1:111\n69#1:112,2\n*E\n"])
public class AllowableStrings(predicate: Predicate<String>, supplier: Supplier<List<String>>) :
   EntryChecker<java.lang.String>,
   EntrySuggester<java.lang.String> {
   private final val predicate: Predicate<String>
   private final val supplier: Supplier<List<String>>

   init {
      this.predicate = predicate
      this.supplier = supplier
   }

   public fun test(str: String): Boolean {
      return this.predicate.test(str)
   }

   public fun get(): List<String> {
      val var10000: Any = this.supplier.get()
      return var10000 as MutableList<java.lang.String>
   }

   public override fun getSuggestions(input: String, cursor: Int, choiceValidator: ChoiceValidator<String>): CompletableFuture<Suggestions> {
      val var10000: java.lang.String = input.substring(0, cursor)
      val var10003: Locale = Locale.ROOT
      val var17: java.lang.String = var10000.toLowerCase(var10003)
      val builder: SuggestionsBuilder = SuggestionsBuilder(var10000, var17, 0)
      val `$this$filterTo$iv$iv`: java.lang.Iterable = this.get()
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
         if (choiceValidator.validateEntry(`element$iv$iv` as java.lang.String, EntryValidator.ValidationType.STRONG).isValid()) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      val var16: CompletableFuture = SharedSuggestionProvider.suggest(`destination$iv$iv` as java.util.List, builder)
      return var16
   }

   public open fun validateEntry(input: String, type: ValidationType): ValidationResult<String> {
      return if (type === EntryValidator.ValidationType.WEAK)
         ValidationResult.Companion.success(input)
         else
         ValidationResult.Companion.predicated(input, this.test(input), ValidationResult.Errors.INSTANCE.INVALID, { b: ValidationResult.ErrorEntry.Builder ->
            b.content("String invalid or not allowed")
         })
      }

   public open fun correctEntry(input: String, type: ValidationType): ValidationResult<String> {
      return this.validateEntry(input, type)
   }

   public companion object {
      public final val ANY: AllowableStrings
   }
}
