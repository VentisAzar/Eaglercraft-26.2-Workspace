package mezz.jei.library.recipes.collect;

import com.google.common.collect.ImmutableListMultimap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Unmodifiable;

public class RecipeTypeDataMap {
   private final @Unmodifiable Map<IRecipeType<?>, RecipeTypeData<?>> uidMap;

   public RecipeTypeDataMap(
      List<IRecipeCategory<?>> recipeCategories, ImmutableListMultimap<IRecipeCategory<?>, Consumer<IIngredientAcceptor<?>>> craftingStationMap
   ) {
      this.uidMap = recipeCategories.stream().collect(Collectors.toUnmodifiableMap(IRecipeCategory::getRecipeType, recipeCategory -> {
         List<Consumer<IIngredientAcceptor<?>>> craftingStations = craftingStationMap.get(recipeCategory);
         return new RecipeTypeData<>((IRecipeCategory<?>)recipeCategory, craftingStations);
      }));
   }

   public <T> RecipeTypeData<T> get(IRecipeType<T> recipeType) {
      RecipeTypeData<?> data = this.uidMap.get(recipeType);
      if (data == null) {
         throw new IllegalStateException(
            "There is no recipe category registered for: " + recipeType + "\nA recipe category must be registered in order to use this recipe type."
         );
      } else {
         return (RecipeTypeData<T>)data;
      }
   }

   public void validate(IRecipeType<?> recipeType) {
      if (!this.uidMap.containsKey(recipeType)) {
         throw new IllegalStateException("There is no recipe type registered for: " + recipeType);
      }
   }

   public Optional<IRecipeType<?>> getType(Identifier recipeTypeUid) {
      return this.uidMap.keySet().stream().filter(recipeType -> recipeType.getUid().equals(recipeTypeUid)).findFirst();
   }

   public <T> Optional<IRecipeType<T>> getType(Identifier recipeTypeUid, Class<? extends T> recipeClass) {
      return this.uidMap
         .keySet()
         .stream()
         .filter(recipeType -> recipeType.getUid().equals(recipeTypeUid) && recipeType.getRecipeClass().equals(recipeClass))
         .map(recipeType -> (IRecipeType<T>)recipeType)
         .findFirst();
   }
}
