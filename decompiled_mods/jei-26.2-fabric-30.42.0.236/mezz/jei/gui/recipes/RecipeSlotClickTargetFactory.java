package mezz.jei.gui.recipes;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.inputs.RecipeSlotUnderMouse;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.common.input.IMouseOverable;
import mezz.jei.gui.input.ClickableIngredientInternal;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.overlay.elements.IElement;
import mezz.jei.gui.overlay.elements.IngredientElement;
import mezz.jei.gui.overlay.elements.TagIngredientElement;
import net.minecraft.tags.TagKey;

public final class RecipeSlotClickTargetFactory {
   private final IRecipeManager recipeManager;
   private final BooleanSupplier isRecipeCyclingPaused;

   public RecipeSlotClickTargetFactory(IRecipeManager recipeManager, BooleanSupplier isRecipeCyclingPaused) {
      this.recipeManager = recipeManager;
      this.isRecipeCyclingPaused = isRecipeCyclingPaused;
   }

   public Optional<IClickableIngredientInternal<?>> create(IRecipeLayoutDrawable<?> recipeLayout, double mouseX, double mouseY) {
      return recipeLayout.getSlotUnderMouse(mouseX, mouseY)
         .flatMap(slotUnderMouse -> this.create(slotUnderMouse, createMouseOverable(recipeLayout, slotUnderMouse)));
   }

   Optional<IClickableIngredientInternal<?>> create(RecipeSlotUnderMouse slotUnderMouse, IMouseOverable mouseOverable) {
      return slotUnderMouse.slot()
         .getDisplayedIngredient()
         .map(ingredient -> this.create(slotUnderMouse.slot(), (ITypedIngredient<?>)ingredient, mouseOverable));
   }

   private <T> IClickableIngredientInternal<T> create(IRecipeSlotView slot, ITypedIngredient<T> ingredient, IMouseOverable mouseOverable) {
      IElement<T> element = this.createElement(slot, ingredient);
      return new ClickableIngredientInternal<>(element, mouseOverable, false, true);
   }

   static IMouseOverable createMouseOverable(IRecipeLayoutDrawable<?> recipeLayout, RecipeSlotUnderMouse expected) {
      return (mouseX, mouseY) -> recipeLayout.getSlotUnderMouse(mouseX, mouseY)
         .map(RecipeSlotUnderMouse::slot)
         .filter(slot -> slot == expected.slot())
         .isPresent();
   }

   private <T> IElement<T> createElement(IRecipeSlotView slot, ITypedIngredient<T> ingredient) {
      return this.getNavigableTag(slot)
         .map(tagKey -> new TagIngredientElement<>(ingredient, (TagKey<?>)tagKey, this.recipeManager, this.isRecipeCyclingPaused))
         .orElseGet(() -> new IngredientElement<>(ingredient));
   }

   private Optional<TagKey<?>> getNavigableTag(IRecipeSlotView slot) {
      if (this.isRecipeCyclingPaused.getAsBoolean()) {
         return Optional.empty();
      }

      Optional<TagKey<?>> tagKey = slot.getTagKey();
      if (tagKey.isEmpty()) {
         return Optional.empty();
      }

      boolean hasMultipleIngredients = slot.getDisplayedIngredients().limit(2L).count() > 1L;
      return hasMultipleIngredients ? tagKey : Optional.empty();
   }
}
