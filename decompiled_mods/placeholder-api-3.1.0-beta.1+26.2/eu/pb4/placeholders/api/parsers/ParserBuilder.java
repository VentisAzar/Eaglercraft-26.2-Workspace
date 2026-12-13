package eu.pb4.placeholders.api.parsers;

import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.PlaceholderContext;
import eu.pb4.placeholders.api.Placeholders;
import eu.pb4.placeholders.api.ServerPlaceholderContext;
import eu.pb4.placeholders.api.client.ClientPlaceholderContext;
import eu.pb4.placeholders.api.client.ClientPlaceholders;
import eu.pb4.placeholders.api.node.TextNode;
import eu.pb4.placeholders.api.parsers.tag.TagRegistry;
import eu.pb4.placeholders.impl.LoaderUtil;
import eu.pb4.placeholders.impl.textparser.MultiTagLikeParser;
import eu.pb4.placeholders.impl.textparser.SingleTagLikeParser;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ResolutionContext;
import org.jetbrains.annotations.ApiStatus.Experimental;

public class ParserBuilder {
   private final Map<TagLikeParser.Format, TagLikeParser.Provider> tagLike = new LinkedHashMap<>();
   private final List<NodeParser> parserList = new ArrayList<>();
   private final List<NodeParser> finalizers = new ArrayList<>();
   private final List<ChatFormatting> legacyFormatting = new ArrayList<>();
   private boolean hasLegacy = false;
   private boolean legacyRGB = false;
   private boolean simplifiedTextFormat;
   private boolean quickText;
   private boolean safeOnly;
   private TagRegistry customTagRegistry;
   private boolean staticPreParsing;

   public static ParserBuilder of() {
      return new ParserBuilder();
   }

   public ParserBuilder serverPlaceholders() {
      return this.add(Placeholders.SERVER_PLACEHOLDER_PARSER);
   }

   public ParserBuilder serverPlaceholders(TagLikeParser.Format format) {
      return this.customTags(format, TagLikeParser.Provider.placeholder(ServerPlaceholderContext.SERVER_KEY, Placeholders.SERVER_PLACEHOLDER_GETTER));
   }

   public ParserBuilder serverPlaceholders(TagLikeParser.Format format, ParserContext.Key<ServerPlaceholderContext> contextKey) {
      return this.customTags(format, TagLikeParser.Provider.placeholder(contextKey, Placeholders.SERVER_PLACEHOLDER_GETTER));
   }

   public ParserBuilder commonPlaceholders() {
      return this.add(Placeholders.COMMON_PLACEHOLDER_PARSER);
   }

   public ParserBuilder commonPlaceholders(TagLikeParser.Format format) {
      return this.customTags(format, TagLikeParser.Provider.placeholder(PlaceholderContext.COMMON_KEY, Placeholders.COMMON_PLACEHOLDER_GETTER));
   }

   public ParserBuilder commonPlaceholders(TagLikeParser.Format format, ParserContext.Key<PlaceholderContext> contextKey) {
      return this.customTags(format, TagLikeParser.Provider.placeholder(contextKey, Placeholders.COMMON_PLACEHOLDER_GETTER));
   }

   @Experimental
   public ParserBuilder clientPlaceholders() {
      if (LoaderUtil.IS_CLIENT) {
         return this.add(ClientPlaceholders.CLIENT_PLACEHOLDER_PARSER);
      } else {
         throw new RuntimeException("This method only work in client environment!");
      }
   }

   @Experimental
   public ParserBuilder clientPlaceholders(TagLikeParser.Format format) {
      if (LoaderUtil.IS_CLIENT) {
         return this.customTags(format, TagLikeParser.Provider.placeholder(ClientPlaceholderContext.CLIENT_KEY, ClientPlaceholders.CLIENT_PLACEHOLDER_GETTER));
      } else {
         throw new RuntimeException("This method only work in client environment!");
      }
   }

   public <Ctx> ParserBuilder placeholders(TagLikeParser.Format format, ParserContext.Key<Ctx> contextKey, Placeholders.PlaceholderGetter<Ctx> getter) {
      return this.customTags(format, TagLikeParser.Provider.placeholder(contextKey, getter));
   }

   public ParserBuilder placeholders(TagLikeParser.Format format, Function<String, TextNode> function) {
      return this.customTags(format, TagLikeParser.Provider.placeholder(function));
   }

   public ParserBuilder placeholders(TagLikeParser.Format format, ParserContext.Key<Function<String, Component>> key) {
      return this.customTags(format, TagLikeParser.Provider.placeholder(key));
   }

   public ParserBuilder placeholders(TagLikeParser.Format format, Set<String> tags, ParserContext.Key<Function<String, Component>> key) {
      return this.customTags(format, TagLikeParser.Provider.placeholder(tags, key));
   }

   public ParserBuilder quickText() {
      this.quickText = true;
      return this;
   }

   public ParserBuilder simplifiedTextFormat() {
      this.simplifiedTextFormat = true;
      return this;
   }

   public ParserBuilder requireSafe() {
      this.safeOnly = true;
      return this;
   }

   public ParserBuilder customTagRegistry(TagRegistry registry) {
      this.customTagRegistry = registry;
      return this;
   }

