package me.fzzyhmstrs.fzzy_config.util

import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import java.util.ArrayList
import java.util.Locale
import java.util.concurrent.CompletableFuture
import java.util.function.Predicate
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.entry.EntrySuggester
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.resources.Identifier

@SourceDebugExtension(["SMAP\nAllowableIdentifiers.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AllowableIdentifiers.kt\nme/fzzyhmstrs/fzzy_config/util/AllowableIdentifiers\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,111:1\n777#2:112\n873#2,2:113\n*S KotlinDebug\n*F\n+ 1 AllowableIdentifiers.kt\nme/fzzyhmstrs/fzzy_config/util/AllowableIdentifiers\n*L\n87#1:112\n87#1:113,2\n*E\n"])
public class AllowableIdentifiers @JvmOverloads  public constructor(predicate: Predicate<Identifier>,
      supplier: Supplier<List<Identifier>>,
      cache: Boolean = false
   ) :
   EntryValidator<Identifier>,
   EntrySuggester<Identifier> {
   private final val predicate: Predicate<Identifier>
   private final val supplier: Supplier<List<Identifier>>
   private final val cache: Boolean

   private final val cached: List<Identifier>
      private final get() {
         return this.cached$delegate.getValue() as MutableList<Identifier>
      }


   init {
      this.predicate = predicate
      this.supplier = supplier
      this.cache = cache
      this.cached$delegate = LazyKt.lazy({ 
         `this$0`.supplier.get() as java.util.List
      })
   }

   public fun test(identifier: Identifier): Boolean {
      return this.predicate.test(identifier)
   }

   public fun get(): List<Identifier> {
      val var10000: java.util.List
      if (this.cache) {
         var10000 = this.cached
      } else {
         val var1: Any = this.supplier.get()
         var10000 = var1 as java.util.List
      }

      return var10000
   }

   public override fun getSuggestions(input: String, cursor: Int, choiceValidator: ChoiceValidator<Identifier>): CompletableFuture<Suggestions> {
      val var10000: java.lang.String = input.substring(0, cursor)
      val var10003: Locale = Locale.ROOT
      val var17: java.lang.String = var10000.toLowerCase(var10003)
      val builder: SuggestionsBuilder = SuggestionsBuilder(var10000, var17, 0)
      val `$this$filterTo$iv$iv`: java.lang.Iterable = this.get()
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
         if (choiceValidator.validateEntry(`element$iv$iv` as Identifier, EntryValidator.ValidationType.STRONG).isValid()) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      val var16: CompletableFuture = SharedSuggestionProvider.suggestResource(`destination$iv$iv` as java.util.List, builder)
      return var16
   }

   public open fun validateEntry(input: Identifier, type: ValidationType): ValidationResult<Identifier> {
      return if (type === EntryValidator.ValidationType.WEAK)
         ValidationResult.Companion.success(input)
         else
         ValidationResult.Companion.predicated(input, this.test(input), ValidationResult.Errors.INSTANCE.INVALID, { b: ValidationResult.ErrorEntry.Builder ->
            b.content("Identifier invalid or not allowed")
         })
      }

   @JvmOverloads
   fun AllowableIdentifiers(predicate: Predicate<Identifier>, supplier: Supplier<java.util.List<Identifier>>) {
      this(predicate, supplier, false, 4, null)
   }

   public companion object {
      public final val ANY: AllowableIdentifiers
   }
}
