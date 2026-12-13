package mezz.jei.common.gui.elements;

import mezz.jei.api.gui.drawable.IScalableDrawable;
import mezz.jei.common.Internal;
import mezz.jei.common.gui.textures.Textures;
import mezz.jei.common.util.ImmutableRect2i;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Scrollbar {
   public static final int WIDTH = 14;
   private static final int MIN_MARKER_HEIGHT = 14;
   private static final int BORDER_SIZE = 1;
   private final IScalableDrawable background;
   private final IScalableDrawable marker;
   private ImmutableRect2i area;
   private double dragOriginY = -1.0;

   public Scrollbar(ImmutableRect2i area) {
      this(area, Internal.getTextures());
   }

   private Scrollbar(ImmutableRect2i area, Textures textures) {
      this(area, textures.getScrollbarBackground(), textures.getScrollbarMarker());
   }

   Scrollbar(ImmutableRect2i area, IScalableDrawable background, IScalableDrawable marker) {
      this.area = area;
      this.background = background;
      this.marker = marker;
   }

   public void updateBounds(ImmutableRect2i area) {
      this.area = area;
   }

   public ImmutableRect2i getArea() {
      return this.area;
   }

   public boolean isMouseOver(double mouseX, double mouseY) {
      return this.area.contains(mouseX, mouseY);
   }

   public boolean isDragging() {
      return this.dragOriginY >= 0.0;
   }

   public void stopDrag() {
      this.dragOriginY = -1.0;
   }

   public void draw(GuiGraphicsExtractor guiGraphics, int visibleAmount, int hiddenAmount, float scrollOffsetY) {
      if (!this.area.isEmpty()) {
         this.background.draw(guiGraphics, this.area.x(), this.area.y(), this.area.width(), this.area.height());
         ImmutableRect2i markerArea = calculateMarkerArea(this.area, visibleAmount, hiddenAmount, scrollOffsetY);
         this.marker.draw(guiGraphics, markerArea.x(), markerArea.y(), markerArea.width(), markerArea.height());
      }
   }

   public Scrollbar.ScrollResult startDrag(double mouseX, double mouseY, int visibleAmount, int hiddenAmount, float scrollOffsetY) {
      if (hiddenAmount > 0 && this.isMouseOver(mouseX, mouseY)) {
         float updatedScrollOffsetY = scrollOffsetY;
         ImmutableRect2i markerArea = calculateMarkerArea(this.area, visibleAmount, hiddenAmount, updatedScrollOffsetY);
         if (!markerArea.contains(mouseX, mouseY)) {
            double markerTopY = mouseY - markerArea.height() / 2.0;
            updatedScrollOffsetY = calculateScrollOffsetY(this.area, markerArea, markerTopY, updatedScrollOffsetY);
            markerArea = calculateMarkerArea(this.area, visibleAmount, hiddenAmount, updatedScrollOffsetY);
         }

         this.dragOriginY = mouseY - markerArea.y();
         return Scrollbar.ScrollResult.handled(updatedScrollOffsetY);
      } else {
         return Scrollbar.ScrollResult.notHandled(scrollOffsetY);
      }
   }

   public Scrollbar.ScrollResult dragTo(double mouseY, int visibleAmount, int hiddenAmount, float scrollOffsetY) {
      if (!this.isDragging()) {
         return Scrollbar.ScrollResult.notHandled(scrollOffsetY);
      }

      ImmutableRect2i markerArea = calculateMarkerArea(this.area, visibleAmount, hiddenAmount, scrollOffsetY);
      double markerTopY = mouseY - this.dragOriginY;
      float updatedScrollOffsetY = calculateScrollOffsetY(this.area, markerArea, markerTopY, scrollOffsetY);
      return Scrollbar.ScrollResult.handled(updatedScrollOffsetY);
   }

   static ImmutableRect2i calculateMarkerArea(ImmutableRect2i area, int visibleAmount, int hiddenAmount, float scrollOffsetY) {
      int trackWidth = Math.max(0, area.width() - 2);
      int trackHeight = Math.max(0, area.height() - 2);
      int markerHeight = trackHeight;
      int totalAmount = Math.max(0, visibleAmount) + Math.max(0, hiddenAmount);
      if (hiddenAmount > 0 && totalAmount > 0) {
         markerHeight = Math.round(trackHeight * ((float)visibleAmount / totalAmount));
         int minMarkerHeight = Math.min(14, trackHeight);
         markerHeight = Math.clamp(markerHeight, minMarkerHeight, trackHeight);
      }

      float validScrollOffsetY = Math.clamp(scrollOffsetY, 0.0F, 1.0F);
      int markerY = Math.round((trackHeight - markerHeight) * validScrollOffsetY);
      return new ImmutableRect2i(area.x() + 1, area.y() + 1 + markerY, trackWidth, markerHeight);
   }

   private static float calculateScrollOffsetY(ImmutableRect2i area, ImmutableRect2i markerArea, double markerTopY, float fallbackScrollOffsetY) {
      int minY = area.y() + 1;
      int trackHeight = Math.max(0, area.height() - 2);
      int maxY = minY + trackHeight - markerArea.height();
      int travel = maxY - minY;
      if (travel <= 0) {
         return Math.clamp(fallbackScrollOffsetY, 0.0F, 1.0F);
      }

      float scrollOffsetY = (float)((markerTopY - minY) / travel);
      return Math.clamp(scrollOffsetY, 0.0F, 1.0F);
   }

   public record ScrollResult(boolean handled, float scrollOffsetY) {
      private static Scrollbar.ScrollResult handled(float scrollOffsetY) {
         return new Scrollbar.ScrollResult(true, scrollOffsetY);
      }

      private static Scrollbar.ScrollResult notHandled(float scrollOffsetY) {
         return new Scrollbar.ScrollResult(false, scrollOffsetY);
      }
   }
}
