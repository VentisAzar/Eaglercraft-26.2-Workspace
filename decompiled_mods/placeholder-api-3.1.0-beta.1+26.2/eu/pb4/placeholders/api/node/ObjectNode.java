package eu.pb4.placeholders.api.node;

import eu.pb4.placeholders.api.ParserContext;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.objects.ObjectInfo;

public record ObjectNode(ObjectInfo content, Optional<TextNode> fallback) implements TextNode {
   public ObjectNode(ObjectInfo content) {
      this(content, Optional.empty());
   }

   @Override
   public Component toComponent(ParserContext context, boolean removeBackslashes) {
      return this.fallback.isEmpty()
         ? Component.object(this.content)
         : Component.object(this.content, this.fallback.orElseThrow().toComponent(context, removeBackslashes));
   }
}
