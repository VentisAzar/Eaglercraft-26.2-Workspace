package me.fzzyhmstrs.fzzy_config.entry

import com.mojang.brigadier.suggestion.Suggestions
import java.util.concurrent.CompletableFuture
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator

@FunctionalInterface
public fun interface EntrySuggester<T> {
   public abstract fun getSuggestions(input: String, cursor: Int, choiceValidator: ChoiceValidator<Any>): CompletableFuture<Suggestions> {
   }
}
