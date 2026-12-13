package eu.pb4.placeholders.api.node.parent;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DynamicOps;
import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.node.TextNode;
import eu.pb4.placeholders.api.parsers.NodeParser;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.EntityTooltipInfo;
import net.minecraft.network.chat.HoverEvent.ShowEntity;
import net.minecraft.network.chat.HoverEvent.ShowItem;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStackTemplate;
import org.jspecify.annotations.Nullable;

public final class HoverNode<T, H> extends SimpleStylingNode {
   private final HoverNode.Action<T, H> action;
   private final T value;

   public HoverNode(TextNode[] children, HoverNode.Action<T, H> action, T value) {
      super(children);
      this.action = action;
      this.value = value;
   }

   public HoverNode.Action<T, H> action() {
      return this.action;
   }

   public T value() {
      return this.value;
   }

   @Override
   protected Style style(ParserContext context) {
      return Style.EMPTY.withHoverEvent(toVanilla(this.action, this.value, context));
   }

   @Override
   public ParentTextNode copyWith(TextNode[] children) {
      return new HoverNode<>(children, this.action, this.value);
   }

   @Override
   public ParentTextNode copyWith(TextNode[] children, NodeParser parser) {
      if (this.value == null) {
         return this.copyWith(children);
      } else if (this.action == HoverNode.Action.TEXT_NODE) {
         return new HoverNode<>(children, HoverNode.Action.TEXT_NODE, parser.parseNode((TextNode)this.value));
      } else if (this.action == HoverNode.Action.ENTITY_NODE && ((HoverNode.EntityNodeContent)this.value).name != null) {
         HoverNode.EntityNodeContent val = (HoverNode.EntityNodeContent)this.value;
         return new HoverNode<>(children, HoverNode.Action.ENTITY_NODE, new HoverNode.EntityNodeContent(val.entityType, val.uuid, parser.parseNode(val.name)));
      } else if (this.action == HoverNode.Action.LAZY_ITEM_STACK && ((HoverNode.LazyItemStackNodeContent)this.value).identifier != null) {
         HoverNode.LazyItemStackNodeContent<T> val = (HoverNode.LazyItemStackNodeContent<T>)this.value;
         return new HoverNode<>(
            children, HoverNode.Action.LAZY_ITEM_STACK, new HoverNode.LazyItemStackNodeContent(val.identifier, val.count, val.ops, val.componentMap)
         );
      } else if (this.action == HoverNode.Action.VANILLA_ITEM_STACK && ((ShowItem)this.value).item() != null) {
         ItemStackTemplate val = ((ShowItem)this.value).item();
         return new HoverNode<>(children, HoverNode.Action.VANILLA_ITEM_STACK, new ShowItem(val));
      } else if (this.action == HoverNode.Action.VANILLA_ENTITY && ((ShowEntity)this.value).entity() != null) {
         EntityTooltipInfo val = ((ShowEntity)this.value).entity();
         return new HoverNode<>(children, HoverNode.Action.VANILLA_ENTITY, new ShowEntity(val));
      } else {
         return this.copyWith(children);
      }
   }

   public static <T> @Nullable HoverEvent toVanilla(HoverNode.Action<T, ?> action, T value, ParserContext context) {
      if (action == HoverNode.Action.TEXT_NODE) {
         return new ShowText(((TextNode)value).toComponent(context.copyWithoutNodeContext(), true));
      }

      if (action == HoverNode.Action.ENTITY_NODE) {
         return new ShowEntity(((HoverNode.EntityNodeContent)value).toVanilla(context.copyWithoutNodeContext()));
      }

      if (action == HoverNode.Action.LAZY_ITEM_STACK) {
         if (context.contains(ParserContext.Key.HOLDER_LOOKUP)) {
            Provider wrapper = context.getOrThrow(ParserContext.Key.HOLDER_LOOKUP);
            return new ShowItem(((HoverNode.LazyItemStackNodeContent)value).toVanilla(wrapper));
         } else {
            return null;
         }
      } else if (action == HoverNode.Action.VANILLA_ITEM_STACK) {
         return new ShowItem(((ShowItem)value).item());
      } else {
         return action == HoverNode.Action.VANILLA_ENTITY ? new ShowEntity(((ShowEntity)value).entity()) : null;
      }
   }

