package team.creative.creativecore.common.test;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

public class CreativeTestArgument implements ArgumentType<String> {
   public static CreativeTestArgument test() {
      return new CreativeTestArgument();
   }

   public static CreativeTest getTest(CommandContext<?> context, String name) {
      String testName = (String)context.getArgument(name, String.class);
      return CreativeTestRegistry.REGISTRY.get(testName);
   }

   public String parse(StringReader reader) throws CommandSyntaxException {
      int start = reader.getCursor();
      String result = reader.readString();
      if (!this.isAllowed(result)) {
         reader.setCursor(start);
         throw new CommandSyntaxException(new SimpleCommandExceptionType(new LiteralMessage("Invalid Test")), Component.translatable("invalid_test"));
      } else {
         return result;
      }
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      return context.getSource() instanceof SharedSuggestionProvider ? SharedSuggestionProvider.suggest(this.getAll(), builder) : Suggestions.empty();
   }

   public Collection<String> getExamples() {
      return this.getAll();
   }

   public Collection<String> getAll() {
      return CreativeTestRegistry.REGISTRY.keys();
   }

   public boolean isAllowed(String result) {
      return CreativeTestRegistry.REGISTRY.contains(result);
   }
}
