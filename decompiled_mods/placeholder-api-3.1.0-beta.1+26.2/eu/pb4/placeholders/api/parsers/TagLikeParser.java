package eu.pb4.placeholders.api.parsers;

import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.Placeholders;
import eu.pb4.placeholders.api.node.DirectComponentNode;
import eu.pb4.placeholders.api.node.DynamicTextNode;
import eu.pb4.placeholders.api.node.LiteralNode;
import eu.pb4.placeholders.api.node.TextNode;
import eu.pb4.placeholders.api.node.TranslatedNode;
import eu.pb4.placeholders.api.node.parent.ParentNode;
import eu.pb4.placeholders.api.node.parent.ParentTextNode;
import eu.pb4.placeholders.api.parsers.format.MultiCharacterFormat;
import eu.pb4.placeholders.api.parsers.format.SingleCharacterFormat;
import eu.pb4.placeholders.impl.placeholder.PlaceholderNode;
import eu.pb4.placeholders.impl.textparser.MultiTagLikeParser;
import eu.pb4.placeholders.impl.textparser.SingleTagLikeParser;
import eu.pb4.placeholders.impl.textparser.providers.LenientFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.tuple.Pair;
import org.jspecify.annotations.Nullable;

public abstract class TagLikeParser implements NodeParser, TagLikeWrapper {
   public static final TagLikeParser.Format TAGS = TagLikeParser.Format.of('<', '>', ' ');
   public static final TagLikeParser.Format TAGS_LENIENT = new LenientFormat();
   public static final TagLikeParser.Format TAGS_LEGACY = new SingleCharacterFormat('<', '>', ':', new char[]{'\''});
   public static final TagLikeParser.Format PLACEHOLDER = TagLikeParser.Format.of('%', '%', ' ');
   public static final TagLikeParser.Format PLACEHOLDER_ALTERNATIVE = TagLikeParser.Format.of('{', '}', ' ');
   public static final TagLikeParser.Format PLACEHOLDER_ALTERNATIVE_DOUBLE = TagLikeParser.Format.of("{{", "}}", " ");
   public static final TagLikeParser.Format PLACEHOLDER_USER = TagLikeParser.Format.of("${", "}", "");
   private static final TextNode[] EMPTY = new TextNode[0];

   public static <Ctx> TagLikeParser placeholder(
      TagLikeParser.Format format, ParserContext.Key<Ctx> contextKey, Placeholders.PlaceholderGetter<Ctx> placeholders
   ) {
      return new SingleTagLikeParser(format, TagLikeParser.Provider.placeholder(contextKey, placeholders));
   }

   public static TagLikeParser placeholder(TagLikeParser.Format format, Function<String, @Nullable TextNode> placeholders) {
      return new SingleTagLikeParser(format, TagLikeParser.Provider.placeholder(placeholders));
   }

   public static TagLikeParser placeholderText(TagLikeParser.Format format, Function<String, @Nullable Component> placeholders) {
      return new SingleTagLikeParser(format, TagLikeParser.Provider.placeholderText(placeholders));
   }

   public static TagLikeParser placeholderText(TagLikeParser.Format format, ParserContext.Key<Function<String, @Nullable Component>> key) {
      return new SingleTagLikeParser(format, TagLikeParser.Provider.placeholder(key));
   }

   public static TagLikeParser placeholderText(TagLikeParser.Format format, Set<String> validIds, ParserContext.Key<Function<String, @Nullable Component>> key) {
      return new SingleTagLikeParser(format, TagLikeParser.Provider.placeholder(validIds, key));
   }

   public static TagLikeParser of(TagLikeParser.Format format, TagLikeParser.Provider provider) {
      return new SingleTagLikeParser(format, provider);
   }

   public static TagLikeParser of(Pair<TagLikeParser.Format, TagLikeParser.Provider>... formatsAndProviders) {
      return new MultiTagLikeParser(formatsAndProviders);
   }

   public static TagLikeParser of(Map<TagLikeParser.Format, TagLikeParser.Provider> formatsAndProviders) {
      ArrayList<Object> list = new ArrayList<>(formatsAndProviders.size());

      for (Entry<TagLikeParser.Format, TagLikeParser.Provider> entry : formatsAndProviders.entrySet()) {
         list.add(Pair.of(entry));
      }

      return new MultiTagLikeParser(list.toArray(Pair[]::new));
   }

   @Override
   public TextNode[] parseNodes(TextNode input) {
      TagLikeParser.Context context = new TagLikeParser.Context(this, "");
      this.parse(input, context);
      return context.toTextNode();
   }

   private void parse(TextNode node, TagLikeParser.Context context) {
      if (node instanceof LiteralNode(String value)) {
         context.input = value;
         this.handleLiteral(value, context);
      } else if (node instanceof TranslatedNode translatedNode) {
         context.addNode(translatedNode.transform(this));
      } else if (node instanceof ParentTextNode parent) {
         int size = context.size();
         context.pushWithParser(null, parent::copyWith);

         for (TextNode x : parent.getChildren()) {
            this.parse(x, context);
         }

         context.pop(context.size() - size);
      } else {
         context.addNode(node);
      }
   }

