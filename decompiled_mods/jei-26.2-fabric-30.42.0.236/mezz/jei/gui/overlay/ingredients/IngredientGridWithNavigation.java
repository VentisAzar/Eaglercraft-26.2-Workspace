package mezz.jei.gui.overlay.ingredients;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IScreenHelper;
import mezz.jei.common.Internal;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.IClientToggleState;
import mezz.jei.common.config.IIngredientGridConfig;
import mezz.jei.common.config.IngredientGridBackgroundStyle;
import mezz.jei.common.config.IngredientGridNavigationMode;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.handlers.InputGroup;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.network.IConnectionToServer;
import mezz.jei.common.util.ImmutablePoint2i;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.ImmutableSize2i;
import mezz.jei.gui.PageNavigation;
import mezz.jei.gui.elements.ScrollbarWidget;
import mezz.jei.gui.ghost.GhostIngredientDragManager;
import mezz.jei.gui.ghost.GhostIngredientQuickMoveManager;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.input.IDraggableIngredientInternal;
import mezz.jei.gui.input.IPaged;
import mezz.jei.gui.input.InputCommands;
import mezz.jei.gui.overlay.elements.IElement;
import mezz.jei.gui.util.CommandUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

public class IngredientGridWithNavigation implements IIngredientListOverlayContents {
   private final IngredientGridWithNavigationController controller;
   private final PageNavigation navigation;
   private final ScrollbarWidget scrollbar;
   private final IIngredientGridConfig gridConfig;
   private final IngredientGridResizer resizer;
   private @Nullable ImmutableRect2i resizeArea;
   private @Nullable VerticalAlignment resizeVerticalAlignment;
   private final IClientConfig clientConfig;
   private final IngredientGrid ingredientGrid;
   private final IIngredientGridSource ingredientSource;
   private final GhostIngredientDragManager ghostIngredientDragManager;
   private final IInputTarget inputHandler;
   private ImmutableRect2i backgroundArea = ImmutableRect2i.EMPTY;
   private ImmutableRect2i slotBackgroundArea = ImmutableRect2i.EMPTY;
   private @Nullable ImmutableRect2i availableArea;
   private Set<ImmutableRect2i> guiExclusionAreas = Set.of();
   private @Nullable ImmutablePoint2i mouseExclusionPoint;
   private boolean active;
   private boolean layoutDirty;

   public IngredientGridWithNavigation(
      String debugName,
      IIngredientGridSource ingredientSource,
      IngredientGrid ingredientGrid,
      IClientToggleState toggleState,
      IClientConfig clientConfig,
      IConnectionToServer serverConnection,
      IIngredientGridConfig gridConfig,
      IScreenHelper screenHelper,
      IIngredientManager ingredientManager
   ) {
      this.ingredientGrid = ingredientGrid;
      this.ingredientSource = ingredientSource;
      this.gridConfig = gridConfig;
      this.resizer = new IngredientGridResizer(this, gridConfig, clientConfig);
      this.clientConfig = clientConfig;
      CommandUtil commandUtil = new CommandUtil(clientConfig, serverConnection);
      this.ghostIngredientDragManager = new GhostIngredientDragManager(this.ingredientGrid, screenHelper, ingredientManager, toggleState);
      GhostIngredientQuickMoveManager ghostIngredientQuickMoveManager = new GhostIngredientQuickMoveManager(this.ingredientGrid, screenHelper);
      this.controller = new IngredientGridWithNavigationController(
         ingredientSource,
         this.ingredientGrid,
         gridConfig,
         toggleState,
         clientConfig,
         commandUtil,
         ingredientManager,
         this::isMouseOver,
         ghostIngredientQuickMoveManager
      );
      this.navigation = new PageNavigation(this.controller, false);
      this.scrollbar = new ScrollbarWidget(this.controller);
      this.controller.setOnLayoutChanged(this.navigation::updatePageNumber);
      this.inputHandler = new InputGroup(debugName, this.scrollbar, this.controller, this.navigation.createInputHandler());
      this.ingredientSource.addSourceListChangedListener(this::markLayoutDirty);
      this.addGridConfigListeners(gridConfig);
      Internal.registerRuntimeListenerRemoval(clientConfig.guiResizeEnabled().addListener(v -> this.resizer.resetInput()));
      Internal.registerRuntimeListenerRemoval(clientConfig.smoothScrollingEnabled().addListener(v -> this.markLayoutDirty()));
   }

