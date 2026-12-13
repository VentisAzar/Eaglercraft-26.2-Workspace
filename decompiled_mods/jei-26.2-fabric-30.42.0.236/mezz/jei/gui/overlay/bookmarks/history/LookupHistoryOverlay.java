package mezz.jei.gui.overlay.bookmarks.history;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.common.config.HistoryDisplaySide;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.IIngredientGridConfig;
import mezz.jei.common.config.IngredientGridBackgroundStyle;
import mezz.jei.common.config.IngredientGridNavigationMode;
import mezz.jei.common.gui.JeiGuiColors;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.util.ImmutablePoint2i;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.input.IDraggableIngredientInternal;
import mezz.jei.gui.input.IRecipeFocusSource;
import mezz.jei.gui.input.InputCommands;
import mezz.jei.gui.overlay.elements.IElement;
import mezz.jei.gui.overlay.history.LookupHistoryOverlayLayout;
import mezz.jei.gui.overlay.ingredients.IIngredientGridSource;
import mezz.jei.gui.overlay.ingredients.IngredientGridWithNavigation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public class LookupHistoryOverlay implements IRecipeFocusSource, ILookupHistoryOverlay {
   private final IngredientGridWithNavigation contents;
   private final IIngredientGridSource lookupHistory;
   private final IIngredientGridConfig historyListConfig;
   private final IClientConfig clientConfig;
   private final HistoryDisplaySide ownerDisplaySide;
   private Set<ImmutableRect2i> guiExclusionAreas = Set.of();
   private @Nullable IElement<?> pageAnchorElement;

   public LookupHistoryOverlay(
      IIngredientGridSource lookupHistory,
      IngredientGridWithNavigation contents,
      IIngredientGridConfig historyListConfig,
      IClientConfig clientConfig,
      HistoryDisplaySide ownerDisplaySide
   ) {
      this.lookupHistory = lookupHistory;
      this.contents = contents;
      this.historyListConfig = historyListConfig;
      this.clientConfig = clientConfig;
      this.ownerDisplaySide = ownerDisplaySide;
   }

   public boolean isListDisplayed() {
      return (Boolean)this.clientConfig.lookupHistoryEnabled().get() && this.isDisplayedOnThisSide() && this.contents.hasRoom();
   }

   @Override
   public boolean isDisplayedOnThisSide() {
      return this.ownerDisplaySide.equals(this.clientConfig.lookupHistoryDisplaySide().get());
   }

   public IIngredientGridSource getLookupHistory() {
      return this.lookupHistory;
   }

   public IInputTarget getResizeInputHandler() {
      return this.contents.getResizeInputHandler();
   }

   @Override
   public void setResizeBounds(ImmutableRect2i area, VerticalAlignment verticalAlignment) {
      this.contents.setResizeBounds(area, verticalAlignment);
   }

   @Override
   public int getDisplayHeight() {
      return LookupHistoryOverlayLayout.getDisplayHeight(
         (Integer)this.historyListConfig.maxRows().get(),
         ((IngredientGridBackgroundStyle)this.historyListConfig.backgroundStyle().get()).isEnabled(),
         ((IngredientGridNavigationMode)this.historyListConfig.navigationMode().get()).usesScrollbar()
      );
   }

   @Override
   public boolean isBackgroundEnabled() {
      return ((IngredientGridBackgroundStyle)this.historyListConfig.backgroundStyle().get()).isEnabled();
   }

   @Override
   public void updateBounds(ImmutableRect2i availableArea, Set<ImmutableRect2i> guiExclusionAreas, @Nullable ImmutablePoint2i mouseExclusionPoint) {
      this.guiExclusionAreas = guiExclusionAreas;
      this.pageAnchorElement = this.contents.getPageAnchorElement();
      this.contents.updateBounds(availableArea, guiExclusionAreas, mouseExclusionPoint);
   }

   @Override
   public void updateLayout() {
      this.contents.updateLayoutKeepingPageAnchorVisible(this.pageAnchorElement);
      this.pageAnchorElement = null;
   }

   private void drawLine(GuiGraphicsExtractor guiGraphics, ImmutableRect2i lineArea, int argbColor) {
      for (LookupHistoryOverlay.LineSegment segment : calculateLineSegments(lineArea, this.guiExclusionAreas)) {
         drawLineSegment(guiGraphics, segment.x1(), segment.x2(), lineArea.y(), lineArea.height(), argbColor);
      }
   }

   private static void drawLineSegment(GuiGraphicsExtractor guiGraphics, int x1, int x2, int y, int height, int argbColor) {
      int availableWidth = x2 - x1;
      if (availableWidth > 0) {
         int dashWidth = 8;
         int spacing = 6;
         if (availableWidth < 22) {
            guiGraphics.fill(Math.min(x1 + 8, x2), y, x1, y + height, argbColor);
         } else {
            int interval = 14;
            int dashCount = availableWidth / 14 + 1;
            float floatInterval = (float)(availableWidth - 8) / (dashCount - 1);

            for (int i = 0; i < dashCount; i++) {
               float x = x1 + i * floatInterval;
               guiGraphics.fill((int)Mth.clamp(x + 8.0F, x1, x2), y, (int)Mth.clamp(x, x1, x2), y + height, argbColor);
            }
         }
      }
   }

   static List<LookupHistoryOverlay.LineSegment> calculateLineSegments(ImmutableRect2i lineArea, Set<ImmutableRect2i> guiExclusionAreas) {
      if (lineArea.isEmpty()) {
         return List.of();
      }

      if (guiExclusionAreas.isEmpty()) {
         return List.of(new LookupHistoryOverlay.LineSegment(lineArea.x(), lineArea.x() + lineArea.width()));
      }

      List<LookupHistoryOverlay.LineSegment> blockedSegments = guiExclusionAreas.stream()
         .filter(lineArea::intersects)
         .map(
            exclusionArea -> new LookupHistoryOverlay.LineSegment(
               Math.max(lineArea.x(), exclusionArea.x()), Math.min(lineArea.x() + lineArea.width(), exclusionArea.x() + exclusionArea.width())
            )
         )
         .filter(segment -> segment.x1() < segment.x2())
         .sorted(Comparator.comparingInt(LookupHistoryOverlay.LineSegment::x1))
         .toList();
      if (blockedSegments.isEmpty()) {
         return List.of(new LookupHistoryOverlay.LineSegment(lineArea.x(), lineArea.x() + lineArea.width()));
      }

      List<LookupHistoryOverlay.LineSegment> lineSegments = new ArrayList<>();
      int currentX = lineArea.x();
      int lineRight = lineArea.x() + lineArea.width();

      for (LookupHistoryOverlay.LineSegment blockedSegment : blockedSegments) {
         if (blockedSegment.x1() > currentX) {
            lineSegments.add(new LookupHistoryOverlay.LineSegment(currentX, blockedSegment.x1()));
         }

         currentX = Math.max(currentX, blockedSegment.x2());
      }

      if (currentX < lineRight) {
         lineSegments.add(new LookupHistoryOverlay.LineSegment(currentX, lineRight));
      }

      return List.copyOf(lineSegments);
   }

   public void draw(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
      if (this.isListDisplayed()) {
         this.contents.drawForeground(minecraft, guiGraphics, mouseX, mouseY, partialTicks);
         if (!((IngredientGridBackgroundStyle)this.historyListConfig.backgroundStyle().get()).isEnabled()) {
            ImmutableRect2i area = this.contents.getBackgroundArea();
            int color = JeiGuiColors.getColor(JeiGuiColors.GuiColor.LOOKUP_HISTORY_LINE);
            ImmutableRect2i lineArea = new ImmutableRect2i(area.x(), area.y() - 3, area.width(), 1);
            this.drawLine(guiGraphics, lineArea, color);
         }
      }
   }

   public void drawTooltips(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      if (this.isListDisplayed()) {
         this.contents.drawTooltips(minecraft, guiGraphics, mouseX, mouseY);
      }
   }

   public void tick() {
      if (this.isListDisplayed()) {
         this.contents.tick();
      }
   }

   public ImmutableRect2i getArea() {
      return this.contents.getIngredientGridArea();
   }

   @Override
   public ImmutableRect2i getBackgroundArea() {
      return this.contents.getBackgroundArea();
   }

   public ImmutableRect2i getSlotBackgroundArea() {
      return this.contents.getSlotBackgroundArea();
   }

   @Override
   public void close() {
      this.guiExclusionAreas = Set.of();
      this.pageAnchorElement = null;
      this.contents.close();
   }

   public void drawOnForeground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      if (this.isListDisplayed()) {
         this.contents.drawOnForeground(guiGraphics, mouseX, mouseY);
      }
   }

   @Override
   public Stream<IClickableIngredientInternal<?>> getIngredientUnderMouse(double mouseX, double mouseY) {
      return this.isListDisplayed() ? this.contents.getIngredientUnderMouse(mouseX, mouseY) : Stream.empty();
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return this.isListDisplayed() && this.contents.isMouseOver(mouseX, mouseY);
   }

   @Override
   public Stream<IDraggableIngredientInternal<?>> getDraggableIngredientUnderMouse(double mouseX, double mouseY) {
      return this.isListDisplayed() ? this.contents.getDraggableIngredientUnderMouse(mouseX, mouseY) : Stream.empty();
   }

   public IInputTarget createInputHandler() {
      return this.contents.createInputHandler();
   }

   public void registerInputCommands(InputCommands commands, IInternalKeyMappings keys, BooleanSupplier active) {
      this.contents.registerInputCommands(commands, keys, active);
   }

   public Optional<IInputInteraction> beginDrag(Screen screen, UserInput input) {
      return this.contents.beginDrag(screen, input);
   }

   record LineSegment(int x1, int x2) {
   }
}
