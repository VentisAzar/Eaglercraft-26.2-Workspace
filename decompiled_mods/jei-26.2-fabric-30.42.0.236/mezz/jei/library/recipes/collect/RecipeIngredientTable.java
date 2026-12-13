package mezz.jei.library.recipes.collect;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.types.IRecipeType;
import org.jetbrains.annotations.UnmodifiableView;

public class RecipeIngredientTable {
   private final Map<IRecipeType<?>, IngredientToRecipesMap<?>> map = new HashMap<>();

   public <V> void addExact(V recipe, IRecipeType<V> recipeType, IIngredientType<?> ingredientType, Object uid) {
      IngredientToRecipesMap<V> ingredientToRecipesMap = (IngredientToRecipesMap<V>)this.map.computeIfAbsent(recipeType, k -> new IngredientToRecipesMap());
      ingredientToRecipesMap.addExact(recipe, ingredientType, uid);
   }

   public <V> void addGrouping(V recipe, IRecipeType<V> recipeType, IIngredientType<?> ingredientType, Object uid) {
      IngredientToRecipesMap<V> ingredientToRecipesMap = (IngredientToRecipesMap<V>)this.map.computeIfAbsent(recipeType, k -> new IngredientToRecipesMap());
      ingredientToRecipesMap.addGrouping(recipe, ingredientType, uid);
   }

   public <V> @UnmodifiableView List<V> get(IRecipeType<V> recipeType, IIngredientType<?> ingredientType, Object exactUid, Object groupingUid) {
      IngredientToRecipesMap<V> ingredientToRecipesMap = (IngredientToRecipesMap<V>)this.map.get(recipeType);
      return ingredientToRecipesMap == null ? List.of() : ingredientToRecipesMap.get(ingredientType, exactUid, groupingUid);
   }

   public void compact() {
      this.map.values().forEach(IngredientToRecipesMap::compact);
   }
}
