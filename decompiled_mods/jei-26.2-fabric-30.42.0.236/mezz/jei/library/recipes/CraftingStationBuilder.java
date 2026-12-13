package mezz.jei.library.recipes;

import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.ImmutableListMultimap.Builder;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.library.recipes.collect.RecipeIngredientRoleMap;

public class CraftingStationBuilder {
   private final Builder<IRecipeCategory<?>, Consumer<IIngredientAcceptor<?>>> craftingStationsBuilder = ImmutableListMultimap.builder();
   private final RecipeIngredientRoleMap craftingStationMap;

   public CraftingStationBuilder(RecipeIngredientRoleMap craftingStationMap) {
      this.craftingStationMap = craftingStationMap;
   }

   public void addCategoryCatalysts(IRecipeCategory<?> recipeCategory, List<ITypedIngredient<?>> categoryCatalystIngredients) {
      for (ITypedIngredient<?> craftingStation : categoryCatalystIngredients) {
         this.craftingStationsBuilder.put(recipeCategory, (Consumer<IIngredientAcceptor>)acceptor -> acceptor.add(craftingStation));
         this.addCategoryCraftingStation(craftingStation, recipeCategory);
      }
   }

   public void addCategoryCraftingStations(
      IRecipeCategory<?> recipeCategory,
      List<Consumer<IIngredientAcceptor<?>>> craftingStations,
      Function<Consumer<IIngredientAcceptor<?>>, Stream<ITypedIngredient<?>>> resolver
   ) {
      this.craftingStationsBuilder.putAll(recipeCategory, craftingStations);
      craftingStations.stream()
         .flatMap(resolver)
         .forEach(craftingStation -> this.addCategoryCraftingStation((ITypedIngredient<?>)craftingStation, recipeCategory));
   }

   private <T> void addCategoryCraftingStation(ITypedIngredient<T> craftingStation, IRecipeCategory<?> recipeCategory) {
      IRecipeType<?> recipeType = recipeCategory.getRecipeType();
      this.craftingStationMap.addCraftingStationForCategory(recipeType, craftingStation);
   }

   public ImmutableListMultimap<IRecipeCategory<?>, Consumer<IIngredientAcceptor<?>>> build() {
      return this.craftingStationsBuilder.build();
   }
}
