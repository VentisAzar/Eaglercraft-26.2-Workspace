package mezz.jei.library.plugins.vanilla.crafting;

import java.util.List;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.jspecify.annotations.Nullable;

public class CraftingCategoryExtension implements ICraftingCategoryExtension<CraftingRecipe> {
   @Override
   public int getWidth(RecipeHolder<CraftingRecipe> recipeHolder) {
      return getFirstDisplay(recipeHolder) instanceof ShapedCraftingRecipeDisplay shapedCraftingRecipeDisplay ? shapedCraftingRecipeDisplay.width() : 0;
   }

   @Override
   public int getHeight(RecipeHolder<CraftingRecipe> recipeHolder) {
      return getFirstDisplay(recipeHolder) instanceof ShapedCraftingRecipeDisplay shapedCraftingRecipeDisplay ? shapedCraftingRecipeDisplay.height() : 0;
   }

   public boolean isHandled(RecipeHolder<CraftingRecipe> recipeHolder) {
      CraftingRecipe recipe = (CraftingRecipe)recipeHolder.value();
      if (recipe.isSpecial()) {
         return false;
      }

      RecipeDisplay display = getFirstDisplay(recipeHolder);
      return display instanceof ShapelessCraftingRecipeDisplay || display instanceof ShapedCraftingRecipeDisplay;
   }

   @Override
   public List<SlotDisplay> getIngredients(RecipeHolder<CraftingRecipe> recipeHolder) {
      RecipeDisplay display = getFirstDisplay(recipeHolder);
      return display == null ? List.of() : getIngredients(display);
   }

   private static @Nullable RecipeDisplay getFirstDisplay(RecipeHolder<CraftingRecipe> recipeHolder) {
      List<RecipeDisplay> displays = ((CraftingRecipe)recipeHolder.value()).display();
      return displays.isEmpty() ? null : displays.getFirst();
   }

   private static List<SlotDisplay> getIngredients(RecipeDisplay display) {
      if (display instanceof ShapedCraftingRecipeDisplay shapedCraftingRecipeDisplay) {
         return shapedCraftingRecipeDisplay.ingredients();
      } else {
         return display instanceof ShapelessCraftingRecipeDisplay shapelessCraftingRecipeDisplay ? shapelessCraftingRecipeDisplay.ingredients() : List.of();
      }
   }
}
