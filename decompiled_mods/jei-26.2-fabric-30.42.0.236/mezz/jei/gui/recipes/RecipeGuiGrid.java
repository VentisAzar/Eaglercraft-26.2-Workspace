package mezz.jei.gui.recipes;

import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.ImmutableSize2i;

public record RecipeGuiGrid(int rows, int columns) {
   private static final int MIN_RECIPE_PADDING = 4;

   public static RecipeGuiGrid calculate(ImmutableSize2i availableSize, ImmutableSize2i recipeSizeWithButtons, int maxColumns) {
      int rows = Math.max(1, (availableSize.height() + 4) / (recipeSizeWithButtons.height() + 4));
      int columns = Math.clamp((availableSize.width() + 4) / (recipeSizeWithButtons.width() + 4), 1, maxColumns);
      return new RecipeGuiGrid(rows, columns);
   }

   public int recipesPerPage() {
      return this.rows * this.columns;
   }

   public ImmutableRect2i getRecipeArea(int index, ImmutableRect2i availableArea, ImmutableSize2i recipeSize, int recipeWidthWithButtons) {
      int columnWidth = (availableArea.width() - (this.columns - 1) * 4) / this.columns;
      int column = index % this.columns;
      int row = index / this.columns;
      int columnX = availableArea.x() + column * (columnWidth + 4);
      int buttonSpace = recipeWidthWithButtons - recipeSize.width();
      int recipeX;
      if (columnWidth > recipeSize.width() + 2 * buttonSpace) {
         recipeX = columnX + (columnWidth - recipeSize.width()) / 2;
      } else {
         recipeX = columnX + (columnWidth - recipeWidthWithButtons) / 2;
      }

      int availableHeight = Math.max(availableArea.height(), recipeSize.height());
      int recipeSpacing = (availableHeight - this.rows * recipeSize.height()) / (this.rows + 1);
      int recipeY = availableArea.y() + recipeSpacing + row * (recipeSize.height() + recipeSpacing);
      return new ImmutableRect2i(recipeX, recipeY, recipeWidthWithButtons, recipeSize.height());
   }
}
