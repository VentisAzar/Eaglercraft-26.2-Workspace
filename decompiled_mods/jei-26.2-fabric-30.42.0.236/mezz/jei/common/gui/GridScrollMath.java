package mezz.jei.common.gui;

import mezz.jei.common.util.MathUtil;

public final class GridScrollMath {
   private GridScrollMath() {
   }

   public static float getValidScrollOffsetY(float scrollOffsetY, int itemCount, int columns, int visibleRows) {
      int visibleItemCount = columns * visibleRows;
      return getValidScrollOffsetY(scrollOffsetY, itemCount, columns, visibleRows, visibleItemCount);
   }

   public static float getValidScrollOffsetY(float scrollOffsetY, int itemCount, int columns, int visibleRows, int visibleItemCount) {
      return getHiddenRows(itemCount, columns, visibleRows, visibleItemCount) == 0 ? 0.0F : Math.clamp(scrollOffsetY, 0.0F, 1.0F);
   }

   public static float getScrollOffsetYForFirstRow(int firstRow, int itemCount, int columns, int visibleRows, int visibleItemCount) {
      int hiddenRows = getHiddenRows(itemCount, columns, visibleRows, visibleItemCount);
      return hiddenRows == 0 ? 0.0F : Math.clamp((float)firstRow / hiddenRows, 0.0F, 1.0F);
   }

   public static float getScrollOffsetYKeepingAnchorVisible(
      int anchorIndex, int itemCount, int columns, int visibleRows, float anchorPositionY, boolean smoothScrolling, int rowHeight, int visibleHeight
   ) {
      int visibleItemCount = columns * visibleRows;
      return getScrollOffsetYKeepingAnchorVisible(
         anchorIndex, itemCount, columns, visibleRows, visibleItemCount, anchorPositionY, smoothScrolling, rowHeight, visibleHeight
      );
   }

   public static float getScrollOffsetYKeepingAnchorVisible(
      int anchorIndex,
      int itemCount,
      int columns,
      int visibleRows,
      int visibleItemCount,
      float anchorPositionY,
      boolean smoothScrolling,
      int rowHeight,
      int visibleHeight
   ) {
      int hiddenRows = getHiddenRows(itemCount, columns, visibleRows, visibleItemCount);
      if (anchorIndex >= 0 && hiddenRows != 0 && columns != 0 && visibleRows != 0) {
         int anchorRow = anchorIndex / columns;
         float validAnchorPositionY = Math.clamp(anchorPositionY, 0.0F, 1.0F);
         if (smoothScrolling) {
            return getSmoothScrollOffsetYKeepingAnchorVisible(anchorRow, hiddenRows, validAnchorPositionY, rowHeight, visibleHeight);
         }

         int targetVisibleRow = Math.round(validAnchorPositionY * visibleRows);
         targetVisibleRow = Math.clamp(targetVisibleRow, 0, visibleRows - 1);
         int desiredFirstRow = anchorRow - targetVisibleRow;
         int minFirstRow = Math.max(0, anchorRow - visibleRows + 1);
         int maxFirstRow = Math.min(hiddenRows, anchorRow);
         int validFirstRow = Math.clamp(desiredFirstRow, minFirstRow, maxFirstRow);
         return (float)validFirstRow / hiddenRows;
      } else {
         return 0.0F;
      }
   }

   private static float getSmoothScrollOffsetYKeepingAnchorVisible(int anchorRow, int hiddenRows, float anchorPositionY, int rowHeight, int visibleHeight) {
      if (rowHeight == 0) {
         return 0.0F;
      }

      int hiddenPixels = getHiddenScrollPixels(hiddenRows, rowHeight, visibleHeight);
      if (hiddenPixels == 0) {
         return 0.0F;
      }

      int anchorTopPixel = anchorRow * rowHeight;
      int targetAnchorTopPixel = Math.round(anchorPositionY * visibleHeight);
      int desiredScrollPixelOffset = anchorTopPixel - targetAnchorTopPixel;
      int minScrollPixelOffset = Math.max(0, anchorTopPixel - (visibleHeight - rowHeight));
      int maxScrollPixelOffset = Math.min(hiddenPixels, anchorTopPixel);
      int validScrollPixelOffset = Math.clamp(desiredScrollPixelOffset, minScrollPixelOffset, maxScrollPixelOffset);
      return (float)validScrollPixelOffset / hiddenPixels;
   }