   private void addGridConfigListeners(IIngredientGridConfig gridConfig) {
      Internal.registerRuntimeListenerRemoval(gridConfig.maxColumns().addListener(v -> this.markLayoutDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.maxRows().addListener(v -> this.markLayoutDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.backgroundStyle().addListener(v -> this.markLayoutDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.layoutMode().addListener(v -> this.markLayoutDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.navigationMode().addListener(v -> this.markLayoutDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.horizontalAlignment().addListener(v -> this.markLayoutDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.verticalAlignment().addListener(v -> this.markLayoutDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.navigationVisibility().addListener(v -> this.markLayoutDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.shrinkToFit().addListener(v -> this.markLayoutDirty()));
   }

   private void markLayoutDirty() {
      this.layoutDirty = true;
   }

   public void setResizeBounds(ImmutableRect2i area, VerticalAlignment verticalAlignment) {
      this.resizeArea = area;
      this.resizeVerticalAlignment = verticalAlignment;
   }

   VerticalAlignment getResizeVerticalAlignment() {
      return this.resizeVerticalAlignment != null ? this.resizeVerticalAlignment : (VerticalAlignment)this.gridConfig.verticalAlignment().get();
   }

   @Override
   public IInputTarget getResizeInputHandler() {
      return this.resizer;
   }

   boolean isResizeExcluded(double mouseX, double mouseY) {
      return this.guiExclusionAreas.stream().anyMatch(area -> area.contains(mouseX, mouseY))
         || this.mouseExclusionPoint != null && this.mouseExclusionPoint.x() == (int)mouseX && this.mouseExclusionPoint.y() == (int)mouseY;
   }

   ImmutableSize2i getMaximumResizeSize() {
      ImmutableRect2i area = this.resizeArea;
      if (area == null) {
         area = this.availableArea;
      }

      if (area == null) {
         return ImmutableSize2i.EMPTY;
      }

      ImmutableRect2i gridArea = this.ingredientGrid.getArea();
      int margin = 12;
      return new ImmutableSize2i(
         Math.max(0, area.width() - margin - (this.backgroundArea.width() - gridArea.width())),
         Math.max(0, area.height() - margin - (this.backgroundArea.height() - gridArea.height()))
      );
   }

   private void updateLayoutIfDirty() {
      if (this.layoutDirty && this.availableArea != null) {
         IElement<?> pageAnchorElement = this.getPageAnchorElement();
         this.updateBounds(this.availableArea, this.guiExclusionAreas, this.mouseExclusionPoint);
         this.controller.updateLayoutKeepingPageAnchorVisible(pageAnchorElement);
      }
   }

   @Override
   public boolean hasRoom() {
      this.updateLayoutIfDirty();
      return this.active;
   }

   @Override
   public void updateLayoutToFirstPage() {
      this.controller.updateLayoutToFirstPage();
   }

   @Override
   public void updateLayoutKeepingPageAnchorVisible(@Nullable IElement<?> pageAnchorElement) {
      this.controller.updateLayoutKeepingPageAnchorVisible(pageAnchorElement);
   }

   public void setPageAnchorElement(IElement<?> pageAnchorElement) {
      this.controller.setPageAnchorElement(pageAnchorElement);
   }

   public List<IElement<?>> getPageElements() {
      this.updateLayoutIfDirty();
      return this.controller.getPageElements();
   }

   @Override
   public @Nullable IElement<?> getPageAnchorElement() {
      return this.controller.getPageAnchorElement();
   }

   @Override
   public void updateBounds(ImmutableRect2i availableArea, Set<ImmutableRect2i> guiExclusionAreas, @Nullable ImmutablePoint2i mouseExclusionPoint) {
      this.availableArea = availableArea;
      this.guiExclusionAreas = guiExclusionAreas;
      this.mouseExclusionPoint = mouseExclusionPoint;
      this.layoutDirty = false;
      IngredientGridWithNavigationLayout layout = this.calculateLayout(availableArea, guiExclusionAreas, this.ingredientSource.getElements().size());
      this.applyLayout(layout, guiExclusionAreas, mouseExclusionPoint);
   }

   private IngredientGridWithNavigationLayout calculateLayout(ImmutableRect2i availableArea, Set<ImmutableRect2i> guiExclusionAreas, int ingredientCount) {
      return ((IngredientGridNavigationMode)this.gridConfig.navigationMode().get()).usesScrollbar()
         ? IngredientGridScrollbarLayout.calculate(this.gridConfig, availableArea, guiExclusionAreas, ingredientCount, this.isSmoothScrolling())
         : IngredientGridButtonNavigationLayout.calculate(this.gridConfig, availableArea, guiExclusionAreas, ingredientCount);
   }

   private void applyLayout(IngredientGridWithNavigationLayout layout, Set<ImmutableRect2i> guiExclusionAreas, @Nullable ImmutablePoint2i mouseExclusionPoint) {
      this.guiExclusionAreas = guiExclusionAreas;
      if (!layout.hasRoom()) {
         this.clearLayout();
      } else {
         this.ingredientGrid.updateBounds(layout.ingredientGridArea(), guiExclusionAreas, mouseExclusionPoint);
         this.slotBackgroundArea = layout.slotBackgroundArea();
         this.navigation.updateBounds(layout.navigationArea());
         this.scrollbar.updateBounds(layout.scrollbarArea());
         this.backgroundArea = layout.backgroundArea();
         this.active = true;
      }
   }

   private void clearLayout() {
      this.resizer.resetInput();
      this.ingredientGrid.updateBounds(ImmutableRect2i.EMPTY, Set.of(), null);
      this.slotBackgroundArea = ImmutableRect2i.EMPTY;
      this.navigation.updateBounds(ImmutableRect2i.EMPTY);
      this.scrollbar.updateBounds(ImmutableRect2i.EMPTY);
      this.backgroundArea = ImmutableRect2i.EMPTY;
      this.active = false;
   }

   @Override
   public ImmutableRect2i getBackgroundArea() {
      this.updateLayoutIfDirty();
      return this.backgroundArea;
   }

   public ImmutableRect2i getIngredientGridArea() {
      this.updateLayoutIfDirty();
      return this.ingredientGrid.getArea();
   }

   @Override
   public boolean isBackgroundEnabled() {
      return ((IngredientGridBackgroundStyle)this.gridConfig.backgroundStyle().get()).isEnabled();
   }

   @Override
   public ImmutableRect2i getSlotBackgroundArea() {
      this.updateLayoutIfDirty();
      return this.slotBackgroundArea;
   }

   public ImmutableRect2i getNextPageButtonArea() {
      this.updateLayoutIfDirty();
      return this.navigation.getNextButtonArea();
   }

   public ImmutableRect2i getBackButtonArea() {
      this.updateLayoutIfDirty();
      return this.navigation.getBackButtonArea();
   }

   public IPaged getPageDelegate() {
      return this.controller;
   }

   public void scrollByPixels(double pixels) {
      this.updateLayoutIfDirty();
      this.controller.scrollByPixels(pixels);
   }

   private boolean isSmoothScrolling() {
      return ((IngredientGridNavigationMode)this.gridConfig.navigationMode().get()).usesScrollbar()
         && (Boolean)this.clientConfig.smoothScrollingEnabled().get();
   }

   public void setPageButtonsForcePressed(boolean nextButton, boolean backButton) {
      this.navigation.setForcePressed(nextButton, backButton);
   }

   @Override
   public void drawForeground(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
      if (this.active) {
         boolean drawSlotBackgrounds = this.gridConfig.backgroundStyle().get() == IngredientGridBackgroundStyle.GRID;
         this.ingredientGrid.draw(minecraft, guiGraphics, mouseX, mouseY, drawSlotBackgrounds);
         this.scrollbar.draw(guiGraphics, mouseX, mouseY);
         this.navigation.draw(minecraft, guiGraphics, mouseX, mouseY, partialTicks);
         this.resizer.requestCursor(guiGraphics, mouseX, mouseY);
      }
   }

   @Override
   public void drawTooltips(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      this.updateLayoutIfDirty();
      if (this.active) {
         this.ghostIngredientDragManager.drawTooltips(minecraft, guiGraphics, mouseX, mouseY);
         if (!this.resizer.isMouseOver(mouseX, mouseY)) {
            this.ingredientGrid.drawTooltips(minecraft, guiGraphics, mouseX, mouseY);
         }
      }
   }

   @Override
   public void tick() {
      if (this.active) {
         this.ingredientGrid.tick();
      }
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      this.updateLayoutIfDirty();
      return this.active
         && (this.backgroundArea.contains(mouseX, mouseY) || this.resizer.isOverResizeHandle(mouseX, mouseY))
         && this.guiExclusionAreas.stream().noneMatch(area -> area.contains(mouseX, mouseY));
   }

   @Override
   public IInputTarget createDeleteItemInputHandler() {
      return this.ingredientGrid.getInputHandler();
   }

   @Override
   public IInputTarget createInputHandler() {
      return this.inputHandler;
   }

   @Override
   public void registerInputCommands(InputCommands commands, IInternalKeyMappings keys, BooleanSupplier active) {
      this.controller.registerInputCommands(commands, keys, active);
   }

   @Override
   public Stream<IClickableIngredientInternal<?>> getIngredientUnderMouse(double mouseX, double mouseY) {
      this.updateLayoutIfDirty();
      return this.active && !this.resizer.isMouseOver(mouseX, mouseY)
         ? this.ingredientGrid.getIngredientUnderMouse(mouseX, mouseY).map(this.controller::createPageAnchorIngredient)
         : Stream.empty();
   }

   @Override
   public Stream<IDraggableIngredientInternal<?>> getDraggableIngredientUnderMouse(double mouseX, double mouseY) {
      this.updateLayoutIfDirty();
      return this.active && !this.resizer.isMouseOver(mouseX, mouseY) ? this.ingredientGrid.getDraggableIngredientUnderMouse(mouseX, mouseY) : Stream.empty();
   }

   @Override
   public <T> Stream<T> getVisibleIngredients(IIngredientType<T> ingredientType) {
      this.updateLayoutIfDirty();
      return !this.active ? Stream.empty() : this.ingredientGrid.getVisibleIngredients(ingredientType);
   }

   @Override
   public boolean isEmpty() {
      return this.ingredientSource.getElements().isEmpty();
   }

   @Override
   public void close() {
      this.clearLayout();
      this.ghostIngredientDragManager.stopDrag();
   }

   @Override
   public void drawOnForeground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      this.updateLayoutIfDirty();
      if (this.active) {
         this.ghostIngredientDragManager.drawOnForeground(guiGraphics, mouseX, mouseY);
      }
   }

   @Override
   public Optional<IInputInteraction> beginDrag(Screen screen, UserInput input) {
      return this.ghostIngredientDragManager.beginDrag(screen, input);
   }

   public int size() {
      return !this.active ? 0 : this.ingredientGrid.size();
   }

   public Stream<IngredientListSlot> getSlots() {
      this.updateLayoutIfDirty();
      return !this.active ? Stream.empty() : this.ingredientGrid.getSlots();
   }

   public List<IngredientListSlot> getAllSlots() {
      this.updateLayoutIfDirty();
      return !this.active ? List.of() : this.ingredientGrid.getAllSlots();
   }
}
