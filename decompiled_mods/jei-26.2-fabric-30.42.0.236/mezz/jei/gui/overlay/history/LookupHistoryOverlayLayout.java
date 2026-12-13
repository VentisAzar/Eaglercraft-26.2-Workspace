package mezz.jei.gui.overlay.history;

import mezz.jei.gui.overlay.ingredients.IngredientGridLayout;

public final class LookupHistoryOverlayLayout {
   private LookupHistoryOverlayLayout() {
   }

   public static int getDisplayHeight(int maxRows, boolean drawBackground, boolean usesScrollbar) {
      int height = Math.max(0, maxRows) * IngredientGridLayout.INGREDIENT_HEIGHT;
      height += 12;
      if (drawBackground) {
         height += 14;
      }

      if (!usesScrollbar) {
         height += 22;
      }

      return height;
   }
}
