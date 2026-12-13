package mezz.jei.gui.overlay.ingredients;

import java.util.List;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.IIngredientGridConfig;
import mezz.jei.common.gui.GridScrollMath;
import mezz.jei.gui.overlay.elements.IElement;
import org.jspecify.annotations.Nullable;

public final class IngredientGridScrollController {
   private static final IngredientGridScrollController.ScrollResult NOT_CONSUMED = new IngredientGridScrollController.ScrollResult(false, false);
   private final IngredientGridScrollState scrollState = new IngredientGridScrollState();
   private final IIngredientGridSource ingredientSource;
   private final IIngredientGrid ingredientGrid;
   private final IIngredientGridConfig gridConfig;
   private final IClientConfig clientConfig;

   public IngredientGridScrollController(
      IIngredientGridSource ingredientSource, IIngredientGrid ingredientGrid, IIngredientGridConfig gridConfig, IClientConfig clientConfig
   ) {
      this.ingredientSource = ingredientSource;
      this.ingredientGrid = ingredientGrid;
      this.gridConfig = gridConfig;
      this.clientConfig = clientConfig;
   }

   public void updateLayoutStartingAt(int firstItemIndex) {
      List<IElement<?>> ingredientList = this.ingredientSource.getElements();
      int columnCount = this.ingredientGrid.getColumnCount();
      int rowCount = this.ingredientGrid.getRowCount();
      int visibleIngredientCount = this.ingredientGrid.size();
      int firstRow = 0;
      if (columnCount > 0) {
         firstRow = firstItemIndex / columnCount;
      }

      float scrollOffsetY;
      if (this.isSmoothScrolling()) {
         scrollOffsetY = this.getScrollOffsetYForPixelOffset(firstRow * IngredientGridLayout.INGREDIENT_HEIGHT);
      } else {
         scrollOffsetY = GridScrollMath.getScrollOffsetYForFirstRow(firstRow, ingredientList.size(), columnCount, rowCount, visibleIngredientCount);
      }

      this.scrollState.updateForScrollOffset(scrollOffsetY, ingredientList.size(), columnCount, rowCount, visibleIngredientCount);
      this.updateGridFromScrollState(ingredientList);
      this.rememberFirstVisibleElementAsScrollAnchor();
   }

   public void updateLayoutKeepingScrollAnchorVisible(@Nullable IElement<?> scrollAnchorElement) {
      List<IElement<?>> ingredientList = this.ingredientSource.getElements();
      this.scrollState
         .updateKeepingScrollAnchorVisible(
            scrollAnchorElement,
            ingredientList,
            this.ingredientGrid.getColumnCount(),
            this.ingredientGrid.getRowCount(),
            this.ingredientGrid.size(),
            this.isSmoothScrolling(),
            IngredientGridLayout.INGREDIENT_HEIGHT,
            this.ingredientGrid.getVisibleHeight()
         );
      this.updateGridFromScrollState(ingredientList);
   }

   public @Nullable IElement<?> getScrollAnchorElement() {
      return this.scrollState.getScrollAnchorElement(this.ingredientSource.getElements());
   }

   public void setScrollAnchorElement(IElement<?> scrollAnchorElement) {
      this.scrollState.setScrollAnchorElement(scrollAnchorElement, this.getScrollAnchorPositionY(scrollAnchorElement));
   }

   public boolean canScroll() {
      return this.isSmoothScrolling() ? this.getHiddenScrollPixels() > 0 : this.getHiddenScrollRows() > 0;
   }

   public int getVisibleScrollRows() {
      return this.ingredientGrid.getRowCount();
   }

   public int getHiddenScrollRows() {
      return GridScrollMath.getHiddenRows(
         this.ingredientSource.getElements().size(), this.ingredientGrid.getColumnCount(), this.ingredientGrid.getRowCount(), this.ingredientGrid.size()
      );
   }

   public int getVisibleScrollAmount() {
      int visibleRows = this.getVisibleScrollRows();
      return this.isSmoothScrolling() ? this.ingredientGrid.getVisibleHeight() : visibleRows;
   }

   public int getHiddenScrollAmount() {
      return this.isSmoothScrolling() ? this.getHiddenScrollPixels() : this.getHiddenScrollRows();
   }

   public float getScrollOffsetY() {
      return !this.canScroll() ? 0.0F : this.scrollState.getScrollOffsetY();
   }

