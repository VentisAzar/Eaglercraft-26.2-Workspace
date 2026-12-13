package mezz.jei.gui.recipes;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.Internal;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.IClientConfigs;
import mezz.jei.common.config.RecipeGuiNavigationMode;
import mezz.jei.common.config.RecipeSorterStage;
import mezz.jei.common.recipes.IRecipeVisibility;
import mezz.jei.common.transfer.RecipeTransferService;
import mezz.jei.common.util.ImmutableSize2i;
import mezz.jei.common.util.MathUtil;
import mezz.jei.gui.bookmarks.BookmarkFactory;
import mezz.jei.gui.bookmarks.BookmarkList;
import mezz.jei.gui.bookmarks.IngredientBookmark;
import mezz.jei.gui.bookmarks.RecipeBookmark;
import mezz.jei.gui.overlay.bookmarks.history.LookupHistory;
import mezz.jei.gui.recipes.layouts.IRecipeLayoutList;
import mezz.jei.gui.recipes.lookups.IFocusedRecipes;
import mezz.jei.gui.recipes.lookups.ILookupState;
import mezz.jei.gui.recipes.lookups.IngredientLookupState;
import mezz.jei.gui.recipes.lookups.SingleCategoryLookupState;
import mezz.jei.gui.recipes.lookups.StaticFocusedRecipes;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

public class RecipeGuiLogic implements IRecipeGuiLogic {
   private final IRecipeManager recipeManager;
   private final IIngredientManager ingredientManager;
   private final RecipeTransferService recipeTransferService;
   private final IRecipeLogicStateListener stateListener;
   private boolean initialState = true;
   private ILookupState state;
   private boolean scrolling;
   private RecipeGuiGrid recipeGuiGrid = new RecipeGuiGrid(1, 1);
   private final NavigationHistory<ILookupState> stateHistory = new NavigationHistory<>();
   private final LookupHistory lookupHistory;
   private final IFocusFactory focusFactory;
   private final BookmarkFactory bookmarkFactory;
   private @Nullable IRecipeCategory<?> cachedRecipeCategory;
   private @Nullable IRecipeLayoutList cachedRecipeLayoutsWithButtons;
   private int cachedContainerId = -1;
   private Set<RecipeSorterStage> cachedSorterStages = Set.of();

   public RecipeGuiLogic(
      IRecipeManager recipeManager,
      IIngredientManager ingredientManager,
      LookupHistory lookupHistory,
      RecipeTransferService recipeTransferService,
      IRecipeLogicStateListener stateListener,
      IFocusFactory focusFactory,
      BookmarkFactory bookmarkFactory
   ) {
      this.recipeManager = recipeManager;
      this.ingredientManager = ingredientManager;
      this.lookupHistory = lookupHistory;
      this.recipeTransferService = recipeTransferService;
      this.stateListener = stateListener;
      List<IRecipeCategory<?>> recipeCategories = recipeManager.createRecipeCategoryLookup().get().toList();
      this.state = IngredientLookupState.create(recipeManager, focusFactory.getEmptyFocusGroup(), recipeCategories, recipeTransferService);
      this.focusFactory = focusFactory;
      this.bookmarkFactory = bookmarkFactory;
   }

   @Override
   public void tick() {
      if (this.cachedRecipeLayoutsWithButtons != null) {
         this.cachedRecipeLayoutsWithButtons.tick();
      }
   }

   @Override
   public boolean showFocus(IFocusGroup focuses) {
      List<IFocus<?>> allFocuses = focuses.getAllFocuses();
      List<IRecipeCategory<?>> recipeCategories = this.recipeManager.createRecipeCategoryLookup().limitFocus(allFocuses).get().toList();
      ILookupState state = IngredientLookupState.create(this.recipeManager, focuses, recipeCategories, this.recipeTransferService);

      for (IFocus<?> focus : allFocuses) {
         IngredientBookmark<?> ingredientBookmark = this.bookmarkFactory.create(focus.getTypedValue());
         this.lookupHistory.add(ingredientBookmark);
      }

      return this.setState(state, true);
   }

   @Override
   public boolean showRecipes(IFocusedRecipes<?> focusedRecipes, IFocusGroup focuses) {
      focusedRecipes = this.filterVisibleRecipes(focusedRecipes, focuses);
      if (focusedRecipes.getRecipes().isEmpty()) {
         return false;
      }

      RecipeBookmark<?, ?> recipeBookmark = createRecipeBookmark(
         this.recipeManager, this.ingredientManager, this.recipeTransferService, focusedRecipes, focuses
      );
      if (recipeBookmark != null) {
         this.lookupHistory.add(recipeBookmark);
      } else {
         for (IFocus<?> focus : focuses.getAllFocuses()) {
            IngredientBookmark<?> ingredientBookmark = this.bookmarkFactory.create(focus.getTypedValue());
            this.lookupHistory.add(ingredientBookmark);
         }
      }

      ILookupState state = new SingleCategoryLookupState(focusedRecipes, focuses);
      return this.setState(state, true);
   }

