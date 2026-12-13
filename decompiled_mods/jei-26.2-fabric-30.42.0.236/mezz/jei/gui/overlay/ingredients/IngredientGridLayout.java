package mezz.jei.gui.overlay.ingredients;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.common.config.IIngredientGridConfig;
import mezz.jei.common.util.ImmutablePoint2i;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.ImmutableSize2i;
import mezz.jei.common.util.MathUtil;
import mezz.jei.gui.ingredients.GuiIngredientProperties;
import mezz.jei.gui.util.AlignmentUtil;
import org.jspecify.annotations.Nullable;

public final class IngredientGridLayout {
   public static final int INGREDIENT_PADDING = 1;
   public static final int INGREDIENT_WIDTH = GuiIngredientProperties.getWidth(1);
   public static final int INGREDIENT_HEIGHT = GuiIngredientProperties.getHeight(1);

   private IngredientGridLayout() {
   }

   public static ImmutableSize2i calculateSize(IIngredientGridConfig config, ImmutableRect2i availableArea, boolean allowPartialRows) {
      int columns = Math.min(availableArea.getWidth() / INGREDIENT_WIDTH, (Integer)config.maxColumns().get());
      int rows = Math.min(availableArea.getHeight() / INGREDIENT_HEIGHT, (Integer)config.maxRows().get());
      if (rows >= config.getMinRows() && columns >= config.getMinColumns()) {
         int height = rows * INGREDIENT_HEIGHT;
         if (allowPartialRows && rows < (Integer)config.maxRows().get()) {
            height = availableArea.height();
         }

         return new ImmutableSize2i(columns * INGREDIENT_WIDTH, height);
      } else {
         return ImmutableSize2i.EMPTY;
      }
   }

   public static ImmutableRect2i calculateBounds(IIngredientGridConfig config, ImmutableRect2i availableArea, boolean allowPartialRows) {
      ImmutableSize2i size = calculateSize(config, availableArea, allowPartialRows);
      return AlignmentUtil.align(
         size, availableArea, (HorizontalAlignment)config.horizontalAlignment().get(), (VerticalAlignment)config.verticalAlignment().get()
      );
   }

   public static int calculateAvailableSlotCount(ImmutableRect2i area, Set<ImmutableRect2i> exclusionAreas) {
      int blocked = 0;
      List<IngredientGridLayout.SlotLayout> slotLayouts = calculateSlots(area, exclusionAreas, null, 0);

      for (IngredientGridLayout.SlotLayout slotLayout : slotLayouts) {
         if (slotLayout.blocked()) {
            blocked++;
         }
      }

      return slotLayouts.size() - blocked;
   }

   public static List<IngredientGridLayout.SlotLayout> calculateSlots(
      ImmutableRect2i area, Set<ImmutableRect2i> exclusionAreas, @Nullable ImmutablePoint2i mouseExclusionPoint, int smoothScrollRowPixelOffset
   ) {
      List<IngredientGridLayout.SlotLayout> slotLayouts = new ArrayList<>();
      int rowPixelOffset = Math.clamp(smoothScrollRowPixelOffset, 0, INGREDIENT_HEIGHT - 1);

      for (int y = area.getY() - rowPixelOffset; y < area.getY() + area.getHeight(); y += INGREDIENT_HEIGHT) {
         for (int x = area.getX(); x < area.getX() + area.getWidth(); x += INGREDIENT_WIDTH) {
            ImmutableRect2i slotArea = new ImmutableRect2i(x, y, INGREDIENT_WIDTH, INGREDIENT_HEIGHT);
            slotLayouts.add(new IngredientGridLayout.SlotLayout(slotArea, isSlotBlocked(slotArea, exclusionAreas, mouseExclusionPoint)));
         }
      }

      return slotLayouts;
   }

   private static boolean isSlotBlocked(ImmutableRect2i stackArea, Set<ImmutableRect2i> exclusionAreas, @Nullable ImmutablePoint2i mouseExclusionPoint) {
      return MathUtil.intersects(exclusionAreas, stackArea.expandBy(2)) || mouseExclusionPoint != null && stackArea.contains(mouseExclusionPoint);
   }

   public record SlotLayout(ImmutableRect2i area, boolean blocked) {
   }
}
