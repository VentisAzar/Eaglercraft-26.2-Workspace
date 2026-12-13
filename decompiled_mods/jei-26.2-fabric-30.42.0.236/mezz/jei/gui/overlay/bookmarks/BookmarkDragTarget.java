package mezz.jei.gui.overlay.bookmarks;

import java.util.ArrayList;
import java.util.List;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.bookmarks.IBookmark;
import mezz.jei.gui.overlay.elements.IElement;
import mezz.jei.gui.overlay.ingredients.IngredientListSlot;

public record BookmarkDragTarget(ImmutableRect2i area, int index) {
   static List<BookmarkDragTarget> createSlotTargets(List<IngredientListSlot> slots, List<IElement<?>> elements, IBookmark draggedBookmark) {
      List<BookmarkDragTarget> targets = new ArrayList<>();
      int draggedIndex = elements.indexOf(draggedBookmark.getElement());
      int nextIndex = -1;

      for (IngredientListSlot slot : slots.reversed()) {
         IElement<?> element = slot.getOptionalElement().orElse(null);
         if (element != null) {
            int index = elements.indexOf(element);
            targets.add(new BookmarkDragTarget(slot.getArea(), index));
            nextIndex = index;
            if (draggedIndex < index) {
               nextIndex--;
            }
         } else if (nextIndex >= 0) {
            targets.add(new BookmarkDragTarget(slot.getArea(), nextIndex));
         }
      }

      return targets.reversed();
   }
}
