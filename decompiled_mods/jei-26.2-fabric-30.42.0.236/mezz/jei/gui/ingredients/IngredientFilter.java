package mezz.jei.gui.ingredients;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import mezz.jei.api.helpers.IColorHelper;
import mezz.jei.api.helpers.IModIdHelper;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IIngredientVisibility;
import mezz.jei.api.search.ISearchStorageBuilderFactory;
import mezz.jei.common.Internal;
import mezz.jei.common.config.DebugConfig;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.IClientToggleState;
import mezz.jei.common.config.IIngredientFilterConfig;
import mezz.jei.common.search.PrefixInfo;
import mezz.jei.common.util.Translator;
import mezz.jei.gui.config.IngredientTypeSortingConfig;
import mezz.jei.gui.filter.IFilterTextSource;
import mezz.jei.gui.overlay.elements.IElement;
import mezz.jei.gui.overlay.elements.IngredientElement;
import mezz.jei.gui.overlay.ingredients.IIngredientGridSource;
import mezz.jei.gui.search.ElementPrefixParser;
import mezz.jei.gui.search.ElementSearch;
import mezz.jei.gui.search.ElementSearchIndex;
import mezz.jei.gui.search.ElementSearchLowMem;
import mezz.jei.gui.search.IElementSearch;
import mezz.jei.gui.search.ISearchCompletionProvider;
import mezz.jei.gui.search.SearchTokenizer;
import mezz.jei.gui.search.Token;
import net.mezzdev.config.api.value.IConfigValue;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;