   public boolean setScrollOffsetY(float scrollOffsetY) {
      return !this.canScroll() ? false : this.updateScrollOffset(scrollOffsetY);
   }

   public IngredientGridScrollController.ScrollResult scrollByMouse(double scrollDeltaY) {
      if (!this.canScroll()) {
         return NOT_CONSUMED;
      }

      float scrollAmount = this.getMouseWheelScrollAmount(scrollDeltaY);
      if (scrollAmount == 0.0F) {
         return NOT_CONSUMED;
      }

      boolean changed = this.updateScrollOffset(this.scrollState.getScrollOffsetY() - scrollAmount);
      return new IngredientGridScrollController.ScrollResult(true, changed);
   }

   public boolean scrollByRows(int rows) {
      if (this.canScroll() && rows != 0) {
         int firstRow = this.getFirstVisibleScrollRow() + rows;
         float scrollOffsetY;
         if (this.isSmoothScrolling()) {
            scrollOffsetY = this.getScrollOffsetYForPixelOffset(firstRow * IngredientGridLayout.INGREDIENT_HEIGHT);
         } else {
            List<IElement<?>> ingredientList = this.ingredientSource.getElements();
            scrollOffsetY = GridScrollMath.getScrollOffsetYForFirstRow(
               firstRow, ingredientList.size(), this.ingredientGrid.getColumnCount(), this.ingredientGrid.getRowCount(), this.ingredientGrid.size()
            );
         }

         return this.updateScrollOffset(scrollOffsetY);
      } else {
         return false;
      }
   }

   public boolean scrollByPixels(double pixels) {
      int hiddenPixels = this.getHiddenScrollPixels();
      return hiddenPixels != 0 && pixels != 0.0 ? this.updateScrollOffset(this.scrollState.getScrollOffsetY() + (float)(pixels / hiddenPixels)) : false;
   }

   public int getFirstVisibleScrollRow() {
      if (this.isSmoothScrolling()) {
         int scrollPixelOffset = this.getSmoothScrollPixelOffset();
         return GridScrollMath.getFirstRowForSmoothScrollPixelOffset(scrollPixelOffset, IngredientGridLayout.INGREDIENT_HEIGHT);
      } else {
         return GridScrollMath.getFirstRowForScrollOffset(this.getHiddenScrollRows(), this.scrollState.getScrollOffsetY());
      }
   }

   private boolean isSmoothScrolling() {
      return (Boolean)this.clientConfig.smoothScrollingEnabled().get();
   }

   private float getMouseWheelScrollAmount(double scrollDeltaY) {
      if (this.isSmoothScrolling()) {
         int hiddenHeight = this.getHiddenScrollPixels();
         return hiddenHeight == 0 ? 0.0F : (float)(scrollDeltaY * ((Integer)this.clientConfig.smoothScrollRate().get()).intValue() / hiddenHeight);
      } else {
         int hiddenRows = this.getHiddenScrollRows();
         return hiddenRows == 0 ? 0.0F : (float)(scrollDeltaY / hiddenRows);
      }
   }

   private boolean updateScrollOffset(float scrollOffsetY) {
      float oldScrollOffsetY = this.scrollState.getScrollOffsetY();
      List<IElement<?>> ingredientList = this.ingredientSource.getElements();
      int columnCount = this.ingredientGrid.getColumnCount();
      int rowCount = this.ingredientGrid.getRowCount();
      float validScrollOffsetY = GridScrollMath.getValidScrollOffsetY(scrollOffsetY, ingredientList.size(), columnCount, rowCount, this.ingredientGrid.size());
      if (Float.compare(oldScrollOffsetY, validScrollOffsetY) == 0) {
         return false;
      }

      this.scrollState.updateForScrollOffset(validScrollOffsetY, ingredientList.size(), columnCount, rowCount, this.ingredientGrid.size());
      this.updateGridFromScrollState(ingredientList);
      this.rememberFirstVisibleElementAsScrollAnchor();
      return true;
   }

   private void rememberFirstVisibleElementAsScrollAnchor() {
      if (!this.isSmoothScrolling()) {
         this.ingredientGrid.getVisibleElements().findFirst().ifPresent(this::setScrollAnchorElement);
      }
   }

   private void updateGridFromScrollState(List<IElement<?>> ingredientList) {
      IngredientGridScrollController.ScrollRenderPosition scrollRenderPosition = this.getScrollRenderPosition(ingredientList);
      this.ingredientGrid.set(scrollRenderPosition.firstItemIndex(), scrollRenderPosition.rowPixelOffset(), ingredientList);
   }

