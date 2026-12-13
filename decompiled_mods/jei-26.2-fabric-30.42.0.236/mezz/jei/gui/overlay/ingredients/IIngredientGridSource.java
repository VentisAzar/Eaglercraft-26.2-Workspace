package mezz.jei.gui.overlay.ingredients;

import java.util.List;
import mezz.jei.gui.overlay.elements.IElement;
import org.jetbrains.annotations.Unmodifiable;

public interface IIngredientGridSource {
   @Unmodifiable List<IElement<?>> getElements();

   default boolean containsElement(IElement<?> element) {
      return this.getElements().stream().anyMatch(candidate -> candidate == element);
   }

   void addSourceListChangedListener(IIngredientGridSource.SourceListChangedListener var1);

   interface SourceListChangedListener {
      void onSourceListChanged();
   }
}