   @Override
   public String toString() {
      return "HoverNode{value=" + this.value + ", children=" + Arrays.toString(this.children) + "}";
   }

   @Override
   public boolean isDynamicNoChildren() {
      return this.action == HoverNode.Action.TEXT_NODE && ((TextNode)this.value).isDynamic()
         || this.action == HoverNode.Action.ENTITY_NODE && ((HoverNode.EntityNodeContent)this.value).name.isDynamic()
         || this.action == HoverNode.Action.LAZY_ITEM_STACK;
   }

   public record Action<T, H>(net.minecraft.network.chat.HoverEvent.Action vanillaType) {
      public static final HoverNode.Action<TextNode, ShowText> TEXT_NODE = new HoverNode.Action<>(net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT);
      public static final HoverNode.Action<HoverNode.LazyItemStackNodeContent<?>, ShowItem> LAZY_ITEM_STACK = new HoverNode.Action<>(
         net.minecraft.network.chat.HoverEvent.Action.SHOW_ITEM
      );
      public static final HoverNode.Action<HoverNode.EntityNodeContent, ShowEntity> ENTITY_NODE = new HoverNode.Action<>(
         net.minecraft.network.chat.HoverEvent.Action.SHOW_ENTITY
      );
      public static final HoverNode.Action<ShowItem, ShowItem> VANILLA_ITEM_STACK = new HoverNode.Action<>(
         net.minecraft.network.chat.HoverEvent.Action.SHOW_ITEM
      );
      public static final HoverNode.Action<ShowEntity, ShowEntity> VANILLA_ENTITY = new HoverNode.Action<>(
         net.minecraft.network.chat.HoverEvent.Action.SHOW_ENTITY
      );

      @Override
      public String toString() {
         return "HoverNode$Action{vanillaType={" + this.vanillaType.name() + "}}";
      }
   }

   public record EntityNodeContent(EntityType<?> entityType, UUID uuid, @Nullable TextNode name) {
      public EntityTooltipInfo toVanilla(ParserContext context) {
         return new EntityTooltipInfo(this.entityType, this.uuid, Optional.ofNullable(this.name != null ? this.name.toComponent(context, true) : null));
      }

      @Override
      public String toString() {
         return "HoverNode$EntityNodeContent{id="
            + EntityType.getKey(this.entityType).toString()
            + ",uuid=["
            + this.uuid.toString()
            + "],name={"
            + (this.name != null ? this.name.toComponent().tryCollapseToString() : "<NULL>")
            + "}}";
      }
   }

   public record LazyItemStackNodeContent<T>(Identifier identifier, int count, DynamicOps<T> ops, T componentMap) {
      public ItemStackTemplate toVanilla(Provider lookup) {
         DataComponentPatch patch = DataComponentPatch.EMPTY;
         if (this.componentMap != null) {
            patch = (DataComponentPatch)((Pair)DataComponentPatch.CODEC.decode(lookup.createSerializationContext(this.ops), this.componentMap).getOrThrow())
               .getFirst();
         }

         return new ItemStackTemplate(lookup.lookupOrThrow(Registries.ITEM).getOrThrow(ResourceKey.create(Registries.ITEM, this.identifier)), this.count, patch);
      }

      @Override
      public String toString() {
         return "HoverNode$LazyItemStackNodeContent{id="
            + this.identifier.toString()
            + ",count="
            + this.count
            + ",ops=["
            + this.ops.toString()
            + "],components={"
            + this.componentMap.toString()
            + "}}";
      }
   }
}
