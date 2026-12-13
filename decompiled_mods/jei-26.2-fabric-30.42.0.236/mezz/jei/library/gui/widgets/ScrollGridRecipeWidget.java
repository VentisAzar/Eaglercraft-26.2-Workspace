package mezz.jei.library.gui.widgets;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.RecipeSlotUnderMouse;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IScrollGridWidget;
import mezz.jei.api.gui.widgets.ISlottedRecipeWidget;
import mezz.jei.api.gui.widgets.ScrollbarVisibility;
import mezz.jei.common.Internal;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.gui.GridScrollMath;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.ImmutableSize2i;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.jspecify.annotations.Nullable;

public class ScrollGridRecipeWidget extends AbstractScrollWidget implements IScrollGridWidget, ISlottedRecipeWidget, IJeiInputHandler {
   private final IDrawable slotBackground;
   private final int columns;
   private final int visibleRows;
   private final Consumer<List<IRecipeSlotDrawable>> claimSlots;
   private List<IRecipeSlotDrawable> slots;
   private ScrollGridRecipeWidget.@Nullable Placement placement;

   public static ImmutableSize2i calculateSize(int columns, int visibleRows) {
      IDrawable slotBackground = Internal.getTextures().getSlot();
      return new ImmutableSize2i(columns * slotBackground.getWidth() + getScrollBoxScrollbarExtraWidth(), visibleRows * slotBackground.getHeight());
   }

   public static ScrollGridRecipeWidget create(List<IRecipeSlotDrawable> slots, int columns, int visibleRows) {
      return create(slots, columns, visibleRows, ignored -> {});
   }

   public static ScrollGridRecipeWidget create(List<IRecipeSlotDrawable> slots, int columns, int visibleRows, Consumer<List<IRecipeSlotDrawable>> claimSlots) {
      ImmutableSize2i size = calculateSize(columns, visibleRows);
      ImmutableRect2i area = new ImmutableRect2i(0, 0, size.width(), size.height());
      return new ScrollGridRecipeWidget(area, columns, visibleRows, slots, claimSlots);
   }

   public ScrollGridRecipeWidget(ImmutableRect2i area, int columns, int visibleRows, List<IRecipeSlotDrawable> slots) {
      this(area, columns, visibleRows, slots, ignored -> {});
   }

   private ScrollGridRecipeWidget(
      ImmutableRect2i area, int columns, int visibleRows, List<IRecipeSlotDrawable> slots, Consumer<List<IRecipeSlotDrawable>> claimSlots
   ) {
      super(area);
      this.claimSlots = claimSlots;
      this.slotBackground = Internal.getTextures().getSlot();
      this.columns = columns;
      this.visibleRows = visibleRows;
      this.slots = List.copyOf(slots);
      claimSlots.accept(this.slots);
   }

   public ScrollGridRecipeWidget setSlots(List<IRecipeSlotDrawable> slots) {
      this.slots = List.copyOf(slots);
      this.claimSlots.accept(this.slots);
      this.resetScroll();
      return this;
   }

   public ScrollGridRecipeWidget setScrollbarVisibility(ScrollbarVisibility visibility) {
      super.setScrollbarVisibility(visibility);
      return this;
   }

   @Override
   protected ImmutableRect2i getWidgetArea() {
      ImmutableRect2i widgetArea = this.area;
      if (!this.isScrollbarVisible()) {
         widgetArea = widgetArea.cropRight(getScrollBoxScrollbarExtraWidth());
      }

      return this.placement != null ? this.placement.align(widgetArea) : widgetArea;
   }

   private int getHiddenRows() {
      return GridScrollMath.getHiddenRows(this.slots.size(), this.columns, this.visibleRows);
   }

   public ScrollGridRecipeWidget setPosition(int xPos, int yPos) {
      this.area = this.area.setPosition(xPos, yPos);
      this.placement = null;
      return this;
   }

   public ScrollGridRecipeWidget setPosition(
      int areaX, int areaY, int areaWidth, int areaHeight, HorizontalAlignment horizontalAlignment, VerticalAlignment verticalAlignment
   ) {
      this.placement = new ScrollGridRecipeWidget.Placement(new ImmutableRect2i(areaX, areaY, areaWidth, areaHeight), horizontalAlignment, verticalAlignment);
      return this;
   }

   @Override
   public int getWidth() {
      return this.getWidgetArea().width();
   }

   @Override
   public int getHeight() {
      return this.area.height();
   }

   @Override
   public ScreenRectangle getScreenRectangle() {
      return this.getArea();
   }

   @Override
   protected int getVisibleAmount() {
      return this.isSmoothScrolling() ? this.visibleRows * this.slotBackground.getHeight() : this.visibleRows;
   }

   @Override
   protected int getHiddenAmount() {
      int hiddenRows = this.getHiddenRows();
      return this.isSmoothScrolling() ? hiddenRows * this.slotBackground.getHeight() : hiddenRows;
   }

