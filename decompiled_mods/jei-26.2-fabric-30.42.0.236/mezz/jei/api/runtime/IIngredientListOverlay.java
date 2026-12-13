package mezz.jei.api.runtime;

import java.util.List;
import java.util.Optional;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface IIngredientListOverlay {
   Optional<ITypedIngredient<?>> getIngredientUnderMouse();

   <T> @Nullable T getIngredientUnderMouse(IIngredientType<T> var1);

   boolean isListDisplayed();

   boolean hasKeyboardFocus();

   <T> List<T> getVisibleIngredients(IIngredientType<T> var1);
}
