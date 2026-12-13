package mezz.jei.library.ingredients;

import java.util.List;
import java.util.Objects;
import mezz.jei.api.ingredients.ITypedIngredient;

public record SlotDisplayData<T>(List<ITypedIngredient<T>> ingredients, SlotDisplayInfo info) {
   public SlotDisplayData {
      ingredients = List.copyOf(ingredients);
      Objects.requireNonNull(info);
   }
}