   protected abstract void handleLiteral(String var1, TagLikeParser.Context var2);

   @Override
   public TagLikeParser asTagLikeParser() {
      return this;
   }

   protected final int handleTag(String value, int pos, TagLikeParser.Format.Tag tag, TagLikeParser.Provider provider, TagLikeParser.Context context) {
      tag = provider.modifyTag(tag, context);
      if (tag == null) {
         context.addNode(new LiteralNode(value.substring(pos)));
         return -1;
      }

      if (tag.start() != 0 && tag.start() != pos) {
         context.addNode(new LiteralNode(value.substring(pos, tag.start())));
      }

      pos = tag.end();
      context.currentPos = tag.start;
      provider.handleTag(tag.id(), tag.argument(), context);
      return pos;
   }

   public static final class Context {
      private final Stack<TagLikeParser.Scope> stack = new Stack<>();
      private final TagLikeParser parser;
      private int currentPos;
      private String input;

      Context(TagLikeParser parser, String input) {
         this.parser = parser;
         this.input = input;
         this.stack.push(TagLikeParser.Scope.parent());
      }

      public String input() {
         return this.input;
      }

      public boolean contains(String id) {
         for (int i = 0; i < this.stack.size(); i++) {
            if (id.equals(this.stack.get(this.stack.size() - i - 1).id)) {
               return true;
            }
         }

         return false;
      }

      public void pop() {
         if (this.stack.size() > 1) {
            TagLikeParser.Scope x = this.stack.pop();
            this.stack.peek().nodes.add(x.collapse(this.parser));
         }
      }

      public void pop(int count) {
         count = Math.min(count, this.stack.size() - 1);

         for (int i = 0; i < count; i++) {
            TagLikeParser.Scope x = this.stack.pop();
            this.stack.peek().nodes.add(x.collapse(this.parser));
         }
      }

      public void pop(String id) {
         if (this.contains(id)) {
            while (this.stack.size() > 1) {
               TagLikeParser.Scope x = this.stack.pop();
               this.stack.peek().nodes.add(x.collapse(this.parser));
               if (id.equals(x.id)) {
                  return;
               }
            }
         }
      }

      public void popOnly(String id) {
         if (this.contains(id)) {
            Stack<TagLikeParser.Scope> list = new Stack<>();

            while (this.stack.size() > 1) {
               TagLikeParser.Scope x = this.stack.pop();
               this.stack.peek().nodes.add(x.collapse(this.parser));
               if (id.equals(x.id)) {
                  while (!list.isEmpty()) {
                     this.stack.push(list.pop());
                  }

                  return;
               }

               list.add(new TagLikeParser.Scope(x.id, new ArrayList<>(), x.merger));
            }
         }
      }

      public void pop(Predicate<String> stopPredicate) {
         while (this.stack.size() > 1) {
            if (stopPredicate.test(this.stack.peek().id)) {
               return;
            }

            TagLikeParser.Scope x = this.stack.pop();
            this.stack.peek().nodes.add(x.collapse(this.parser));
         }
      }

      public void popInclusive(Predicate<String> stopPredicate) {
         while (this.stack.size() > 1) {
            TagLikeParser.Scope x = this.stack.pop();
            this.stack.peek().nodes.add(x.collapse(this.parser));
            if (stopPredicate.test(x.id)) {
               return;
            }
         }
      }

      public @Nullable String peekId() {
         return this.stack.peek().id;
      }

      public void pushParent() {
         this.stack.push(TagLikeParser.Scope.parent());
      }

      public void push(String id, Function<TextNode[], TextNode> merge) {
         this.stack.push(TagLikeParser.Scope.enclosing(id, merge));
      }

      public void pushWithParser(String id, BiFunction<TextNode[], NodeParser, TextNode> merge) {
         this.stack.push(TagLikeParser.Scope.enclosingParsed(id, merge));
      }

      public void addNode(TextNode node) {
         this.stack.peek().nodes.add(node);
      }

      public TextNode[] toTextNode() {
         while (!this.stack.isEmpty()) {
            TagLikeParser.Scope box = this.stack.pop();
            if (this.stack.isEmpty()) {
               return box.nodes().toArray(TagLikeParser.EMPTY);
            }

            this.stack.peek().nodes.add(box.collapse(this.parser));
         }

         return null;
      }

      public int size() {
         return this.stack.size() - 1;
      }

      public NodeParser parser() {
         return this.parser;
      }

      public int currentTagPos() {
         return this.currentPos;
      }
   }