   private <T> IFocusedRecipes<T> filterVisibleRecipes(IFocusedRecipes<T> focusedRecipes, IFocusGroup focuses) {
      if (this.recipeManager instanceof IRecipeVisibility recipeVisibility) {
         IRecipeCategory var6 = focusedRecipes.getRecipeCategory();
         List visibleRecipes = focusedRecipes.getRecipes().stream().filter(recipe -> recipeVisibility.isRecipeVisible(var6, (T)recipe, focuses)).toList();
         return new StaticFocusedRecipes<>(var6, visibleRecipes);
      } else {
         return focusedRecipes;
      }
   }

   private static <T> @Nullable RecipeBookmark<T, ?> createRecipeBookmark(
      IRecipeManager recipeManager,
      IIngredientManager ingredientManager,
      RecipeTransferService recipeTransferService,
      IFocusedRecipes<T> focusedRecipes,
      IFocusGroup focusGroup
   ) {
      IRecipeCategory<T> recipeCategory = focusedRecipes.getRecipeCategory();
      List<T> recipes = focusedRecipes.getRecipes();
      if (recipes.size() != 1) {
         return null;
      }

      T recipe = recipes.getFirst();
      return recipeManager.createRecipeLayoutDrawable(recipeCategory, recipe, focusGroup)
         .map(drawable -> RecipeBookmark.create((IRecipeLayoutDrawable<T>)drawable, ingredientManager, recipeTransferService))
         .orElse(null);
   }

   @Override
   public boolean back() {
      return this.stateHistory.goBack(this.state).map(previousState -> this.setState(previousState, false)).orElse(false);
   }

   @Override
   public boolean forward() {
      return this.stateHistory.goForward(this.state).map(nextState -> this.setState(nextState, false)).orElse(false);
   }

   @Override
   public void clearHistory() {
      this.stateHistory.clear();
   }

   private boolean setState(ILookupState state, boolean saveHistory) {
      List<IRecipeCategory<?>> recipeCategories = state.getRecipeCategories();
      if (recipeCategories.isEmpty()) {
         return false;
      }

      if (saveHistory && !this.initialState) {
         this.stateHistory.record(this.state);
      }

      this.state = state;
      this.initialState = false;
      this.cachedRecipeCategory = null;
      this.cachedRecipeLayoutsWithButtons = null;
      this.cachedContainerId = -1;
      this.stateListener.onStateChange();
      return true;
   }

   @Override
   public boolean showAllRecipes() {
      IRecipeCategory<?> recipeCategory = this.getSelectedRecipeCategory();
      List<IRecipeCategory<?>> recipeCategories = this.recipeManager.createRecipeCategoryLookup().get().toList();
      ILookupState state = IngredientLookupState.create(
         this.recipeManager, this.focusFactory.getEmptyFocusGroup(), recipeCategories, this.recipeTransferService
      );
      state.moveToRecipeCategory(recipeCategory);
      this.setState(state, true);
      return true;
   }

   @Override
   public boolean showCategories(List<IRecipeType<?>> recipeTypes) {
      List<IRecipeCategory<?>> recipeCategories = this.recipeManager.createRecipeCategoryLookup().limitTypes(recipeTypes).get().toList();
      ILookupState state = IngredientLookupState.create(
         this.recipeManager, this.focusFactory.getEmptyFocusGroup(), recipeCategories, this.recipeTransferService
      );
      if (state.getRecipeCategories().isEmpty()) {
         return false;
      }

      this.setState(state, true);
      return true;
   }

   @Override
   public Stream<Consumer<IIngredientAcceptor<?>>> getCraftingStations() {
      IRecipeCategory<?> category = this.getSelectedRecipeCategory();
      IRecipeType<?> recipeType = category.getRecipeType();
      return this.recipeManager.createCraftingStationLookup(recipeType).getGroups();
   }

   @Override
   public IRecipeCategory<?> getSelectedRecipeCategory() {
      return this.state.getFocusedRecipes().getRecipeCategory();
   }

   @Override
   public @Unmodifiable List<IRecipeCategory<?>> getRecipeCategories() {
      return this.state.getRecipeCategories();
   }

