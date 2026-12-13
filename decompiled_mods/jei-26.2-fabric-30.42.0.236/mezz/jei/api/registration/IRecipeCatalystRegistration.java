package mezz.jei.api.registration;

import java.util.List;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IRecipeCatalystRegistration {
   IIngredientManager getIngredientManager();

   IJeiHelpers getJeiHelpers();

   void addCraftingStation(IRecipeType<?> var1, ItemLike... var2);

   default void addCraftingStation(IRecipeType<?> recipeType, ItemStack... ingredients) {
      this.addCraftingStations(recipeType, VanillaTypes.ITEM_STACK, List.of(ingredients));
   }

   <T> void addCraftingStation(IRecipeType<?> var1, IIngredientType<T> var2, T var3);

   <T> void addCraftingStations(IRecipeType<?> var1, IIngredientType<T> var2, List<T> var3);

   void addCraftingStation(IRecipeType<?> var1, SlotDisplay var2);

   @Deprecated(forRemoval = true, since = "20.0.0")
   default void addRecipeCatalysts(IRecipeType<?> recipeType, ItemLike... ingredients) {
      this.addCraftingStation(recipeType, ingredients);
   }

   @Deprecated(forRemoval = true, since = "20.0.0")
   default void addRecipeCatalysts(IRecipeType<?> recipeType, ItemStack... ingredients) {
      this.addCraftingStation(recipeType, ingredients);
   }

   @Deprecated(forRemoval = true, since = "20.0.0")
   default <T> void addRecipeCatalysts(IRecipeType<?> recipeType, IIngredientType<T> ingredientType, List<T> ingredients) {
      this.addCraftingStations(recipeType, ingredientType, ingredients);
   }

   @Deprecated(forRemoval = true, since = "20.0.0")
   default void addRecipeCatalyst(ItemLike itemLike, IRecipeType<?>... recipeTypes) {
      this.addRecipeCatalyst(VanillaTypes.ITEM_STACK, itemLike.asItem().getDefaultInstance(), recipeTypes);
   }

   @Deprecated(forRemoval = true, since = "20.0.0")
   default void addRecipeCatalyst(ItemStack ingredient, IRecipeType<?>... recipeTypes) {
      this.addRecipeCatalyst(VanillaTypes.ITEM_STACK, ingredient, recipeTypes);
   }

   @Deprecated(forRemoval = true, since = "20.0.0")
   <T> void addRecipeCatalyst(IIngredientType<T> var1, T var2, IRecipeType<?>... var3);
}