   public static int getFirstItemIndexForScrollOffset(float scrollOffsetY, int itemCount, int columns, int visibleRows) {
      int visibleItemCount = columns * visibleRows;
      return getFirstItemIndexForScrollOffset(scrollOffsetY, itemCount, columns, visibleRows, visibleItemCount);
   }

   public static int getFirstItemIndexForScrollOffset(float scrollOffsetY, int itemCount, int columns, int visibleRows, int visibleItemCount) {
      int hiddenRows = getHiddenRows(itemCount, columns, visibleRows, visibleItemCount);
      int firstRow = getFirstRowForScrollOffset(hiddenRows, scrollOffsetY);
      int firstItemIndex = getFirstItemIndexForRow(firstRow, itemCount, columns);
      int maxFirstItemIndex = getMaxFirstItemIndex(itemCount, columns, visibleRows, visibleItemCount);
      return Float.compare(scrollOffsetY, 1.0F) >= 0 ? maxFirstItemIndex : Math.min(firstItemIndex, maxFirstItemIndex);
   }

   public static int getFirstRowForScrollOffset(int hiddenRows, float scrollOffsetY) {
      int rowIndex = (int)(scrollOffsetY * hiddenRows + 0.5);
      return Math.max(rowIndex, 0);
   }

   public static int getFirstItemIndexForRow(int firstRow, int itemCount, int columns) {
      return itemCount != 0 && columns != 0 ? Math.max(0, firstRow) * columns : 0;
   }

   public static int getSmoothScrollPixelOffset(int hiddenRows, int rowHeight, float scrollOffsetY) {
      int hiddenPixels = hiddenRows * rowHeight;
      return Math.clamp(Math.round(hiddenPixels * scrollOffsetY), 0, hiddenPixels);
   }

   public static int getHiddenScrollPixels(int hiddenRows, int rowHeight, int visibleHeight) {
      if (rowHeight <= 0) {
         return 0;
      }

      int partialVisibleRowHeight = Math.max(0, visibleHeight) % rowHeight;
      return Math.max(0, hiddenRows * rowHeight - partialVisibleRowHeight);
   }

   public static int getFirstRowForSmoothScrollPixelOffset(int scrollPixelOffset, int rowHeight) {
      return rowHeight == 0 ? 0 : scrollPixelOffset / rowHeight;
   }

   public static int getRowPixelOffset(int scrollPixelOffset, int rowHeight) {
      return rowHeight == 0 ? 0 : scrollPixelOffset % rowHeight;
   }

   public static int getHiddenRows(int itemCount, int columns, int visibleRows) {
      int visibleItemCount = columns * visibleRows;
      return getHiddenRows(itemCount, columns, visibleRows, visibleItemCount);
   }

   public static int getHiddenRows(int itemCount, int columns, int visibleRows, int visibleItemCount) {
      int maxFirstItemIndex = getMaxFirstItemIndex(itemCount, columns, visibleRows, visibleItemCount);
      return getTotalRows(maxFirstItemIndex, columns);
   }

   public static int getMaxFirstItemIndex(int itemCount, int columns, int visibleRows, int visibleItemCount) {
      if (itemCount != 0 && columns != 0 && visibleRows != 0 && visibleItemCount != 0) {
         int totalRows = getTotalRows(itemCount, columns);
         int rowBasedFirstItemIndex = Math.max(0, totalRows - visibleRows) * columns;
         int slotBasedFirstItemIndex = Math.max(0, itemCount - visibleItemCount);
         int maxFirstItemIndex = Math.max(rowBasedFirstItemIndex, slotBasedFirstItemIndex);
         int lastItemIndex = itemCount - 1;
         return Math.min(maxFirstItemIndex, lastItemIndex);
      } else {
         return 0;
      }
   }

   public static int getTotalRows(int itemCount, int columns) {
      return itemCount != 0 && columns != 0 ? MathUtil.divideCeil(itemCount, columns) : 0;
   }
}