   public interface Format {
      default TagLikeParser.Format.@Nullable Tag findFirst(String string, int start, TagLikeParser.Provider provider, TagLikeParser.Context context) {
         int maxLength = string.length();

         for (int i = start; i < maxLength; i++) {
            TagLikeParser.Format.Tag x = this.findAt(string, i, provider, context);
            if (x != null) {
               return x;
            }

            if (string.charAt(i) == '\\' && maxLength > i + 1) {
               i++;
            }
         }

         return null;
      }

      TagLikeParser.Format.@Nullable Tag findAt(String var1, int var2, TagLikeParser.Provider var3, TagLikeParser.Context var4);

      default int index() {
         return 0;
      }

      static TagLikeParser.Format of(char start, char end) {
         return new SingleCharacterFormat(start, end);
      }

      static TagLikeParser.Format of(char start, char end, char argumentSplitter) {
         return new SingleCharacterFormat(start, end, argumentSplitter);
      }

      static TagLikeParser.Format of(String start, String end, String argumentSplitter) {
         return new MultiCharacterFormat(start, end, argumentSplitter);
      }

      record Tag(int start, int end, String id, String argument, @Nullable Object extra) {
         public Tag(int start, int end, String id, String argument) {
            this(start, end, id, argument, null);
         }
      }
   }

   public interface Provider {
      static <Ctx> TagLikeParser.Provider placeholder(final ParserContext.Key<Ctx> contextKey, final Placeholders.PlaceholderGetter<Ctx> placeholders) {
         return new TagLikeParser.Provider() {
            @Override
            public boolean isValidTag(String tag, TagLikeParser.Context context) {
               return placeholders.exists(tag);
            }

            @Override
            public void handleTag(String id, String argument, TagLikeParser.Context context) {
               context.addNode(new PlaceholderNode<>(contextKey, placeholders.getPlaceholderOrThrow(id).withParsedArgument(argument)));
            }
         };
      }

      static TagLikeParser.Provider placeholderText(Function<String, @Nullable Component> function) {
         return placeholder(x -> {
            Component y = function.apply(x);
            return y != null ? new DirectComponentNode(y) : null;
         });
      }

      static TagLikeParser.Provider placeholder(final Function<String, @Nullable TextNode> function) {
         return new TagLikeParser.Provider() {
            @Override
            public boolean isValidTag(String tag, TagLikeParser.Context context) {
               return function.apply(tag) != null;
            }

            @Override
            public void handleTag(String id, String argument, TagLikeParser.Context context) {
               TextNode x = function.apply(id);
               if (x != null) {
                  context.addNode(x);
               }
            }
         };
      }

      static TagLikeParser.Provider placeholder(final Set<String> validTags, final ParserContext.Key<Function<String, Component>> key) {
         return new TagLikeParser.Provider() {
            @Override
            public boolean isValidTag(String tag, TagLikeParser.Context context) {
               return validTags.contains(tag);
            }

            @Override
            public void handleTag(String id, String argument, TagLikeParser.Context context) {
               context.addNode(new DynamicTextNode(id, key));
            }
         };
      }

      static TagLikeParser.Provider placeholder(final ParserContext.Key<Function<String, Component>> key) {
         return new TagLikeParser.Provider() {
            @Override
            public boolean isValidTag(String tag, TagLikeParser.Context context) {
               return true;
            }

            @Override
            public void handleTag(String id, String argument, TagLikeParser.Context context) {
               context.addNode(new DynamicTextNode(id, key));
            }
         };
      }

      boolean isValidTag(String var1, TagLikeParser.Context var2);

      void handleTag(String var1, String var2, TagLikeParser.Context var3);

      default TagLikeParser.Format.Tag modifyTag(TagLikeParser.Format.Tag tag, TagLikeParser.Context context) {
         return tag;
      }
   }

   private record Scope(@Nullable String id, List<TextNode> nodes, BiFunction<TextNode[], NodeParser, TextNode> merger) {
      public static TagLikeParser.Scope parent() {
         return enclosing(ParentNode::new);
      }

      public static TagLikeParser.Scope enclosing(String id, Function<TextNode[], TextNode> merge) {
         return enclosingParsed(id, (a, b) -> merge.apply(a));
      }

      public static TagLikeParser.Scope enclosing(Function<TextNode[], TextNode> merge) {
         return enclosingParsed((a, b) -> merge.apply(a));
      }

      public static TagLikeParser.Scope enclosingParsed(BiFunction<TextNode[], NodeParser, TextNode> merge) {
         return new TagLikeParser.Scope(null, new ArrayList<>(), merge);
      }

      public static TagLikeParser.Scope enclosingParsed(String id, BiFunction<TextNode[], NodeParser, TextNode> merge) {
         return new TagLikeParser.Scope(id, new ArrayList<>(), merge);
      }

      public TextNode collapse(NodeParser parser) {
         return this.merger.apply(this.nodes().toArray(TagLikeParser.EMPTY), parser);
      }
   }
}
