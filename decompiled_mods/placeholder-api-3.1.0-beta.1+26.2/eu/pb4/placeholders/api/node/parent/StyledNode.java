package eu.pb4.placeholders.api.node.parent;

import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.node.TextNode;
import eu.pb4.placeholders.api.parsers.NodeParser;
import java.net.URI;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.ChangePage;
import net.minecraft.network.chat.ClickEvent.CopyToClipboard;
import net.minecraft.network.chat.ClickEvent.OpenFile;
import net.minecraft.network.chat.ClickEvent.OpenUrl;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.ClickEvent.SuggestCommand;
import net.minecraft.network.chat.HoverEvent.Action;
import org.jspecify.annotations.Nullable;

public final class StyledNode extends SimpleStylingNode {
   private final Style style;
   private final StyledNode.HoverData<?> hoverValue;
   private final TextNode clickValue;
   private final TextNode insertion;

   public StyledNode(
      TextNode[] children, Style style, StyledNode.@Nullable HoverData<?> hoverValue, @Nullable TextNode clickValue, @Nullable TextNode insertion
   ) {
      super(children);
      this.style = style;
      this.hoverValue = hoverValue;
      this.clickValue = clickValue;
      this.insertion = insertion;
   }

   public StyledNode(TextNode[] children, Style style, @Nullable ParentNode hoverValue, @Nullable TextNode clickValue, @Nullable TextNode insertion) {
      this(children, style, hoverValue != null ? new StyledNode.HoverData<>(HoverNode.Action.TEXT_NODE, hoverValue) : null, clickValue, insertion);
   }

   @Override
   public Style style(ParserContext context) {
      Style style = this.style;
      if (this.hoverValue != null && style.getHoverEvent() != null && style.getHoverEvent().action() == Action.SHOW_TEXT) {
         style = style.withHoverEvent(this.hoverValue.toVanilla(context));
      }

      if (this.clickValue != null && style.getClickEvent() != null) {
         String node = this.clickValue.toComponent(context, true).getString();
         switch (style.getClickEvent().action()) {
            case OPEN_URL:
               try {
                  style = style.withClickEvent(new OpenUrl(URI.create(node)));
               } catch (Exception var6) {
               }
               break;
            case CHANGE_PAGE:
               try {
                  style = style.withClickEvent(new ChangePage(Integer.parseInt(node)));
               } catch (Exception var5) {
               }
               break;
            case OPEN_FILE:
               style = style.withClickEvent(new OpenFile(node));
               break;
            case RUN_COMMAND:
               style = style.withClickEvent(new RunCommand(node));
               break;
            case SUGGEST_COMMAND:
               style = style.withClickEvent(new SuggestCommand(node));
               break;
            case COPY_TO_CLIPBOARD:
               style = style.withClickEvent(new CopyToClipboard(node));
         }
      }

      if (this.insertion != null) {
         style = style.withInsertion(this.insertion.toComponent(context, true).getString());
      }

      return style;
   }

   public Style rawStyle() {
      return this.style;
   }

   public StyledNode.@Nullable HoverData<?> hover() {
      return this.hoverValue;
   }

   public @Nullable TextNode clickValue() {
      return this.clickValue;
   }

   public @Nullable TextNode insertion() {
      return this.insertion;
   }

   @Override
   public ParentTextNode copyWith(TextNode[] children) {
      return new StyledNode(children, this.style, this.hoverValue, this.clickValue, this.insertion);
   }

   @Override
   public ParentTextNode copyWith(TextNode[] children, NodeParser parser) {
      return new StyledNode(
         children,
         this.style,
         this.hoverValue != null ? this.hoverValue.parse(parser) : null,
         this.clickValue != null ? TextNode.asSingle(parser.parseNodes(this.clickValue)) : null,
         this.insertion != null ? TextNode.asSingle(parser.parseNodes(this.insertion)) : null
      );
   }

   @Override
   public boolean isDynamicNoChildren() {
      return this.clickValue != null && this.clickValue.isDynamic()
         || this.hoverValue != null && this.hoverValue.isDynamic()
         || this.insertion != null && this.insertion.isDynamic();
   }

   @Override
   public String toString() {
      return "StyledNode{style=" + this.style + ", hoverValue=" + this.hoverValue + ", clickValue=" + this.clickValue + ", insertion=" + this.insertion + "}";
   }

   public record HoverData<T>(HoverNode.Action<T, ?> action, T data) {
      public StyledNode.HoverData<T> parse(NodeParser parser) {
         if (this.action == HoverNode.Action.TEXT_NODE) {
            return new StyledNode.HoverData<>(this.action, (T)parser.parseNode((TextNode)this.data));
         } else if (this.action == HoverNode.Action.ENTITY_NODE && ((HoverNode.EntityNodeContent)this.data).name() != null) {
            HoverNode.EntityNodeContent data = (HoverNode.EntityNodeContent)this.data;
            return new StyledNode.HoverData<>(this.action, (T)(new HoverNode.EntityNodeContent(data.entityType(), data.uuid(), parser.parseNode(data.name()))));
         } else {
            return this;
         }
      }

      public boolean isDynamic() {
         if (this.action == HoverNode.Action.TEXT_NODE) {
            return ((TextNode)this.data).isDynamic();
         } else {
            return this.action == HoverNode.Action.ENTITY_NODE && ((HoverNode.EntityNodeContent)this.data).name() != null
               ? ((HoverNode.EntityNodeContent)this.data).name().isDynamic()
               : this.action == HoverNode.Action.LAZY_ITEM_STACK;
         }
      }

      public @Nullable HoverEvent toVanilla(ParserContext context) {
         return HoverNode.toVanilla(this.action, this.data, context);
      }
   }
}