public class IngredientFilter
   implements IIngredientGridSource,
   IIngredientManager.IIngredientListener,
   IIngredientVisibility.IListener,
   IClientToggleState.IEditModeListener,
   ISearchCompletionProvider {
   private static final Logger LOGGER = LogManager.getLogger();
   private final IClientConfig clientConfig;
   private final IIngredientFilterConfig config;
   private final IFilterTextSource filterTextSource;
   private final IIngredientManager ingredientManager;
   private final Comparator<IListElement<?>> ingredientComparator;
   private final IModIdHelper modIdHelper;
   private final IIngredientVisibility ingredientVisibility;
   private final IngredientTypeSortingConfig ingredientTypeSortingConfig;
   private final Function<List<IListElementInfo<?>>, Comparator<IListElement<?>>> sortIndexUpdater;
   private final ElementPrefixParser elementPrefixParser;
   private IElementSearch elementSearch;
   private @Nullable List<IElement<?>> ingredientListCached;
   private final List<IIngredientGridSource.SourceListChangedListener> listeners = new ArrayList<>();
   private @Nullable List<IListElementInfo<?>> elementInfoCache;
   private long completionRevision;
   private final Set<ElementSearchIndex> dirtySearchIndexes = EnumSet.noneOf(ElementSearchIndex.class);
   private boolean searchImplementationDirty;
   private boolean sortIndexesDirty;

   public IngredientFilter(
      IFilterTextSource filterTextSource,
      IClientConfig clientConfig,
      IIngredientFilterConfig config,
      IIngredientManager ingredientManager,
      Function<List<IListElementInfo<?>>, Comparator<IListElement<?>>> sortIndexUpdater,
      List<IListElementInfo<?>> ingredients,
      IModIdHelper modIdHelper,
      IIngredientVisibility ingredientVisibility,
      IngredientTypeSortingConfig ingredientTypeSortingConfig,
      IColorHelper colorHelper,
      ISearchStorageBuilderFactory searchStorageBuilderFactory,
      IClientToggleState clientToggleState
   ) {
      this.filterTextSource = filterTextSource;
      this.clientConfig = clientConfig;
      this.config = config;
      this.ingredientManager = ingredientManager;
      this.ingredientComparator = sortIndexUpdater.apply(ingredients);
      this.modIdHelper = modIdHelper;
      this.ingredientVisibility = ingredientVisibility;
      this.ingredientTypeSortingConfig = ingredientTypeSortingConfig;
      this.sortIndexUpdater = sortIndexUpdater;
      this.elementPrefixParser = new ElementPrefixParser(ingredientManager, config, colorHelper, searchStorageBuilderFactory);
      this.addConfigListeners(clientConfig, config);
      LOGGER.info("Adding {} ingredients", ingredients.size());
      this.elementSearch = createElementSearch(clientConfig, this.elementPrefixParser, ingredients, ingredientManager);
      this.elementInfoCache = List.copyOf(ingredients);

      for (IListElementInfo<?> ingredient : ingredients) {
         this.updateHiddenState(ingredient.getElement());
      }

      this.invalidateCache();
      LOGGER.info("Added {} ingredients", ingredients.size());
      if (DebugConfig.isLogSuffixTreeStatsEnabled()) {
         this.elementSearch.logStatistics();
      }

      this.filterTextSource.addListener((oldFilterText, newFilterText) -> {
         this.invalidateCache();
         this.notifyListenersOfChange();
      });
      clientToggleState.addEditModeToggleListener(this);
   }

   private void addConfigListeners(IClientConfig clientConfig, IIngredientFilterConfig config) {
      Internal.registerRuntimeListenerRemoval(clientConfig.lowMemorySlowSearchEnabled().addListener(v -> this.markSearchImplementationDirty()));
      Internal.registerRuntimeListenerRemoval(clientConfig.ingredientSorterStages().addListener(v -> this.markSortIndexesDirty()));
      this.addSearchIndexConfigListener(config.modNameSearchMode(), ElementSearchIndex.MOD_NAMES);
      this.addSearchIndexConfigListener(config.tooltipSearchMode(), ElementSearchIndex.TOOLTIPS);
      this.addSearchIndexConfigListener(config.tagSearchMode(), ElementSearchIndex.TAGS);
      this.addSearchIndexConfigListener(config.colorSearchMode(), ElementSearchIndex.COLORS);
      this.addSearchIndexConfigListener(config.identifierSearchMode(), ElementSearchIndex.IDENTIFIERS);
      this.addSearchIndexConfigListener(config.creativeTabSearchMode(), ElementSearchIndex.CREATIVE_TABS);
      this.addSearchIndexConfigListener(config.searchAdvancedTooltips(), ElementSearchIndex.TOOLTIPS);
      this.addSearchIndexConfigListener(config.searchModIds(), ElementSearchIndex.MOD_NAMES);
      this.addSearchIndexConfigListener(config.searchModAliases(), ElementSearchIndex.MOD_NAMES);
      this.addSearchIndexConfigListener(config.searchIngredientAliases(), ElementSearchIndex.UNPREFIXED);
      this.addSearchIndexConfigListener(config.searchShortModNames(), ElementSearchIndex.MOD_NAMES);
   }

   private <T> void addSearchIndexConfigListener(IConfigValue<T> configValue, ElementSearchIndex searchIndex) {
      Internal.registerRuntimeListenerRemoval(configValue.addListener(v -> this.markSearchIndexDirty(searchIndex)));
   }

   private static IElementSearch createElementSearch(
      IClientConfig clientConfig, ElementPrefixParser elementPrefixParser, List<IListElementInfo<?>> elementInfos, IIngredientManager ingredientManager
   ) {
      return clientConfig.lowMemorySlowSearchEnabled().get()
         ? new ElementSearchLowMem(elementPrefixParser.getNoPrefix(), elementInfos)
         : new ElementSearch(elementPrefixParser, elementInfos, ingredientManager);
   }

   public <V> void addIngredient(IListElementInfo<V> info) {
      IListElement<V> element = info.getElement();
      this.updateHiddenState(element);
      this.elementSearch.add(info, this.ingredientManager);
      this.invalidateCache();
      this.invalidateCandidateCache();
   }

   public void invalidateCache() {
      this.ingredientListCached = null;
   }

   public void rebuildItemFilter() {
      this.invalidateCache();
      this.invalidateCandidateCache();
      Collection<IListElement<?>> ingredients = this.elementSearch.getAllIngredients();
      List<IListElementInfo<?>> elementInfos = IngredientListElementFactory.rebuildList(this.ingredientManager, ingredients, this.config, this.modIdHelper);
      this.elementSearch = createElementSearch(this.clientConfig, this.elementPrefixParser, elementInfos, this.ingredientManager);
      this.sortIndexUpdater.apply(elementInfos);
      this.dirtySearchIndexes.clear();
      this.searchImplementationDirty = false;
      this.sortIndexesDirty = false;
   }

   private void markSearchIndexDirty(ElementSearchIndex searchIndex) {
      this.dirtySearchIndexes.add(searchIndex);
      this.notifyListenersOfChange();
   }

   private void markSearchImplementationDirty() {
      this.searchImplementationDirty = true;
      this.notifyListenersOfChange();
   }

   private void markSortIndexesDirty() {
      this.sortIndexesDirty = true;
      this.notifyListenersOfChange();
   }

   public void onIngredientSortOrderConfigChanged() {
      this.markSortIndexesDirty();
   }

   public void onIngredientTypeSortOrderConfigChanged() {
      this.markSortIndexesDirty();
      this.updateHidden();
   }

   private void updateDirtyState() {
      if (this.searchImplementationDirty) {
         this.rebuildItemFilter();
      } else {
         List<IListElementInfo<?>> elementInfos = null;
         if (!this.dirtySearchIndexes.isEmpty()) {
            elementInfos = IngredientListElementFactory.rebuildList(
               this.ingredientManager, this.elementSearch.getAllIngredients(), this.config, this.modIdHelper
            );
            this.elementSearch.rebuildSearchIndexes(this.dirtySearchIndexes, elementInfos);
            this.dirtySearchIndexes.clear();
            this.invalidateCache();
            this.invalidateCandidateCache();
         }

         if (this.sortIndexesDirty) {
            if (elementInfos == null) {
               elementInfos = IngredientListElementFactory.rebuildList(
                  this.ingredientManager, this.elementSearch.getAllIngredients(), this.config, this.modIdHelper
               );
            }

            this.sortIndexUpdater.apply(elementInfos);
            this.sortIndexesDirty = false;
            this.invalidateCache();
         }
      }
   }

   @Override
   public void onEditModeChanged() {
      this.updateHidden();
   }

   public void updateHidden() {
      boolean changed = false;

      for (IListElement<?> element : this.elementSearch.getAllIngredients()) {
         changed |= this.updateHiddenState(element);
      }

      if (changed) {
         this.invalidateCache();
         this.notifyListenersOfChange();
      }
   }

   private <V> boolean updateHiddenState(IListElement<V> element) {
      ITypedIngredient<V> typedIngredient = element.getTypedIngredient();
      boolean visible = this.ingredientVisibility.isIngredientVisible(typedIngredient, UidContext.Ingredient)
         && this.isIngredientTypeVisible(typedIngredient.getType());
      if (element.isVisible() != visible) {
         element.setVisible(visible);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public <V> void onIngredientVisibilityChanged(ITypedIngredient<V> ingredient, boolean visible) {
      IIngredientType<V> ingredientType = ingredient.getType();
      IIngredientHelper<V> ingredientHelper = this.ingredientManager.getIngredientHelper(ingredientType);
      IListElement<V> match = this.elementSearch.findElement(ingredient, ingredientHelper);
      if (match != null && this.updateHiddenState(match)) {
         this.invalidateCache();
         this.notifyListenersOfChange();
      }
   }

   @Override
   public <V> void onIngredientsVisibilityChanged(Collection<ITypedIngredient<V>> ingredients, boolean visible) {
      boolean changed = false;

      for (ITypedIngredient<V> ingredient : ingredients) {
         IIngredientType<V> ingredientType = ingredient.getType();
         IIngredientHelper<V> ingredientHelper = this.ingredientManager.getIngredientHelper(ingredientType);
         IListElement<V> match = this.elementSearch.findElement(ingredient, ingredientHelper);
         if (match != null) {
            changed |= this.updateHiddenState(match);
         }
      }

      if (changed) {
         this.invalidateCache();
         this.notifyListenersOfChange();
      }
   }

   private boolean isIngredientTypeVisible(IIngredientType<?> ingredientType) {
      return this.ingredientTypeSortingConfig.isIngredientTypeVisible(this.ingredientManager.getRegisteredIngredientTypes(), ingredientType);
   }

   @Override
   public List<IElement<?>> getElements() {
      this.updateDirtyState();
      String filterText = this.filterTextSource.getFilterText();
      filterText = Translator.toLowercaseWithLocale(filterText);
      if (this.ingredientListCached == null) {
         this.ingredientListCached = this.getIngredientListUncached(filterText).map(IngredientElement::new).toList();
      }

      return this.ingredientListCached;
   }

   public <T> List<T> getFilteredIngredients(IIngredientType<T> ingredientType) {
      return this.getElements().stream().map(IElement::getTypedIngredient).map(i -> i.getIngredient(ingredientType)).flatMap(Optional::stream).toList();
   }

   private Stream<ITypedIngredient<?>> getIngredientListUncached(String filterText) {
      List<Token> tokens = SearchTokenizer.tokenize(filterText);
      List<IngredientFilter.SearchTokens> searchTokens = SearchTokenizer.splitByOperators(tokens)
         .stream()
         .map(this::parseSearchTokens)
         .filter(s -> !s.isEmpty())
         .toList();
      Stream<IListElement<?>> elementStream;
      if (searchTokens.isEmpty()) {
         elementStream = this.elementSearch.getAllIngredients().parallelStream();
      } else {
         elementStream = searchTokens.stream().map(this::getSearchResults).flatMap(Collection::stream).distinct();
      }

      return elementStream.filter(IListElement::isVisible).sorted(this.ingredientComparator).map(IListElement::getTypedIngredient);
   }

   @Override
   public <V> void onIngredientsAdded(IIngredientHelper<V> ingredientHelper, Collection<ITypedIngredient<V>> ingredients) {
      for (ITypedIngredient<V> value : ingredients) {
         IListElement<V> matchingElement = this.elementSearch.findElement(value, ingredientHelper);
         if (matchingElement != null) {
            this.updateHiddenState(matchingElement);
            if (DebugConfig.isDebugIngredientsEnabled()) {
               LOGGER.debug("Updated ingredient: {}", ingredientHelper.getErrorInfo(value.getIngredient()));
            }
         } else {
            IListElementInfo<V> listElementInfo = ListElementInfo.create(value, this.ingredientManager, this.config, this.modIdHelper);
            if (listElementInfo != null) {
               this.addIngredient(listElementInfo);
               if (DebugConfig.isDebugIngredientsEnabled()) {
                  LOGGER.debug("Added ingredient: {}", ingredientHelper.getErrorInfo(value.getIngredient()));
               }
            }
         }
      }

      this.invalidateCache();
      this.invalidateCandidateCache();
   }

   @Override
   public <V> void onIngredientsRemoved(IIngredientHelper<V> ingredientHelper, Collection<ITypedIngredient<V>> ingredients) {
   }

   private IngredientFilter.SearchTokens parseSearchTokens(List<Token> tokens) {
      IngredientFilter.SearchTokens searchTokens = new IngredientFilter.SearchTokens(new ArrayList<>(), new ArrayList<>());

      for (Token token : tokens) {
         if (!token.isEmpty()) {
            this.elementPrefixParser.parseToken(token.text()).ifPresent(result -> {
               if (token.exclusion()) {
                  searchTokens.toRemove.add(result);
               } else {
                  searchTokens.toSearch.add(result);
               }
            });
         }
      }

      return searchTokens;
   }

   private Set<IListElement<?>> getSearchResults(IngredientFilter.SearchTokens searchTokens) {
      List<Set<IListElement<?>>> resultsPerToken = searchTokens.toSearch.stream().map(this.elementSearch::getSearchResults).toList();
      Set<IListElement<?>> results = intersection(resultsPerToken);
      if (results.isEmpty() && !searchTokens.toRemove.isEmpty()) {
         results.addAll(this.elementSearch.getAllIngredients());
      }

      if (!results.isEmpty() && !searchTokens.toRemove.isEmpty()) {
         for (ElementPrefixParser.TokenInfo tokenInfo : searchTokens.toRemove) {
            Set<IListElement<?>> resultsToRemove = this.elementSearch.getSearchResults(tokenInfo);
            results.removeAll(resultsToRemove);
            if (results.isEmpty()) {
               break;
            }
         }
      }

      return results;
   }

   private static <T> Set<T> intersection(List<Set<T>> sets) {
      Set<T> smallestSet = sets.stream().min(Comparator.comparing(Set::size)).orElseGet(Set::of);
      Set<T> results = Collections.newSetFromMap(new IdentityHashMap<>());
      results.addAll(smallestSet);

      for (Set<T> set : sets) {
         if (set != smallestSet && results.retainAll(set) && results.isEmpty()) {
            break;
         }
      }

      return results;
   }

   @Override
   public void addSourceListChangedListener(IIngredientGridSource.SourceListChangedListener listener) {
      this.listeners.add(listener);
   }

   private void notifyListenersOfChange() {
      for (IIngredientGridSource.SourceListChangedListener listener : this.listeners) {
         listener.onSourceListChanged();
      }
   }

   @Override
   public Collection<PrefixInfo<IListElementInfo<?>, IListElement<?>>> getAllPrefixInfos() {
      return this.elementPrefixParser.allPrefixInfos();
   }

   @Override
   public Collection<IListElementInfo<?>> getAllElementInfos() {
      this.updateDirtyState();
      if (this.elementInfoCache != null) {
         return this.elementInfoCache;
      }

      Collection<IListElement<?>> elements = this.elementSearch.getAllIngredients();
      List<IListElementInfo<?>> infos = IngredientListElementFactory.rebuildList(this.ingredientManager, elements, this.config, this.modIdHelper);
      this.elementInfoCache = infos;
      return infos;
   }

   private void invalidateCandidateCache() {
      this.elementInfoCache = null;
      this.completionRevision++;
   }

   @Override
   public long getCompletionRevision() {
      return this.completionRevision;
   }

   private record SearchTokens(List<ElementPrefixParser.TokenInfo> toSearch, List<ElementPrefixParser.TokenInfo> toRemove) {
      public boolean isEmpty() {
         return this.toSearch.isEmpty() && this.toRemove.isEmpty();
      }
   }
}
