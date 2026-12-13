package mezz.jei.common.gui;

import java.util.List;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.drawable.IScalableDrawable;
import mezz.jei.common.Internal;
import mezz.jei.common.gui.elements.Scrollbar;
import mezz.jei.common.util.ImmutableRect2i;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public abstract class IngredientGridTooltipComponent<T> implements ClientTooltipComponent, TooltipComponent {
   private static final int CELL_SIZE = 18;
   private static final int BACKGROUND_PADDING = 3;
   private static final int GRID_PADDING = 1;
   private static final int BOTTOM_PADDING = 2;
   private static final int SCROLLBAR_GAP = 2;
   private static final int MAX_COLUMNS = 10;
   private static final int MAX_ROWS = 4;
   protected static final int MAX_VISIBLE_INGREDIENTS = 40;
   private static final int MAX_WIDTH = 204;
   private final Scrollbar scrollbar;
   private final IDrawableStatic slotBackground;
   private final IScalableDrawable background;
   private final List<T> ingredients;
   private final int columns;
   private final int visibleRows;
   private final int maxRowOffset;
   private final int width;
   private final int height;
   private ImmutableRect2i area = ImmutableRect2i.EMPTY;
   private float scrollOffsetY;
   private double mouseX;
   private double mouseY;
   private boolean mousePositionSet;

   protected IngredientGridTooltipComponent(List<T> ingredients) {
      this.ingredients = ingredients;
      int count = ingredients.size();
      this.columns = Math.min(count, 10);
      int totalRows = GridScrollMath.getTotalRows(count, this.columns);
      this.visibleRows = Math.min(totalRows, 4);
      this.maxRowOffset = GridScrollMath.getHiddenRows(count, this.columns, this.visibleRows);
      int scrollbarSpace = 0;
      if (this.maxRowOffset > 0) {
         scrollbarSpace = 16;
      }

      this.width = 8 + this.columns * 18 + scrollbarSpace;
      this.height = 8 + this.visibleRows * 18 + 2;
      this.scrollbar = new Scrollbar(ImmutableRect2i.EMPTY);
      this.slotBackground = Internal.getTextures().getSlot();
      this.background = Internal.getTextures().getRecipePreviewBackground();
   }

   static int getMaximumWidth() {
      return 204;
   }

   public int getHeight(Font font) {
      return this.height;
   }

   public int getWidth(Font font) {
      return this.width;
   }

   public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor guiGraphics) {
      this.background.draw(guiGraphics, x, y, this.width, this.height);
      int contentX = x + 3;
      int contentY = y + 3;
      this.area = new ImmutableRect2i(contentX, contentY, this.width - 6, this.height - 6 - 2);
      int gridX = contentX + 1;
      int gridY = contentY + 1;
      int scrollPixelOffset = this.getScrollPixelOffset();
      int firstRow = scrollPixelOffset / 18;
      int rowPixelOffset = scrollPixelOffset % 18;
      int firstIndex = firstRow * this.columns;
      int renderedRows = this.visibleRows;
      if (rowPixelOffset > 0) {
         renderedRows++;
      }

      int lastIndex = Math.min(firstIndex + renderedRows * this.columns, this.ingredients.size());
      int hoveredIndex = -1;
      if (this.mousePositionSet) {
         hoveredIndex = this.getIngredientIndexUnderMouse(this.mouseX, this.mouseY);
      }

      if (rowPixelOffset > 0) {
         guiGraphics.enableScissor(gridX, gridY, gridX + this.columns * 18, gridY + this.visibleRows * 18);
      }

      try {
         for (int i = firstIndex; i < lastIndex; i++) {
            int column = i % this.columns;
            int displayRow = i / this.columns - firstRow;
            int cellX = gridX + column * 18;
            int cellY = gridY + displayRow * 18 - rowPixelOffset;
            this.slotBackground.draw(guiGraphics, cellX, cellY);
            this.drawIngredient(guiGraphics, this.ingredients.get(i), i, cellX + 1, cellY + 1, i == hoveredIndex);
         }
      } finally {
         if (rowPixelOffset > 0) {
            guiGraphics.disableScissor();
         }
      }

      if (this.maxRowOffset > 0) {
         this.drawScrollbar(guiGraphics, gridX, gridY);
      }
   }

   protected abstract void drawIngredient(GuiGraphicsExtractor var1, T var2, int var3, int var4, int var5, boolean var6);

   public void setMousePosition(double mouseX, double mouseY) {
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      this.mousePositionSet = true;
   }

   public boolean mouseScrolled(double scrollDeltaY) {
      if (scrollDeltaY != 0.0 && this.maxRowOffset != 0) {
         float scrollAmount;
         if (this.isSmoothScrolling()) {
            int hiddenPixels = this.maxRowOffset * 18;
            int smoothScrollRate = (Integer)Internal.getClientConfigs().getClientConfig().smoothScrollRate().get();
            scrollAmount = (float)(scrollDeltaY * smoothScrollRate / hiddenPixels);
         } else {
            scrollAmount = (float)(scrollDeltaY / this.maxRowOffset);
         }

         float newScrollOffsetY = Math.clamp(this.scrollOffsetY - scrollAmount, 0.0F, 1.0F);
         if (Float.compare(newScrollOffsetY, this.scrollOffsetY) == 0) {
            return false;
         }

         this.scrollOffsetY = newScrollOffsetY;
         return true;
      } else {
         return false;
      }
   }

   public boolean isMouseOver(double mouseX, double mouseY) {
      return this.area.contains(mouseX, mouseY);
   }

   public boolean isMouseOverScrollbar(double mouseX, double mouseY) {
      return this.scrollbar.isMouseOver(mouseX, mouseY);
   }

   public boolean isDraggingScrollbar() {
      return this.scrollbar.isDragging();
   }

   public boolean startScrollbarDrag(double mouseX, double mouseY) {
      Scrollbar.ScrollResult result = this.scrollbar.startDrag(mouseX, mouseY, this.visibleRows, this.maxRowOffset, this.getScrollOffsetY());
      if (result.handled()) {
         this.setScrollOffsetY(result.scrollOffsetY());
      }

      return result.handled();
   }

   public boolean mouseDragged(double mouseY) {
      Scrollbar.ScrollResult result = this.scrollbar.dragTo(mouseY, this.visibleRows, this.maxRowOffset, this.getScrollOffsetY());
      if (result.handled()) {
         this.setScrollOffsetY(result.scrollOffsetY());
      }

      return result.handled();
   }

   public void stopScrollbarDrag() {
      this.scrollbar.stopDrag();
   }

   protected int getIngredientIndexUnderMouse(double mouseX, double mouseY) {
      if (this.area.getWidth() != 0 && this.area.getHeight() != 0) {
         int localX = (int)mouseX - (this.area.getX() + 1);
         int localY = (int)mouseY - (this.area.getY() + 1);
         if (localX >= 0 && localY >= 0) {
            int column = localX / 18;
            int row = (localY + this.getScrollPixelOffset()) / 18;
            if (column < this.columns && localY < this.visibleRows * 18) {
               int index = row * this.columns + column;
               return index >= this.ingredients.size() ? -1 : index;
            } else {
               return -1;
            }
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   protected T getIngredient(int index) {
      return this.ingredients.get(index);
   }

   private void drawScrollbar(GuiGraphicsExtractor guiGraphics, int gridX, int gridY) {
      int scrollAreaX = gridX + this.columns * 18 + 2;
      ImmutableRect2i scrollbarArea = new ImmutableRect2i(scrollAreaX, gridY, 14, this.visibleRows * 18);
      this.scrollbar.updateBounds(scrollbarArea);
      int amountMultiplier = 1;
      if (this.isSmoothScrolling()) {
         amountMultiplier = 18;
      }

      this.scrollbar.draw(guiGraphics, this.visibleRows * amountMultiplier, this.maxRowOffset * amountMultiplier, this.getScrollOffsetY());
   }

   private float getScrollOffsetY() {
      return this.maxRowOffset == 0 ? 0.0F : this.scrollOffsetY;
   }

   private void setScrollOffsetY(float scrollOffsetY) {
      this.scrollOffsetY = Math.clamp(scrollOffsetY, 0.0F, 1.0F);
   }

   private boolean isSmoothScrolling() {
      return (Boolean)Internal.getClientConfigs().getClientConfig().smoothScrollingEnabled().get();
   }

   private int getScrollPixelOffset() {
      if (this.isSmoothScrolling()) {
         return GridScrollMath.getSmoothScrollPixelOffset(this.maxRowOffset, 18, this.scrollOffsetY);
      }

      int rowOffset = GridScrollMath.getFirstRowForScrollOffset(this.maxRowOffset, this.scrollOffsetY);
      return rowOffset * 18;
   }
}
