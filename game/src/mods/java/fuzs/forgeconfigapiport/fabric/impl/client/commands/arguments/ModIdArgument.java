package fuzs.forgeconfigapiport.fabric.impl.client.commands.arguments;

import com.google.common.base.Predicates;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.SharedSuggestionProvider;

public class ModIdArgument implements ArgumentType<String> {
   private static final List<String> EXAMPLES = Arrays.asList("fabric", "modmenu");
   private final Predicate<String> filter;

   private ModIdArgument(Predicate<String> filter) {
      this.filter = filter;
   }

   public static ModIdArgument modIdArgument() {
      return new ModIdArgument(Predicates.alwaysTrue());
   }

   public static ModIdArgument modIdArgument(Predicate<String> filter) {
      return new ModIdArgument(filter);
   }

   public String parse(StringReader reader) {
      return reader.readUnquotedString();
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      return SharedSuggestionProvider.suggest(
         FabricLoader.getInstance().getAllMods().stream().map(modContainer -> modContainer.getMetadata().getId()).filter(this.filter), builder
      );
   }

   public Collection<String> getExamples() {
      return EXAMPLES;
   }
}