   @Override
   public List<IRecipeLayoutWithButtons<?>> getVisibleRecipeLayoutsWithButtons(
      ImmutableSize2i availableSize, @Nullable AbstractContainerMenu container, BookmarkList bookmarkList, RecipesGui recipesGui
   ) {
      IRecipeCategory<?> recipeCategory = this.getSelectedRecipeCategory();
      IClientConfigs jeiClientConfigs = Internal.getClientConfigs();
      IClientConfig clientConfig = jeiClientConfigs.getClientConfig();
      Set<RecipeSorterStage> recipeSorterStages = RecipeSorterStage.getEnabled(clientConfig);
      int containerId = -1;
      if (container != null) {
         containerId = container.containerId;
      }

      if (!recipeSorterStages.equals(this.cachedSorterStages)
         || this.cachedRecipeLayoutsWithButtons == null
         || this.cachedRecipeCategory != recipeCategory
         || this.cachedContainerId != containerId) {
         IFocusedRecipes<?> focusedRecipes = this.state.getFocusedRecipes();
         this.cachedRecipeLayoutsWithButtons = IRecipeLayoutList.create(
            recipeSorterStages, container, focusedRecipes, this.state.getFocuses(), bookmarkList, this.recipeManager, this.recipeTransferService, recipesGui
         );
         this.cachedRecipeCategory = recipeCategory;
         this.cachedSorterStages = Set.copyOf(recipeSorterStages);
         this.cachedContainerId = containerId;
      }

      ImmutableSize2i recipeSizeWithButtons = this.cachedRecipeLayoutsWithButtons
         .findFirst()
         .map(layout -> new ImmutableSize2i(layout.totalWidth(), layout.getRecipeLayout().getRectWithBorder().getHeight()))
         .orElseGet(() -> new ImmutableSize2i(recipeCategory.getWidth(), recipeCategory.getHeight()));
      this.recipeGuiGrid = RecipeGuiGrid.calculate(availableSize, recipeSizeWithButtons, (Integer)clientConfig.maxRecipeGuiColumns().get());
      this.state.setRecipesPerPage(this.recipeGuiGrid.recipesPerPage());
      boolean scrolling = this.isScrolling();
      RecipeGuiScrollState scrollState = this.getScrollState();
      scrollState.update(this.recipeGuiGrid.columns(), recipeSizeWithButtons.height(), this.cachedRecipeLayoutsWithButtons.size(), availableSize.height());
      if (this.scrolling != scrolling) {
         if (scrolling) {
            int pageStart = this.state.getRecipeIndex() - this.state.getRecipeIndex() % this.state.getRecipesPerPage();
            scrollState.scrollToRecipe(pageStart);
         } else {
            this.state.setRecipeIndex(scrollState.getFirstRecipeIndex());
         }

         this.scrolling = scrolling;
      }

      return scrolling
         ? this.cachedRecipeLayoutsWithButtons.subList(scrollState.getFirstRecipeIndex(), scrollState.getEndRecipeIndex())
         : this.state.getVisible(this.cachedRecipeLayoutsWithButtons);
   }

   @Override
   public boolean isScrolling() {
      return Internal.getClientConfigs().getClientConfig().recipeGuiNavigationMode().get() == RecipeGuiNavigationMode.SCROLLING;
   }

   @Override
   public RecipeGuiScrollState getScrollState() {
      return this.state.getScrollState();
   }

   @Override
   public boolean scrollRecipes(double pixels) {
      if (this.getScrollState().scroll(pixels)) {
         this.stateListener.onStateChange();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public int getVisibleScrollAmount() {
      return this.getScrollState().getVisibleHeight();
   }

   @Override
   public int getHiddenScrollAmount() {
      return this.getScrollState().getMaxScroll();
   }

   @Override
   public float getScrollOffsetY() {
      return this.getScrollState().getScrollOffset();
   }

   @Override
   public void setScrollOffsetY(float scrollOffsetY) {
      if (this.getScrollState().setScrollOffset(scrollOffsetY)) {
         this.stateListener.onStateChange();
      }
   }

   @Override
   public RecipeGuiGrid getRecipeGuiGrid() {
      return this.recipeGuiGrid;
   }

   @Override
   public boolean nextRecipeCategory() {
      if (this.state.nextRecipeCategory()) {
         this.stateListener.onStateChange();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void setRecipeCategory(IRecipeCategory<?> category) {
      if (this.state.moveToRecipeCategory(category)) {
         this.stateListener.onStateChange();
      }
   }

   @Override
   public boolean hasMultiplePages() {
      List<?> recipes = this.state.getFocusedRecipes().getRecipes();
      return recipes.size() > this.state.getRecipesPerPage();
   }

   @Override
   public boolean previousRecipeCategory() {
      if (this.state.previousRecipeCategory()) {
         this.stateListener.onStateChange();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void goToFirstPage() {
      this.state.goToFirstPage();
      this.stateListener.onStateChange();
   }

   @Override
   public boolean nextPage() {
      if (this.isScrolling()) {
         return this.scrollRecipes(this.getScrollState().getVisibleHeight());
      } else if (this.state.nextPage()) {
         this.stateListener.onStateChange();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean previousPage() {
      if (this.isScrolling()) {
         return this.scrollRecipes(-this.getScrollState().getVisibleHeight());
      } else if (this.state.previousPage()) {
         this.stateListener.onStateChange();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public String getPageString() {
      int pageIndex = MathUtil.divideCeil(this.state.getRecipeIndex() + 1, this.state.getRecipesPerPage());
      return pageIndex + "/" + this.state.pageCount();
   }

   @Override
   public boolean hasMultipleCategories() {
      return this.state.getRecipeCategories().size() > 1;
   }

   @Override
   public boolean hasAllCategories() {
      long categoryCount = this.recipeManager.createRecipeCategoryLookup().get().count();
      return this.state.getRecipeCategories().size() == categoryCount;
   }
}
