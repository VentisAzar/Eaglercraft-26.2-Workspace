package eu.pb4.placeholders.api.node;

import eu.pb4.placeholders.api.ParserContext;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public record DynamicTextNode(String id, ParserContext.Key<Function<String, Component>> key) implements TextNode {
   public static DynamicTextNode of(String id, ParserContext.Key<Function<String, Component>> key) {
      return new DynamicTextNode(id, key);
   }

   public static ParserContext.Key<Function<String, @Nullable Component>> key(String id) {
      return ParserContext.Key.of("dynamic:" + id, (Class<Function<String, Component>>)null);
   }

   @Override
   public Component toComponent(ParserContext context, boolean removeBackslashes) {
      Function<String, Component> x = context.get(this.key);
      if (x != null) {
         Component t = x.apply(this.id);
         return (Component)(t != null
            ? t
            : Component.literal("[INVALID KEY " + this.key.key() + " | " + this.id + "]").withStyle(ChatFormatting.ITALIC).withColor(16711680));
      } else {
         return Component.literal("[MISSING CONTEXT FOR " + this.key.key() + " | " + this.id + "]").withStyle(ChatFormatting.ITALIC).withColor(16711680);
      }
   }

   @Override
   public boolean isDynamic() {
      return true;
   }
}
