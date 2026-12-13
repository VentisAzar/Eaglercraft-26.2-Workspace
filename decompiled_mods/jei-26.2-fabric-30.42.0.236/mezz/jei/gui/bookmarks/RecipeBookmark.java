package mezz.jei.gui.bookmarks;

import java.util.Objects;
import java.util.Optional;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.transfer.RecipeTransferService;
import mezz.jei.gui.overlay.elements.IElement;
import mezz.jei.gui.overlay.elements.RecipeBookmarkElement;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class RecipeBookmark<R, I> implements IBookmark {
   private final IElement<I> element;
   private final IRecipeCategory<R> recipeCategory;
   private final R recipe;
   private final Identifier recipeUid;
   private final ITypedIngredient<I> displayIngredient;
   private final boolean displayIsOutput;
   private boolean visible = true;

   public static <T> @Nullable RecipeBookmark<T, ?> create(
      IRecipeLayoutDrawable<T> recipeLayoutDrawable, IIngredientManager ingredientManager, RecipeTransferService recipeTransferService
   ) {
      T recipe = recipeLayoutDrawable.getRecipe();
      IRecipeCategory<T> recipeCategory = recipeLayoutDrawable.getRecipeCategory();
      Identifier recipeUid = recipeCategory.getIdentifier(recipe);
      if (recipeUid == null) {
         return null;
      } else {
         IRecipeSlotsView recipeSlotsView = recipeLayoutDrawable.getRecipeSlotsView();
         ITypedIngredient<?> output = findFirst(recipeSlotsView, RecipeIngredientRole.OUTPUT);
         if (output != null) {
            output = ingredientManager.normalizeTypedIngredient(output);
            return new RecipeBookmark<>(recipeCategory, recipe, recipeUid, output, true, recipeTransferService);
         } else {
            output = findFirst(recipeSlotsView, RecipeIngredientRole.INPUT);
            if (output != null) {
               output = ingredientManager.normalizeTypedIngredient(output);
               return new RecipeBookmark<>(recipeCategory, recipe, recipeUid, output, false, recipeTransferService);
            } else {
               return null;
            }
         }
      }
   }

   private static @Nullable ITypedIngredient<?> findFirst(IRecipeSlotsView slotsView, RecipeIngredientRole role) {
      for (IRecipeSlotView slotView : slotsView.getSlotViews()) {
         if (slotView.getRole() == role) {
            Optional<ITypedIngredient<?>> ingredient = slotView.getDisplayedIngredient().or(() -> slotView.getAllIngredients().findFirst());
            if (ingredient.isPresent()) {
               return ingredient.get();
            }
         }
      }

      return null;
   }

   public RecipeBookmark(
      IRecipeCategory<R> recipeCategory,
      R recipe,
      Identifier recipeUid,
      ITypedIngredient<I> displayIngredient,
      boolean displayIsOutput,
      RecipeTransferService recipeTransferService
   ) {
      this.recipeCategory = recipeCategory;
      this.recipe = recipe;
      this.recipeUid = recipeUid;
      this.displayIngredient = displayIngredient;
      this.element = new RecipeBookmarkElement<>(this, recipeTransferService);
      this.displayIsOutput = displayIsOutput;
   }

   @Override
   public BookmarkType getType() {
      return BookmarkType.RECIPE;
   }

   public IRecipeCategory<R> getRecipeCategory() {
      return this.recipeCategory;
   }

   public R getRecipe() {
      return this.recipe;
   }

   public ITypedIngredient<I> getDisplayIngredient() {
      return this.displayIngredient;
   }

   public boolean isDisplayIsOutput() {
      return this.displayIsOutput;
   }

   @Override
   public IElement<?> getElement() {
      return this.element;
   }

   @Override
   public boolean isVisible() {
      return this.visible;
   }

   @Override
   public void setVisible(boolean visible) {
      this.visible = visible;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.recipeUid, this.recipeCategory.getRecipeType());
   }

   @Override
   public boolean equals(Object obj) {
      return !(obj instanceof RecipeBookmark<?, ?> recipeBookmark)
         ? false
         : recipeBookmark.recipeUid.equals(this.recipeUid) && this.recipeCategory.getRecipeType().equals(recipeBookmark.recipeCategory.getRecipeType());
   }

   @Override
   public String toString() {
      return "RecipeBookmark{recipeCategory="
         + this.recipeCategory.getRecipeType()
         + ", recipe="
         + this.recipe
         + ", recipeUid="
         + this.recipeUid
         + ", displayIngredient="
         + this.displayIngredient
         + ", visible="
         + this.visible
         + "}";
   }

   public <T> boolean isRecipe(IRecipeType<T> otherType, T otherRecipe) {
      IRecipeType<R> recipeType = this.recipeCategory.getRecipeType();
      if (recipeType.equals(otherType)) {
         Class<? extends R> recipeClass = recipeType.getRecipeClass();
         if (recipeClass.isInstance(otherRecipe)) {
            R castRecipe = (R)recipeClass.cast(otherRecipe);
            Identifier otherUid = this.recipeCategory.getIdentifier(castRecipe);
            return this.recipeUid.equals(otherUid);
         }
      }

      return false;
   }
}
