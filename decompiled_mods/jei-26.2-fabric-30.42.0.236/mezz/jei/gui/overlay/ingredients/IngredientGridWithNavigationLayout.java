package mezz.jei.gui.overlay.ingredients;

import java.util.Set;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.common.config.IIngredientGridConfig;
import mezz.jei.common.config.IngredientGridBackgroundStyle;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.ImmutableSize2i;
import mezz.jei.common.util.MathUtil;
import mezz.jei.gui.util.AlignmentUtil;

public record IngredientGridWithNavigationLayout(
   ImmutableRect2i ingredientGridArea,
   int availableSlotCount,
   ImmutableRect2i slotBackgroundArea,
   ImmutableRect2i navigationArea,
   ImmutableRect2i scrollbarArea,
   ImmutableRect2i backgroundArea,
   boolean navigationEnabled,
   boolean scrollbarEnabled
) {
   public static final int NAVIGATION_HEIGHT = 20;
   public static final int BORDER_MARGIN = 6;
   public static final int BORDER_PADDING = 5;
   public static final int INNER_PADDING = 2;

   public static ImmutableRect2i getAvailableGridArea(IIngredientGridConfig gridConfig, ImmutableRect2i availableArea) {
      return getAvailableGridArea(gridConfig, availableArea, true);
   }

   public static ImmutableRect2i getAvailableGridArea(IIngredientGridConfig gridConfig, ImmutableRect2i availableArea, boolean reserveNavigationArea) {
      ImmutableRect2i availableGridArea = availableArea.insetBy(6);
      if (reserveNavigationArea) {
         availableGridArea = availableGridArea.cropTop(22);
      }

      if (((IngredientGridBackgroundStyle)gridConfig.backgroundStyle().get()).isEnabled()) {
         availableGridArea = availableGridArea.insetBy(7);
      }

      ImmutableRect2i estimatedGridArea = IngredientGridLayout.calculateBounds(gridConfig, availableGridArea, false);
      return estimatedGridArea.isEmpty() ? ImmutableRect2i.EMPTY : availableGridArea;
   }

   public static IngredientGridWithNavigationLayout fromGridArea(
      IIngredientGridConfig gridConfig, ImmutableRect2i ingredientGridArea, boolean navigationEnabled
   ) {
      ImmutableRect2i slotBackgroundArea = calculateSlotBackgroundArea(ingredientGridArea, gridConfig);
      ImmutableRect2i navigationArea = calculateNavigationArea(slotBackgroundArea, navigationEnabled);
      return fromGridArea(
         gridConfig,
         ingredientGridArea,
         IngredientGridLayout.calculateAvailableSlotCount(ingredientGridArea, Set.of()),
         navigationArea,
         navigationArea,
         navigationEnabled,
         ImmutableRect2i.EMPTY,
         false
      );
   }

   static IngredientGridWithNavigationLayout fromGridArea(
      IIngredientGridConfig gridConfig,
      ImmutableRect2i ingredientGridArea,
      int availableSlotCount,
      ImmutableRect2i navigationArea,
      ImmutableRect2i backgroundNavigationArea,
      boolean navigationEnabled,
      ImmutableRect2i scrollbarArea,
      boolean scrollbarEnabled
   ) {
      ImmutableRect2i slotBackgroundArea = calculateSlotBackgroundArea(ingredientGridArea, gridConfig);
      ImmutableRect2i backgroundArea = MathUtil.union(MathUtil.union(slotBackgroundArea, backgroundNavigationArea), scrollbarArea);
      if (((IngredientGridBackgroundStyle)gridConfig.backgroundStyle().get()).isEnabled() && !backgroundArea.isEmpty()) {
         backgroundArea = backgroundArea.expandBy(5);
      }

      return new IngredientGridWithNavigationLayout(
         ingredientGridArea, availableSlotCount, slotBackgroundArea, navigationArea, scrollbarArea, backgroundArea, navigationEnabled, scrollbarEnabled
      );
   }

   public static ImmutableRect2i calculateSlotBackgroundArea(ImmutableRect2i ingredientGridArea, IIngredientGridConfig gridConfig) {
      if (ingredientGridArea.isEmpty()) {
         return ImmutableRect2i.EMPTY;
      } else {
         return ((IngredientGridBackgroundStyle)gridConfig.backgroundStyle().get()).isEnabled() ? ingredientGridArea.expandBy(2) : ingredientGridArea;
      }
   }

   IngredientGridWithNavigationLayout shrinkToFit(IIngredientGridConfig gridConfig, Set<ImmutableRect2i> exclusionAreas, int ingredientCount) {
      if ((Boolean)gridConfig.shrinkToFit().get() && this.hasRoom() && ingredientCount <= this.availableSlotCount) {
         int columns = this.ingredientGridArea.width() / IngredientGridLayout.INGREDIENT_WIDTH;
         int requiredSlots = Math.max(1, ingredientCount);
         int minRows = Math.max(gridConfig.getMinRows(), Math.ceilDiv(requiredSlots, columns));
         int rows = minRows;

         ImmutableRect2i gridArea;
         int slotCount;
         ImmutableRect2i resizedNavigationArea;
         while (true) {
            if (rows * IngredientGridLayout.INGREDIENT_HEIGHT >= this.ingredientGridArea.height()) {
               return this;
            }

            ImmutableSize2i size = new ImmutableSize2i(this.ingredientGridArea.width(), rows * IngredientGridLayout.INGREDIENT_HEIGHT);
            gridArea = AlignmentUtil.align(
               size,
               this.ingredientGridArea,
               (HorizontalAlignment)gridConfig.horizontalAlignment().get(),
               (VerticalAlignment)gridConfig.verticalAlignment().get()
            );
            slotCount = IngredientGridLayout.calculateAvailableSlotCount(gridArea, exclusionAreas);
            if (slotCount >= requiredSlots) {
               resizedNavigationArea = ImmutableRect2i.EMPTY;
               if (!this.navigationEnabled) {
                  break;
               }

               resizedNavigationArea = this.navigationArea.moveDown(gridArea.y() - this.ingredientGridArea.y());
               if (!exclusionAreas.stream().anyMatch(resizedNavigationArea::intersects)) {
                  break;
               }
            }

            rows++;
         }

         ImmutableRect2i resizedSlotBackgroundArea = calculateSlotBackgroundArea(gridArea, gridConfig);
         ImmutableRect2i resizedScrollbarArea = ImmutableRect2i.EMPTY;
         if (this.scrollbarEnabled) {
            resizedScrollbarArea = new ImmutableRect2i(
               this.scrollbarArea.x(), resizedSlotBackgroundArea.y(), this.scrollbarArea.width(), resizedSlotBackgroundArea.height()
            );
         }

         return fromGridArea(
            gridConfig,
            gridArea,
            slotCount,
            resizedNavigationArea,
            calculateNavigationArea(resizedSlotBackgroundArea, this.navigationEnabled),
            this.navigationEnabled,
            resizedScrollbarArea,
            this.scrollbarEnabled
         );
      } else {
         return this;
      }
   }

   public static ImmutableRect2i calculateNavigationArea(ImmutableRect2i slotBackgroundArea, boolean navigationEnabled) {
      return !navigationEnabled ? ImmutableRect2i.EMPTY : slotBackgroundArea.keepTop(20).moveUp(22);
   }

   public boolean hasRoom() {
      return !this.ingredientGridArea.isEmpty()
         && this.availableSlotCount > 0
         && (!this.navigationEnabled || !this.navigationArea.isEmpty())
         && (!this.scrollbarEnabled || !this.scrollbarArea.isEmpty());
   }
}
