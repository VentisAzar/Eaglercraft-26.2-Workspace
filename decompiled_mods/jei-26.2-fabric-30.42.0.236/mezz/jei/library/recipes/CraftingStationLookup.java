package mezz.jei.library.recipes;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.ICraftingStationLookup;
import mezz.jei.api.recipe.IRecipeCatalystLookup;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.world.item.ItemStack;

public class CraftingStationLookup implements IRecipeCatalystLookup, ICraftingStationLookup {
   private final IRecipeType<?> recipeType;
   private final RecipeManagerInternal recipeManager;
   private boolean includeHidden;

   public CraftingStationLookup(IRecipeType<?> recipeType, RecipeManagerInternal recipeManager) {
      this.recipeType = recipeType;
      this.recipeManager = recipeManager;
   }

   public CraftingStationLookup includeHidden() {
      this.includeHidden = true;
      return this;
   }

   @Override
   public Stream<ITypedIngredient<?>> get() {
      return this.recipeManager
         .getCraftingStations(this.recipeType, true)
         .flatMap(craftingStation -> this.recipeManager.getCraftingStationIngredients((Consumer<IIngredientAcceptor<?>>)craftingStation, this.includeHidden));
   }

   @Override
   public Stream<Consumer<IIngredientAcceptor<?>>> getGroups() {
      return this.recipeManager.getCraftingStations(this.recipeType, this.includeHidden);
   }

   @Override
   public <V> Stream<V> get(IIngredientType<V> ingredientType) {
      return this.get().map(i -> i.getIngredient(ingredientType)).flatMap(Optional::stream);
   }

   @Override
   public Stream<ItemStack> getItemStack() {
      return this.get(VanillaTypes.ITEM_STACK);
   }
}
