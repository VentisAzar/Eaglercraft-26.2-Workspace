package mezz.jei.gui.recipes;

import mezz.jei.common.util.MathUtil;

public final class RecipeGuiScrollState {
   private static final int PADDING = 4;
   private int columns = 1;
   private int rowHeight = 1;
   private int recipeCount;
   private int visibleHeight;
   private int maxScroll;
   private double scrollY;

   public void update(int columns, int recipeHeight, int recipeCount, int visibleHeight) {
      double anchor = this.scrollY / this.rowHeight * this.columns;
      this.columns = columns;
      this.rowHeight = recipeHeight + 4;
      this.recipeCount = recipeCount;
      this.visibleHeight = Math.max(0, visibleHeight);
      int contentHeight = MathUtil.divideCeil(recipeCount, columns) * this.rowHeight + 4;
      this.maxScroll = Math.max(0, contentHeight - this.visibleHeight);
      this.setScrollY(anchor / columns * this.rowHeight);
   }

   public void scrollToRecipe(int recipeIndex) {
      this.setScrollY((double)(recipeIndex / this.columns) * this.rowHeight);
   }

   public boolean scroll(double pixels) {
      return this.setScrollY(this.scrollY + pixels);
   }

   public boolean setScrollOffset(float offset) {
      return this.setScrollY(offset * this.maxScroll);
   }

   private boolean setScrollY(double scrollY) {
      double previous = this.scrollY;
      this.scrollY = Math.clamp(scrollY, 0.0, this.maxScroll);
      return previous != this.scrollY;
   }

   public float getScrollOffset() {
      return this.maxScroll == 0 ? 0.0F : (float)(this.scrollY / this.maxScroll);
   }

   public int getVisibleHeight() {
      return this.visibleHeight;
   }

   public int getMaxScroll() {
      return this.maxScroll;
   }

   public int getRowHeight() {
      return this.rowHeight;
   }

   public int getFirstRecipeIndex() {
      return Math.min(this.recipeCount, (int)this.scrollY / this.rowHeight * this.columns);
   }

   public int getEndRecipeIndex() {
      int rows = MathUtil.divideCeil(Math.max(0, (int)this.scrollY + this.visibleHeight - 4), this.rowHeight);
      return Math.min(this.recipeCount, rows * this.columns);
   }

   public int getRecipeY(int visibleIndex) {
      int row = this.getFirstRecipeIndex() / this.columns + visibleIndex / this.columns;
      return 4 + row * this.rowHeight - (int)this.scrollY;
   }
}
