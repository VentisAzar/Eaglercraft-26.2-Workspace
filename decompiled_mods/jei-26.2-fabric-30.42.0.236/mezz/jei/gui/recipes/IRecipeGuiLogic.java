package mezz.jei.gui.recipes;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.common.util.ImmutableSize2i;
import mezz.jei.gui.bookmarks.BookmarkList;
import mezz.jei.gui.elements.IScrollbarController;
import mezz.jei.gui.recipes.lookups.IFocusedRecipes;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

public interface IRecipeGuiLogic extends IScrollbarController {
   String getPageString();

   boolean isScrolling();

   RecipeGuiScrollState getScrollState();

   boolean scrollRecipes(double var1);

   boolean hasMultipleCategories();

   boolean hasAllCategories();

   boolean previousRecipeCategory();

   RecipeGuiGrid getRecipeGuiGrid();

   boolean nextRecipeCategory();

   void setRecipeCategory(IRecipeCategory<?> var1);

   boolean hasMultiplePages();

   void goToFirstPage();

   boolean previousPage();

   boolean nextPage();

   void tick();

   boolean showFocus(IFocusGroup var1);

   boolean showRecipes(IFocusedRecipes<?> var1, IFocusGroup var2);

   boolean back();

   boolean forward();

   void clearHistory();

   boolean showAllRecipes();

   boolean showCategories(List<IRecipeType<?>> var1);

   IRecipeCategory<?> getSelectedRecipeCategory();

   @Unmodifiable List<IRecipeCategory<?>> getRecipeCategories();

   Stream<Consumer<IIngredientAcceptor<?>>> getCraftingStations();

   List<IRecipeLayoutWithButtons<?>> getVisibleRecipeLayoutsWithButtons(
      ImmutableSize2i var1, @Nullable AbstractContainerMenu var2, BookmarkList var3, RecipesGui var4
   );
}
