package mezz.jei.gui.search;

import it.unimi.dsi.fastutil.chars.Char2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import mezz.jei.api.helpers.IColorHelper;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.search.ISearchStorageBuilderFactory;
import mezz.jei.common.config.IIngredientFilterConfig;
import mezz.jei.common.config.SearchMode;
import mezz.jei.common.search.LimitedStringStorageBuilder;
import mezz.jei.common.search.PrefixInfo;
import mezz.jei.gui.ingredients.IListElement;
import mezz.jei.gui.ingredients.IListElementInfo;
import net.minecraft.network.chat.Component;

public class ElementPrefixParser {
   private final Char2ObjectMap<PrefixInfo<IListElementInfo<?>, IListElement<?>>> map = new Char2ObjectLinkedOpenHashMap();
   private final Map<ElementSearchIndex, PrefixInfo<IListElementInfo<?>, IListElement<?>>> prefixInfoBySearchIndex = new EnumMap<>(ElementSearchIndex.class);
   private final PrefixInfo<IListElementInfo<?>, IListElement<?>> noPrefix;

   public ElementPrefixParser(
      IIngredientManager ingredientManager, IIngredientFilterConfig config, IColorHelper colorHelper, ISearchStorageBuilderFactory searchStorageBuilderFactory
   ) {
      ISearchStorageBuilderFactory limitedStringStorageBuilderFactory = createLimitedStringStorageBuilderFactory(searchStorageBuilderFactory);
      this.noPrefix = new PrefixInfo<>(
         "unprefixed", '\u0000', Component.empty(), true, () -> SearchMode.ENABLED, IListElementInfo::getNames, searchStorageBuilderFactory
      );
      this.prefixInfoBySearchIndex.put(ElementSearchIndex.UNPREFIXED, this.noPrefix);
      this.addPrefix(
         ElementSearchIndex.MOD_NAMES,
         new PrefixInfo<>(
            "mod_names",
            '@',
            Component.translatable("jei.search.completion.prefix.modName"),
            true,
            config.modNameSearchMode()::get,
            info -> info.getModNames(config),
            limitedStringStorageBuilderFactory
         )
      );
      this.addPrefix(
         ElementSearchIndex.TAGS,
         new PrefixInfo<>(
            "tags",
            '#',
            Component.translatable("jei.search.completion.prefix.tag"),
            true,
            config.tagSearchMode()::get,
            e -> e.getTagStrings(ingredientManager),
            limitedStringStorageBuilderFactory
         )
      );
      this.addPrefix(
         ElementSearchIndex.TOOLTIPS,
         new PrefixInfo<>(
            "tooltips",
            '$',
            Component.translatable("jei.search.completion.prefix.tooltip"),
            false,
            config.tooltipSearchMode()::get,
            e -> e.getTooltipStrings(config, ingredientManager),
            searchStorageBuilderFactory
         )
      );
      this.addPrefix(
         ElementSearchIndex.CREATIVE_TABS,
         new PrefixInfo<>(
            "creative_tabs",
            '%',
            Component.translatable("jei.search.completion.prefix.creativeTab"),
            true,
            config.creativeTabSearchMode()::get,
            e -> e.getCreativeTabsStrings(ingredientManager),
            limitedStringStorageBuilderFactory
         )
      );
      this.addPrefix(
         ElementSearchIndex.COLORS,
         new PrefixInfo<>(
            "colors",
            '^',
            Component.translatable("jei.search.completion.prefix.color"),
            true,
            config.colorSearchMode()::get,
            e -> e.getColorNames(ingredientManager, colorHelper),
            limitedStringStorageBuilderFactory
         )
      );
      this.addPrefix(
         ElementSearchIndex.IDENTIFIERS,
         new PrefixInfo<>(
            "identifiers",
            '&',
            Component.translatable("jei.search.completion.prefix.identifier"),
            true,
            config.identifierSearchMode()::get,
            element -> List.of(element.getIdentifier().toString()),
            searchStorageBuilderFactory
         )
      );
   }

   private static ISearchStorageBuilderFactory createLimitedStringStorageBuilderFactory(final ISearchStorageBuilderFactory searchStorageBuilderFactory) {
      return new ISearchStorageBuilderFactory() {
         public <T> LimitedStringStorageBuilder<T> create() {
            return new LimitedStringStorageBuilder<>(searchStorageBuilderFactory);
         }

         public <T> LimitedStringStorageBuilder<T> create(String id) {
            return new LimitedStringStorageBuilder<>(searchStorageBuilderFactory, id);
         }
      };
   }

   private void addPrefix(ElementSearchIndex searchIndex, PrefixInfo<IListElementInfo<?>, IListElement<?>> info) {
      this.map.put(info.getPrefix(), info);
      this.prefixInfoBySearchIndex.put(searchIndex, info);
   }

   PrefixInfo<IListElementInfo<?>, IListElement<?>> getPrefixInfo(ElementSearchIndex searchIndex) {
      return this.prefixInfoBySearchIndex.get(searchIndex);
   }

   public Collection<PrefixInfo<IListElementInfo<?>, IListElement<?>>> allPrefixInfos() {
      Collection<PrefixInfo<IListElementInfo<?>, IListElement<?>>> values = new ArrayList<>();
      values.add(this.noPrefix);
      values.addAll(this.map.values());
      return values;
   }

   public PrefixInfo<IListElementInfo<?>, IListElement<?>> getNoPrefix() {
      return this.noPrefix;
   }

   public Optional<ElementPrefixParser.TokenInfo> parseToken(String token) {
      if (token.isEmpty()) {
         return Optional.empty();
      } else {
         char firstChar = token.charAt(0);
         PrefixInfo<IListElementInfo<?>, IListElement<?>> prefixInfo = (PrefixInfo<IListElementInfo<?>, IListElement<?>>)this.map.get(firstChar);
         if (prefixInfo == null || prefixInfo.getMode() == SearchMode.DISABLED) {
            return Optional.of(new ElementPrefixParser.TokenInfo(token, this.noPrefix));
         } else {
            return token.length() == 1 ? Optional.empty() : Optional.of(new ElementPrefixParser.TokenInfo(token.substring(1), prefixInfo));
         }
      }
   }

   public record TokenInfo(String token, PrefixInfo<IListElementInfo<?>, IListElement<?>> prefixInfo) {
   }
}
