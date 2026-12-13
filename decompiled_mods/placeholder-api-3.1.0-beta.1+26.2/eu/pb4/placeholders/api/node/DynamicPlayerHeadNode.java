package eu.pb4.placeholders.api.node;

import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.impl.GeneralUtils;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.objects.PlayerSprite;
import net.minecraft.world.item.component.ResolvableProfile;

public record DynamicPlayerHeadNode(TextNode name, boolean hat, DynamicPlayerHeadNode.Type type, Optional<TextNode> fallback) implements TextNode {
   @Override
   public Component toComponent(ParserContext context, boolean removeBackslashes) {
      String val = this.name.toComponent(context).getString();
      Optional<Component> fallback = this.fallback.map(x -> x.toComponent(context, removeBackslashes));
      if (this.type == DynamicPlayerHeadNode.Type.UUID || this.type == DynamicPlayerHeadNode.Type.EITHER) {
         try {
            return GeneralUtils.objectComponent(new PlayerSprite(ResolvableProfile.createUnresolved(UUID.fromString(val)), this.hat), fallback);
         } catch (Throwable var7) {
         }
      }

      if (this.type == DynamicPlayerHeadNode.Type.NAME || this.type == DynamicPlayerHeadNode.Type.EITHER) {
         try {
            return GeneralUtils.objectComponent(new PlayerSprite(ResolvableProfile.createUnresolved(val), this.hat), fallback);
         } catch (Throwable var6) {
         }
      }

      return GeneralUtils.objectComponent(new PlayerSprite(ResolvableProfile.createUnresolved(""), this.hat), fallback);
   }

   public enum Type {
      UUID,
      NAME,
      EITHER;
   }
}
