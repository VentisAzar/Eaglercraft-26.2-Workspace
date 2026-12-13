package eu.pb4.placeholders.api.node;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.arguments.StringArgs;
import eu.pb4.placeholders.impl.StringArgOps;
import java.util.Optional;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CompilableString;

public record SelectorNode(TextNode selector, Optional<TextNode> separator) implements TextNode {
   @Override
   public Component toComponent(ParserContext context, boolean removeBackslashes) {
      Provider ctx = context.get(ParserContext.Key.HOLDER_LOOKUP);
      String selectorBacking = this.selector.toComponent(context, removeBackslashes).getString();
      DataResult<Pair<CompilableString<EntitySelector>, Either<String, StringArgs>>> pattern = EntitySelector.COMPILABLE_CODEC
         .decode((DynamicOps)(ctx != null ? ctx.createSerializationContext(StringArgOps.INSTANCE) : StringArgOps.INSTANCE), Either.left(selectorBacking));
      return pattern.isError()
         ? Component.literal(selectorBacking)
         : Component.selector((CompilableString)((Pair)pattern.getOrThrow()).getFirst(), this.separator.map(x -> x.toComponent(context, removeBackslashes)));
   }

   @Override
   public boolean isDynamic() {
      return this.separator.isPresent() && this.separator.get().isDynamic();
   }
}
