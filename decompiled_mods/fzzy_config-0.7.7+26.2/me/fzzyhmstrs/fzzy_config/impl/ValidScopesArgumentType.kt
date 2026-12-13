package me.fzzyhmstrs.fzzy_config.impl

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import java.util.concurrent.CompletableFuture
import me.fzzyhmstrs.fzzy_config.registry.ClientConfigRegistry
import net.minecraft.commands.SharedSuggestionProvider

internal class ValidScopesArgumentType : ArgumentType<java.lang.String> {
   public open fun parse(reader: StringReader): String {
      val var10000: java.lang.String = reader.readUnquotedString()
      return var10000
   }

   public open fun <S : Any?> listSuggestions(context: CommandContext<S>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
      val var10000: CompletableFuture = SharedSuggestionProvider.suggest(ClientConfigRegistry.INSTANCE.getScreenScopes$fzzy_config(), builder)
      return var10000
   }

   public open fun getExamples(): MutableCollection<String> {
      return SetsKt.mutableSetOf(arrayOf("my_mod", "mod_id", "fzzy_config"))
   }

   public companion object {
      public fun getValidScope(context: CommandContext<*>, name: String?): String? {
         return context.getArgument(name, java.lang.String.class) as java.lang.String
      }
   }
}