   @Override
   protected void drawContents(GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY, float scrollOffsetY) {
      int totalSlots = this.slots.size();
      int scrollPixelOffset = this.getScrollPixelOffset();
      int slotWidth = this.slotBackground.getWidth();
      int slotHeight = this.slotBackground.getHeight();
      int firstRow = scrollPixelOffset / slotHeight;
      int firstIndex = this.columns * firstRow;
      int rowPixelOffset = scrollPixelOffset % slotHeight;
      int renderedRows = this.visibleRows;
      if (rowPixelOffset > 0) {
         renderedRows++;
      }

      if (rowPixelOffset > 0) {
         guiGraphics.enableScissor(
            this.contentsArea.x(), this.contentsArea.y(), this.contentsArea.x() + this.contentsArea.width(), this.contentsArea.y() + this.contentsArea.height()
         );
      }

      try {
         for (int row = 0; row < renderedRows; row++) {
            for (int column = 0; column < this.columns; column++) {
               int slotIndex = firstIndex + row * this.columns + column;
               ImmutableRect2i slotArea = this.getSlotArea(column, row, rowPixelOffset);
               this.slotBackground.draw(guiGraphics, slotArea.x(), slotArea.y());
               if (slotIndex < totalSlots) {
                  IRecipeSlotDrawable slot = this.slots.get(slotIndex);
                  setSlotPosition(slot, slotArea);
                  boolean hovered = this.isMouseOverSlot(slot, slotArea, mouseX, mouseY);
                  slot.draw(guiGraphics, hovered);
               }
            }
         }
      } finally {
         if (rowPixelOffset > 0) {
            guiGraphics.disableScissor();
         }
      }
   }

   @Override
   public Optional<RecipeSlotUnderMouse> getSlotUnderMouse(double mouseX, double mouseY) {
      if (!this.contentsArea.contains(mouseX, mouseY)) {
         return Optional.empty();
      }

      int firstRow = this.getFirstRow();
      int startIndex = firstRow * this.columns;
      int rowPixelOffset = this.getRowPixelOffset();
      int visibleRowCount = this.visibleRows;
      if (rowPixelOffset > 0) {
         visibleRowCount++;
      }

      int endIndex = Math.min(startIndex + visibleRowCount * this.columns, this.slots.size());

      for (int i = startIndex; i < endIndex; i++) {
         int visibleIndex = i - startIndex;
         int column = visibleIndex % this.columns;
         int row = visibleIndex / this.columns;
         ImmutableRect2i slotArea = this.getSlotArea(column, row, rowPixelOffset);
         IRecipeSlotDrawable slot = this.slots.get(i);
         setSlotPosition(slot, slotArea);
         if (this.isMouseOverSlot(slot, slotArea, mouseX, mouseY)) {
            return Optional.of(new RecipeSlotUnderMouse(slot, this.getPosition()));
         }
      }

      return Optional.empty();
   }

   private ImmutableRect2i getSlotArea(int column, int row, int rowPixelOffset) {
      int slotWidth = this.slotBackground.getWidth();
      int slotHeight = this.slotBackground.getHeight();
      return new ImmutableRect2i(column * slotWidth, row * slotHeight - rowPixelOffset, slotWidth, slotHeight);
   }

   private static void setSlotPosition(IRecipeSlotDrawable slot, ImmutableRect2i slotArea) {
      slot.setPosition(slotArea.x() + 1, slotArea.y() + 1);
   }

   private boolean isMouseOverSlot(IRecipeSlotDrawable slot, ImmutableRect2i slotArea, double mouseX, double mouseY) {
      return this.contentsArea.contains(mouseX, mouseY) && (slotArea.contains(mouseX, mouseY) || slot.isMouseOver(mouseX, mouseY));
   }

   @Override
   protected float calculateScrollAmount(double scrollDeltaY) {
      int hiddenRows = this.getHiddenRows();
      if (this.isSmoothScrolling()) {
         int hiddenPixels = hiddenRows * this.slotBackground.getHeight();
         if (hiddenPixels == 0) {
            return 0.0F;
         }

         IClientConfig clientConfig = Internal.getClientConfigs().getClientConfig();
         return (float)(scrollDeltaY * ((Integer)clientConfig.smoothScrollRate().get()).intValue() / hiddenPixels);
      } else {
         return (float)(scrollDeltaY / hiddenRows);
      }
   }

   private boolean isSmoothScrolling() {
      return (Boolean)Internal.getClientConfigs().getClientConfig().smoothScrollingEnabled().get();
   }

   private int getScrollPixelOffset() {
      return this.isSmoothScrolling()
         ? GridScrollMath.getSmoothScrollPixelOffset(this.getHiddenRows(), this.slotBackground.getHeight(), this.getScrollOffsetY())
         : this.getFirstRow() * this.slotBackground.getHeight();
   }

   private int getFirstRow() {
      return this.isSmoothScrolling()
         ? GridScrollMath.getFirstRowForSmoothScrollPixelOffset(this.getScrollPixelOffset(), this.slotBackground.getHeight())
         : GridScrollMath.getFirstRowForScrollOffset(this.getHiddenRows(), this.getScrollOffsetY());
   }

   private int getRowPixelOffset() {
      return this.getScrollPixelOffset() % this.slotBackground.getHeight();
   }

   private record Placement(ImmutableRect2i area, HorizontalAlignment horizontalAlignment, VerticalAlignment verticalAlignment) {
      private ImmutableRect2i align(ImmutableRect2i widgetArea) {
         int x = this.area.x() + this.horizontalAlignment.getXPos(this.area.width(), widgetArea.width());
         int y = this.area.y() + this.verticalAlignment.getYPos(this.area.height(), widgetArea.height());
         return widgetArea.setPosition(x, y);
      }
   }
}
