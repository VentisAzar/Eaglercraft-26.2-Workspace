package eu.pb4.placeholders.api.node.parent;

import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.JsonOps;
import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.arguments.StringArgs;
import eu.pb4.placeholders.api.node.TextNode;
import eu.pb4.placeholders.api.parsers.NodeParser;
import eu.pb4.placeholders.impl.StringArgOps;
import java.net.URI;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.network.chat.ClickEvent.ChangePage;
import net.minecraft.network.chat.ClickEvent.CopyToClipboard;
import net.minecraft.network.chat.ClickEvent.Custom;
import net.minecraft.network.chat.ClickEvent.OpenFile;
import net.minecraft.network.chat.ClickEvent.OpenUrl;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.ClickEvent.ShowDialog;
import net.minecraft.network.chat.ClickEvent.SuggestCommand;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.dialog.Dialog;
import org.jspecify.annotations.Nullable;

public final class ClickActionNode extends SimpleStylingNode {
   private static final Provider DEFAULT_WRAPPER = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
   private final Action action;
   private final TextNode value;
   private final @Nullable Either<TextNode, StringArgs> data;

   public ClickActionNode(TextNode[] children, Action action, TextNode value) {
      this(children, action, value, null);
   }

   public ClickActionNode(TextNode[] children, Action action, TextNode value, @Nullable Either<TextNode, StringArgs> data) {
      super(children);
      this.action = action;
      this.value = value;
      this.data = data;
   }

   public Action clickEventAction() {
      return this.action;
   }

   public TextNode value() {
      return this.value;
   }

   @Override
   protected Style style(ParserContext context) {
      return switch (this.action) {
         case OPEN_URL -> {
            Style var22;
            try {
               var22 = Style.EMPTY.withClickEvent(new OpenUrl(URI.create(this.value.toComponent(context).getString())));
            } catch (Exception ignored) {
               var22 = Style.EMPTY;
               yield var22;
            }

            yield var22;
         }
         case CHANGE_PAGE -> {
            Style var20;
            try {
               var20 = Style.EMPTY.withClickEvent(new ChangePage(Integer.parseInt(this.value.toComponent(context).getString())));
            } catch (Exception ignored) {
               var20 = Style.EMPTY;
               yield var20;
            }

            yield var20;
         }
         case OPEN_FILE -> {
            Style var18 = Style.EMPTY.withClickEvent(new OpenFile(this.value.toComponent(context).getString()));
            yield var18;
         }
         case RUN_COMMAND -> {
            Style var17 = Style.EMPTY.withClickEvent(new RunCommand(this.value.toComponent(context).getString()));
            yield var17;
         }
         case SUGGEST_COMMAND -> {
            Style var16 = Style.EMPTY.withClickEvent(new SuggestCommand(this.value.toComponent(context).getString()));
            yield var16;
         }
         case COPY_TO_CLIPBOARD -> {
            Style var15 = Style.EMPTY.withClickEvent(new CopyToClipboard(this.value.toComponent(context).getString()));
            yield var15;
         }
         case CUSTOM -> {
            Style var14;
            try {
               Provider wrapper;
               if (context.contains(ParserContext.Key.HOLDER_LOOKUP)) {
                  wrapper = context.getOrThrow(ParserContext.Key.HOLDER_LOOKUP);
               } else {
                  wrapper = DEFAULT_WRAPPER;
               }

               var14 = Style.EMPTY
                  .withClickEvent(
                     new Custom(
                        Identifier.parse(this.value.toComponent(context).getString()),
                        this.data == null
                           ? Optional.empty()
                           : Optional.of(
                              this.data.left().isPresent()
                                 ? (Tag)TagParser.create(wrapper.createSerializationContext(NbtOps.INSTANCE))
                                    .parseFully(((TextNode)this.data.left().orElseThrow()).toComponent(context).getString())
                                 : StringArgOps.INSTANCE.convertTo(NbtOps.INSTANCE, Either.right((StringArgs)this.data.right().orElseThrow()))
                           )
                     )
                  );
            } catch (Throwable e) {
               var14 = Style.EMPTY;
               yield var14;
            }

            yield var14;
         }
         case SHOW_DIALOG -> {
            Provider wrapper;
            if (context.contains(ParserContext.Key.HOLDER_LOOKUP)) {
               wrapper = context.getOrThrow(ParserContext.Key.HOLDER_LOOKUP);
            } else {
               wrapper = DEFAULT_WRAPPER;
            }

            Holder<Dialog> dialogRegistryEntry = null;
            String data = this.value.toComponent(context).getString();
            Identifier id = Identifier.tryParse(data);
            if (id != null) {
               dialogRegistryEntry = (Holder<Dialog>)wrapper.get(ResourceKey.create(Registries.DIALOG, id)).orElse(null);
            }

            if (dialogRegistryEntry == null) {
               try {
                  dialogRegistryEntry = (Holder<Dialog>)((Pair)Dialog.CODEC
                        .decode(wrapper.createSerializationContext(JsonOps.INSTANCE), JsonParser.parseString(data))
                        .getOrThrow())
                     .getFirst();
               } catch (Throwable var8) {
               }
            }

            if (dialogRegistryEntry != null) {
               Style var2 = Style.EMPTY.withClickEvent(new ShowDialog(dialogRegistryEntry));
               yield var2;
            } else {
               Style var12 = Style.EMPTY;
               yield var12;
            }
         }
         default -> throw new MatchException(null, null);
      };
   }

   @Override
   public ParentTextNode copyWith(TextNode[] children) {
      return new ClickActionNode(children, this.action, this.value, this.data);
   }

   @Override
   public ParentTextNode copyWith(TextNode[] children, NodeParser parser) {
      return new ClickActionNode(
         children,
         this.action,
         TextNode.asSingle(parser.parseNodes(this.value)),
         this.data != null && this.data.left().isPresent()
            ? Either.left(TextNode.asSingle(parser.parseNodes((TextNode)this.data.left().orElseThrow())))
            : this.data
      );
   }

   @Override
   public boolean isDynamicNoChildren() {
      return this.value.isDynamic() || this.data != null && this.data.left().isEmpty() && ((TextNode)this.data.left().orElseThrow()).isDynamic();
   }

   @Override
   public String toString() {
      return "ClickActionNode{action=" + this.action.getSerializedName() + ", value=" + this.value + ", data=" + this.data + "}";
   }
}
