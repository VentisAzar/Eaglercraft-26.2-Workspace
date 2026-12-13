package mezz.jei.library.ingredients;

import java.util.Objects;
import mezz.jei.api.ingredients.ITypedIngredient;
import org.jspecify.annotations.Nullable;

public record SlotIngredient<T>(ITypedIngredient<T> typedIngredient, @Nullable SlotDisplayData<T> slotDisplayData) {
   public SlotIngredient {
      Objects.requireNonNull(typedIngredient);
   }

   public SlotIngredient(ITypedIngredient<T> typedIngredient) {
      this(typedIngredient, null);
   }
}