   public ParserBuilder markdown() {
      return this.add(MarkdownLiteParserV1.ALL);
   }

   public ParserBuilder markdown(MarkdownLiteParserV1.MarkdownFormat... formats) {
      return this.add(new MarkdownLiteParserV1(formats));
   }

   public ParserBuilder markdown(Collection<MarkdownLiteParserV1.MarkdownFormat> formats) {
      return this.add(new MarkdownLiteParserV1(formats.toArray(new MarkdownLiteParserV1.MarkdownFormat[0])));
   }

   public ParserBuilder markdown(
      Function<TextNode[], TextNode> spoilerFormatting,
      Function<TextNode[], TextNode> quoteFormatting,
      BiFunction<TextNode[], TextNode, TextNode> urlFormatting,
      MarkdownLiteParserV1.MarkdownFormat... formatting
   ) {
      return this.add(new MarkdownLiteParserV1(spoilerFormatting, quoteFormatting, urlFormatting, formatting));
   }

   public ParserBuilder markdown(
      Function<TextNode[], TextNode> spoilerFormatting,
      Function<TextNode[], TextNode> quoteFormatting,
      BiFunction<TextNode[], TextNode, TextNode> urlFormatting,
      Collection<MarkdownLiteParserV1.MarkdownFormat> formatting
   ) {
      return this.add(
         new MarkdownLiteParserV1(spoilerFormatting, quoteFormatting, urlFormatting, formatting.toArray(new MarkdownLiteParserV1.MarkdownFormat[0]))
      );
   }

   public ParserBuilder legacyColor() {
      return this.add(LegacyFormattingParser.COLORS);
   }

   public ParserBuilder legacyVanillaColor() {
      return this.add(LegacyFormattingParser.BASE_COLORS);
   }

   public ParserBuilder legacyAll() {
      return this.add(LegacyFormattingParser.ALL);
   }

   public ParserBuilder legacy(boolean allowRGB, ChatFormatting... formatting) {
      this.hasLegacy = true;
      this.legacyRGB = allowRGB;
      this.legacyFormatting.addAll(List.of(formatting));
      return this;
   }

   public ParserBuilder legacy(boolean allowRGB, Collection<ChatFormatting> formatting) {
      this.hasLegacy = true;
      this.legacyRGB = allowRGB;
      this.legacyFormatting.addAll(formatting);
      return this;
   }

   public ParserBuilder customTags(TagLikeParser.Format format, TagLikeParser.Provider provider) {
      this.tagLike.put(format, provider);
      return this;
   }

   public ParserBuilder staticPreParsing() {
      this.staticPreParsing = true;
      return this;
   }

   public ParserBuilder resolveComponent(ResolutionContext resolutionContext) {
      return this.add(FinalWrappingParser.resolving(resolutionContext));
   }

   public ParserBuilder resolveComponent(ParserContext.Key<ResolutionContext> resolutionContextKey) {
      return this.add(FinalWrappingParser.resolving(resolutionContextKey));
   }

   public ParserBuilder flatten() {
      return this.add(FinalWrappingParser.FLATTEN_COMPONENT);
   }

   public ParserBuilder add(NodeParser parser) {
      if (parser instanceof TagLikeWrapper wrapper) {
         TagLikeParser x = wrapper.asTagLikeParser();
         if (x instanceof SingleTagLikeParser p) {
            return this.customTags(p.format(), p.provider());
         }

         if (x instanceof MultiTagLikeParser p) {
            this.tagLike.putAll(Map.ofEntries(p.pairs()));
            return this;
         }
      } else if (parser instanceof LegacyFormattingParser legacyFormattingParser) {
         this.hasLegacy = true;
         this.legacyFormatting.addAll(legacyFormattingParser.formatting());
         this.legacyRGB = this.legacyRGB | legacyFormattingParser.allowRGB();
      } else if (parser instanceof FinalWrappingParser) {
         this.finalizers.add(parser);
      }

      return this.forceAdd(parser);
   }

   public ParserBuilder forceAdd(NodeParser parser) {
      this.parserList.add(parser);
      return this;
   }

   public NodeParser build() {
      ArrayList<NodeParser> list = new ArrayList<>(this.parserList.size() + 1);
      if (!this.tagLike.isEmpty()) {
         list.add(TagLikeParser.of(this.tagLike));
      }

      TagRegistry reg = this.customTagRegistry != null ? this.customTagRegistry : (this.safeOnly ? TagRegistry.SAFE : TagRegistry.DEFAULT);
      if (this.quickText && this.simplifiedTextFormat) {
         list.add(TagParser.createQuickTextWithSTF(reg));
      } else if (this.quickText) {
         list.add(TagParser.createQuickText(reg));
      } else if (this.simplifiedTextFormat) {
         list.add(TagParser.createSimplifiedTextFormat(reg));
      }

      list.addAll(this.parserList);
      if (this.hasLegacy) {
         list.add(new LegacyFormattingParser(this.legacyRGB, this.legacyFormatting.toArray(new ChatFormatting[0])));
      }

      if (this.staticPreParsing) {
         list.add(StaticPreParser.INSTANCE);
      }

      return NodeParser.merge(list);
   }
}
