package mezz.jei.gui.overlay.ingredients;

import java.util.List;
import mezz.jei.common.gui.GridScrollMath;
import mezz.jei.gui.overlay.elements.IElement;
import org.jspecify.annotations.Nullable;

public final class IngredientGridScrollState {
   private float scrollOffsetY = 0.0F;
   private @Nullable IElement<?> scrollAnchorElement;
   private float scrollAnchorPositionY = 0.0F;

   public float getScrollOffsetY() {
      return this.scrollOffsetY;
   }

   public void updateForScrollOffset(float scrollOffsetY, int itemCount, int columns, int visibleRows, int visibleIngredientCount) {
      this.scrollAnchorElement = null;
      this.scrollOffsetY = GridScrollMath.getValidScrollOffsetY(scrollOffsetY, itemCount, columns, visibleRows, visibleIngredientCount);
   }

   public void updateKeepingScrollAnchorVisible(
      @Nullable IElement<?> scrollAnchorElement,
      List<IElement<?>> ingredientList,
      int columns,
      int visibleRows,
      int visibleIngredientCount,
      boolean smoothScrolling,
      int rowHeight,
      int visibleHeight
   ) {
      int anchorIndex = IngredientGridPageState.findIndexOfIngredientElement(scrollAnchorElement, ingredientList);
      if (anchorIndex < 0) {
         this.scrollOffsetY = GridScrollMath.getValidScrollOffsetY(this.scrollOffsetY, ingredientList.size(), columns, visibleRows, visibleIngredientCount);
      } else {
         float anchorPositionY = this.getStoredScrollAnchorPositionY(scrollAnchorElement);
         this.scrollOffsetY = GridScrollMath.getScrollOffsetYKeepingAnchorVisible(
            anchorIndex, ingredientList.size(), columns, visibleRows, visibleIngredientCount, anchorPositionY, smoothScrolling, rowHeight, visibleHeight
         );
      }
   }

   public @Nullable IElement<?> getScrollAnchorElement(List<IElement<?>> ingredientList) {
      if (this.scrollAnchorElement != null) {
         if (IngredientGridPageState.findIndexOfIngredientElement(this.scrollAnchorElement, ingredientList) >= 0) {
            return this.scrollAnchorElement;
         }

         this.scrollAnchorElement = null;
      }

      return null;
   }

   public void setScrollAnchorElement(IElement<?> scrollAnchorElement, float scrollAnchorPositionY) {
      this.scrollAnchorElement = scrollAnchorElement;
      this.scrollAnchorPositionY = Math.clamp(scrollAnchorPositionY, 0.0F, 1.0F);
   }

   private float getStoredScrollAnchorPositionY(@Nullable IElement<?> scrollAnchorElement) {
      return scrollAnchorElement != null
            && this.scrollAnchorElement != null
            && IngredientGridPageState.isSameIngredientElement(this.scrollAnchorElement, scrollAnchorElement)
         ? this.scrollAnchorPositionY
         : 0.0F;
   }
}
