package mezz.jei.gui.config;

import java.util.Optional;
import net.mezzdev.config.gui.api.IConfigValuePopup;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;

final class AlignmentSelectorPopup implements IConfigValuePopup<Alignment> {
   private static final int BORDER_SIZE = 1;
   private static final int CELL_SIZE = 20;
   private static final int CELL_GAP = 1;
   private static final int GRID_SIZE = 3;
   private static final int AREA_SIZE = 64;
   private static final int BACKGROUND_COLOR = -267382248;
   private static final int CELL_BACKGROUND_COLOR = -1441129180;
   private static final int CELL_HOVER_COLOR = -13551034;
   private static final int CELL_SELECTED_COLOR = -13214846;
   private static final int CELL_SELECTED_HOVER_COLOR = -12094561;
   private static final int BORDER_DARK_COLOR = -536870912;
   private static final int BORDER_LIGHT_COLOR = 1174405119;
   private static final int DIVIDER_COLOR = 587202559;
   private final Alignment selectedAlignment;

   AlignmentSelectorPopup(Alignment selectedAlignment) {
      this.selectedAlignment = selectedAlignment;
   }

   public int getWidth() {
      return 64;
   }

   public int getHeight() {
      return 64;
   }

   public Optional<Alignment> getHoveredValue(Rect2i area, double mouseX, double mouseY) {
      if (isEmpty(area)) {
         return Optional.empty();
      }

      for (Alignment alignment : Alignment.values()) {
         if (getCellArea(area, alignment).contains((int)mouseX, (int)mouseY)) {
            return Optional.of(alignment);
         }
      }

      return Optional.empty();
   }

   public void draw(GuiGraphicsExtractor guiGraphics, Rect2i area, double mouseX, double mouseY) {
      if (!isEmpty(area)) {
         drawBackground(guiGraphics, area);

         for (Alignment alignment : Alignment.values()) {
            Rect2i cellArea = getCellArea(area, alignment);
            boolean hovered = cellArea.contains((int)mouseX, (int)mouseY);
            boolean selected = alignment == this.selectedAlignment;
            int color = getCellColor(selected, hovered);
            guiGraphics.fill(cellArea.getX(), cellArea.getY(), cellArea.getX() + cellArea.getWidth(), cellArea.getY() + cellArea.getHeight(), color);
         }
      }
   }

   private static void drawBackground(GuiGraphicsExtractor guiGraphics, Rect2i area) {
      int x = area.getX();
      int y = area.getY();
      int right = x + area.getWidth();
      int bottom = y + area.getHeight();
      guiGraphics.fill(x, y, right, bottom, -267382248);
      guiGraphics.fill(x, y, right, y + 1, -536870912);
      guiGraphics.fill(x, y, x + 1, bottom, -536870912);
      guiGraphics.fill(right - 1, y, right, bottom, 1174405119);
      guiGraphics.fill(x, bottom - 1, right, bottom, 1174405119);

      for (int i = 1; i < 3; i++) {
         int dividerX = area.getX() + 1 + i * 20 + (i - 1) * 1;
         int dividerY = area.getY() + 1 + i * 20 + (i - 1) * 1;
         guiGraphics.fill(dividerX, area.getY() + 1, dividerX + 1, bottom - 1, 587202559);
         guiGraphics.fill(area.getX() + 1, dividerY, right - 1, dividerY + 1, 587202559);
      }
   }

   private static Rect2i getCellArea(Rect2i area, Alignment alignment) {
      int x = area.getX() + 1 + AlignmentGridRenderer.getColumn(alignment) * 21;
      int y = area.getY() + 1 + AlignmentGridRenderer.getRow(alignment) * 21;
      return new Rect2i(x, y, 20, 20);
   }

   private static int getCellColor(boolean selected, boolean hovered) {
      if (selected && hovered) {
         return -12094561;
      } else if (selected) {
         return -13214846;
      } else {
         return hovered ? -13551034 : -1441129180;
      }
   }

   private static boolean isEmpty(Rect2i area) {
      return area.getWidth() <= 0 || area.getHeight() <= 0;
   }
}
