package mezz.jei.library.gui;

import java.util.Optional;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IBookmarkOverlay;
import org.jspecify.annotations.Nullable;

public class BookmarkOverlayDummy implements IBookmarkOverlay {
   public static final IBookmarkOverlay INSTANCE = new BookmarkOverlayDummy();

   private BookmarkOverlayDummy() {
   }

   @Override
   public Optional<ITypedIngredient<?>> getIngredientUnderMouse() {
      return Optional.empty();
   }

   @Override
   public <T> @Nullable T getIngredientUnderMouse(IIngredientType<T> ingredientType) {
      return null;
   }
}