   private IngredientGridScrollController.ScrollRenderPosition getScrollRenderPosition(List<IElement<?>> ingredientList) {
      int columnCount = this.ingredientGrid.getColumnCount();
      int rowCount = this.ingredientGrid.getRowCount();
      int visibleIngredientCount = this.ingredientGrid.size();
      float scrollOffsetY = this.scrollState.getScrollOffsetY();
      if (this.isSmoothScrolling()) {
         int scrollPixelOffset = this.getSmoothScrollPixelOffset();
         int firstRow = GridScrollMath.getFirstRowForSmoothScrollPixelOffset(scrollPixelOffset, IngredientGridLayout.INGREDIENT_HEIGHT);
         int firstItemIndex = GridScrollMath.getFirstItemIndexForRow(firstRow, ingredientList.size(), columnCount);
         int maxFirstItemIndex = GridScrollMath.getMaxFirstItemIndex(ingredientList.size(), columnCount, rowCount, visibleIngredientCount);
         firstItemIndex = Math.min(firstItemIndex, maxFirstItemIndex);
         int rowPixelOffset = GridScrollMath.getRowPixelOffset(scrollPixelOffset, IngredientGridLayout.INGREDIENT_HEIGHT);
         return new IngredientGridScrollController.ScrollRenderPosition(firstItemIndex, rowPixelOffset);
      } else {
         int firstItemIndex = GridScrollMath.getFirstItemIndexForScrollOffset(
            scrollOffsetY, ingredientList.size(), columnCount, rowCount, visibleIngredientCount
         );
         return new IngredientGridScrollController.ScrollRenderPosition(firstItemIndex, 0);
      }
   }

   private float getScrollAnchorPositionY(IElement<?> element) {
      List<IElement<?>> ingredientList = this.ingredientSource.getElements();
      int anchorIndex = IngredientGridPageState.findIndexOfIngredientElement(element, ingredientList);
      int columnCount = this.ingredientGrid.getColumnCount();
      int rowCount = this.ingredientGrid.getRowCount();
      if (anchorIndex >= 0 && columnCount != 0 && rowCount != 0) {
         int visibleHeight = this.ingredientGrid.getVisibleHeight();
         if (visibleHeight == 0) {
            return 0.0F;
         }

         int anchorRow = anchorIndex / columnCount;
         int scrollPixelOffset = this.getCurrentScrollPixelOffset(ingredientList);
         int anchorTopY = anchorRow * IngredientGridLayout.INGREDIENT_HEIGHT - scrollPixelOffset;
         return Math.clamp((float)anchorTopY / visibleHeight, 0.0F, 1.0F);
      } else {
         return 0.0F;
      }
   }

   private int getCurrentScrollPixelOffset(List<IElement<?>> ingredientList) {
      int columnCount = this.ingredientGrid.getColumnCount();
      int rowCount = this.ingredientGrid.getRowCount();
      int hiddenRows = GridScrollMath.getHiddenRows(ingredientList.size(), columnCount, rowCount, this.ingredientGrid.size());
      float scrollOffsetY = this.scrollState.getScrollOffsetY();
      if (this.isSmoothScrolling()) {
         return this.getSmoothScrollPixelOffset();
      }

      int firstRow = GridScrollMath.getFirstRowForScrollOffset(hiddenRows, scrollOffsetY);
      return firstRow * IngredientGridLayout.INGREDIENT_HEIGHT;
   }

   private int getHiddenScrollPixels() {
      return GridScrollMath.getHiddenScrollPixels(this.getHiddenScrollRows(), IngredientGridLayout.INGREDIENT_HEIGHT, this.ingredientGrid.getVisibleHeight());
   }

   private int getSmoothScrollPixelOffset() {
      int hiddenPixels = this.getHiddenScrollPixels();
      return Math.clamp(Math.round(hiddenPixels * this.scrollState.getScrollOffsetY()), 0, hiddenPixels);
   }

   private float getScrollOffsetYForPixelOffset(int scrollPixelOffset) {
      int hiddenPixels = this.getHiddenScrollPixels();
      return hiddenPixels == 0 ? 0.0F : Math.clamp((float)scrollPixelOffset / hiddenPixels, 0.0F, 1.0F);
   }

   private record ScrollRenderPosition(int firstItemIndex, int rowPixelOffset) {
   }

   public record ScrollResult(boolean consumed, boolean changed) {
   }
}
