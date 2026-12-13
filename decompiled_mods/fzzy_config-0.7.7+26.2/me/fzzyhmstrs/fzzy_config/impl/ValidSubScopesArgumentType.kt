package me.fzzyhmstrs.fzzy_config.impl

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import java.util.concurrent.CompletableFuture
import me.fzzyhmstrs.fzzy_config.registry.ClientConfigRegistry
import net.minecraft.commands.SharedSuggestionProvider

internal class ValidSubScopesArgumentType : ArgumentType<java.lang.String> {
   public open fun parse(reader: StringReader): String {
      val var10000: java.lang.String = reader.readUnquotedString()
      return var10000
   }

   public open fun <S : Any?> listSuggestions(context: CommandContext<S>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
      var var4: java.lang.String
      try {
         var var10000: java.lang.String = ValidScopesArgumentType.Companion.getValidScope(context, "base_scope")
         if (var10000 == null) {
            var10000 = ""
         }

         var4 = var10000
      } catch (var6: java.lang.Throwable) {
         var4 = ""
      }

      val var7: CompletableFuture = SharedSuggestionProvider.suggest(ClientConfigRegistry.INSTANCE.getSubScreenScopes$fzzy_config(var4), builder)
      return var7
   }

   public open fun getExamples(): MutableCollection<String> {
      return SetsKt.mutableSetOf(arrayOf("my_config", "item_config", "items"))
   }

   public companion object {
      public fun getValidSubScope(context: CommandContext<*>, name: String?): String? {
         return context.getArgument(name, java.lang.String.class) as java.lang.String
      }
   }
}
