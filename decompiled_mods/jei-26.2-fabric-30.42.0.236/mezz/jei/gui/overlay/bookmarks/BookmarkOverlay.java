package mezz.jei.gui.overlay.bookmarks;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import mezz.jei.api.gui.handlers.IGuiProperties;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IBookmarkOverlay;
import mezz.jei.api.runtime.IScreenHelper;
import mezz.jei.common.Internal;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.IClientToggleState;
import mezz.jei.common.config.IIngredientGridConfig;
import mezz.jei.common.config.IngredientGridNavigationMode;
import mezz.jei.common.gui.JeiGuiColors;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.MouseUtil;
import mezz.jei.common.input.handlers.InputGroup;
import mezz.jei.common.transfer.RecipeTransferService;
import mezz.jei.common.util.ImmutablePoint2i;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.MathUtil;
import mezz.jei.gui.bookmarks.BookmarkList;
import mezz.jei.gui.bookmarks.IBookmark;
import mezz.jei.gui.elements.IconButton;
import mezz.jei.gui.input.DragSource;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.input.IDraggableIngredientInternal;
import mezz.jei.gui.input.IPaged;
import mezz.jei.gui.input.IRecipeFocusSource;
import mezz.jei.gui.input.InputArea;
import mezz.jei.gui.input.InputCommands;
import mezz.jei.gui.overlay.GuiPropertiesCache;
import mezz.jei.gui.overlay.IScreenPropertiesUpdater;
import mezz.jei.gui.overlay.bookmarks.history.LookupHistoryButtonController;
import mezz.jei.gui.overlay.bookmarks.history.LookupHistoryOverlay;
import mezz.jei.gui.overlay.elements.IElement;
import mezz.jei.gui.overlay.ingredients.IIngredientGridSource;
import mezz.jei.gui.overlay.ingredients.IngredientGridBackgroundRenderer;
import mezz.jei.gui.overlay.ingredients.IngredientGridLayout;
import mezz.jei.gui.overlay.ingredients.IngredientGridWithNavigation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

public class BookmarkOverlay implements IRecipeFocusSource, IBookmarkOverlay {
   private static final int BORDER_MARGIN = 6;
   private static final int INNER_PADDING = 2;
   private static final int BUTTON_SIZE = 20;
   private static final int LOOKUP_HISTORY_BOTTOM_PADDING = 6;
   private static final int LOOKUP_HISTORY_PADDING_EXTRA = 4;
   private static final int BUTTON_GAP = 2;
   private static final int BUTTON_ROW_WIDTH = 42;
   private final BookmarkDragManager bookmarkDragManager;
   private final GuiPropertiesCache<Screen> guiPropertiesCache;
   private final IngredientGridWithNavigation contents;
   private final LookupHistoryOverlay lookupHistoryOverlay;
   private final IngredientGridBackgroundRenderer backgroundRenderer;
   private final IconButton bookmarkButton;
   private final IconButton historyButton;
   private final BookmarkList bookmarkList;
   private final IClientToggleState toggleState;
   private final IClientConfig clientConfig;
   private final IIngredientGridConfig bookmarkListConfig;
   private final BookmarkPreviewTooltipController previewTooltipController;
   private boolean screenPropertiesDirty;

   public BookmarkOverlay(
      BookmarkList bookmarkList,
      RecipeTransferService recipeTransferService,
      IngredientGridWithNavigation contents,
      LookupHistoryOverlay lookupHistoryOverlay,
      IngredientGridBackgroundRenderer backgroundRenderer,
      IClientToggleState toggleState,
      IClientConfig clientConfig,
      IIngredientGridConfig bookmarkListConfig,
      IScreenHelper screenHelper,
      IInternalKeyMappings keyBindings
   ) {
      this.bookmarkList = bookmarkList;
      this.toggleState = toggleState;
      this.clientConfig = clientConfig;
      this.bookmarkListConfig = bookmarkListConfig;
      this.bookmarkButton = new IconButton(new BookmarkButtonController(this, bookmarkList, toggleState, keyBindings));
      this.historyButton = new IconButton(new LookupHistoryButtonController(clientConfig));
      this.contents = contents;
      this.lookupHistoryOverlay = lookupHistoryOverlay;
      this.backgroundRenderer = backgroundRenderer;
      this.guiPropertiesCache = new GuiPropertiesCache<>(screen -> screenHelper.getGuiProperties(screen).orElse(null));
      this.bookmarkDragManager = new BookmarkDragManager(this);
      this.previewTooltipController = new BookmarkPreviewTooltipController(this, recipeTransferService);
      bookmarkList.addSourceListChangedListener(() -> {
         toggleState.setBookmarkEnabled(!bookmarkList.isEmpty());
         this.markScreenPropertiesDirty();
      });
      lookupHistoryOverlay.getLookupHistory().addSourceListChangedListener(this::markScreenPropertiesDirty);
      Internal.registerRuntimeListenerRemoval(clientConfig.lookupHistoryEnabled().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(clientConfig.maxLookupHistoryRows().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(clientConfig.maxLookupHistoryColumns().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(clientConfig.lookupHistoryDisplaySide().addListener(v -> this.markScreenPropertiesDirty()));
      this.addGridConfigListeners(bookmarkListConfig);
   }

   public BookmarkList getBookmarkList() {
      return this.bookmarkList;
   }

   public boolean isListDisplayed() {
      this.updateScreenPropertiesIfDirty();
      return this.toggleState.isBookmarkOverlayEnabled() && this.guiPropertiesCache.hasValidScreen() && this.contents.hasRoom() && !this.bookmarkList.isEmpty();
   }

   public boolean hasRoom() {
      this.updateScreenPropertiesIfDirty();
      return this.contents.hasRoom();
   }

   private void markScreenPropertiesDirty() {
      this.screenPropertiesDirty = true;
   }

   private void addGridConfigListeners(IIngredientGridConfig gridConfig) {
      Internal.registerRuntimeListenerRemoval(gridConfig.maxColumns().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.maxRows().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.backgroundStyle().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.layoutMode().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.navigationMode().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.horizontalAlignment().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.verticalAlignment().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.navigationVisibility().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(gridConfig.shrinkToFit().addListener(v -> this.markScreenPropertiesDirty()));
   }

   private void updateScreenPropertiesIfDirty() {
      if (this.screenPropertiesDirty) {
         this.screenPropertiesDirty = false;
         Minecraft minecraft = Minecraft.getInstance();
         this.getScreenPropertiesUpdater().updateScreen(minecraft.gui.screen()).forceUpdate();
      }
   }

   public IScreenPropertiesUpdater getScreenPropertiesUpdater() {
      return this.guiPropertiesCache.createUpdater(this::onGuiPropertiesChanged);
   }

   private void onGuiPropertiesChanged() {
      IGuiProperties guiProperties = this.guiPropertiesCache.getGuiProperties();
      if (guiProperties == null) {
         this.contents.close();
         this.lookupHistoryOverlay.close();
      } else {
         this.updateBounds(guiProperties, this.guiPropertiesCache.getGuiExclusionAreas());
      }
   }

   private void updateBounds(IGuiProperties guiProperties, Set<ImmutableRect2i> guiExclusionAreas) {
      ImmutableRect2i displayArea = BookmarkOverlayLayout.calculateDisplayArea(guiProperties, guiExclusionAreas);
      ImmutablePoint2i mouseExclusionArea = this.guiPropertiesCache.getMouseExclusionArea();
      ImmutableRect2i availableContentsArea = displayArea.cropBottom(22);
      Optional<ImmutableRect2i> historyArea = Optional.empty();
      if ((Boolean)this.clientConfig.lookupHistoryEnabled().get() && this.lookupHistoryOverlay.isDisplayedOnThisSide()) {
         int lookupHistoryDisplayHeight = this.lookupHistoryOverlay.getDisplayHeight();
         if (lookupHistoryDisplayHeight > 0) {
            ImmutableRect2i area = displayArea.cropBottom(26).keepBottom(lookupHistoryDisplayHeight);
            historyArea = Optional.of(area);
            availableContentsArea = cropBottomTo(availableContentsArea, area.y() - 4);
         }
      }

      IElement<?> pageAnchorElement = this.contents.getPageAnchorElement();
      this.contents.updateBounds(availableContentsArea, guiExclusionAreas, mouseExclusionArea);
      this.contents.updateLayoutKeepingPageAnchorVisible(pageAnchorElement);
      historyArea.ifPresent(area -> {
         this.lookupHistoryOverlay.updateBounds(area, guiExclusionAreas, mouseExclusionArea);
         this.lookupHistoryOverlay.updateLayout();
         ImmutableRect2i resizeArea = displayArea.cropBottom(26);
         this.lookupHistoryOverlay.setResizeBounds(resizeArea, VerticalAlignment.BOTTOM);
      });
      ImmutableRect2i insetDisplayArea = displayArea.insetBy(6);
      if (insetDisplayArea.getWidth() < 42 || insetDisplayArea.getHeight() < 20) {
         this.bookmarkButton.updateBounds(ImmutableRect2i.EMPTY);
         this.historyButton.updateBounds(ImmutableRect2i.EMPTY);
      } else if (this.contents.hasRoom() && this.contents.getBackgroundArea().getWidth() >= 42) {
         ImmutableRect2i contentsArea = this.contents.getBackgroundArea();
         ImmutableRect2i bookmarkButtonArea = insetDisplayArea.matchWidthAndX(contentsArea).keepBottom(20).keepLeft(20);
         this.bookmarkButton.updateBounds(bookmarkButtonArea);
         ImmutableRect2i historyButtonArea = bookmarkButtonArea.moveRight(22);
         this.historyButton.updateBounds(historyButtonArea);
      } else {
         ImmutableRect2i bookmarkButtonArea = insetDisplayArea.keepBottom(20).keepLeft(20);
         this.bookmarkButton.updateBounds(bookmarkButtonArea);
         ImmutableRect2i historyButtonArea = bookmarkButtonArea.moveRight(22);
         this.historyButton.updateBounds(historyButtonArea);
      }
   }

   private static ImmutableRect2i cropBottomTo(ImmutableRect2i area, int bottomY) {
      int cropAmount = getBottom(area) - bottomY;
      return cropAmount <= 0 ? area : area.cropBottom(cropAmount);
   }

   private static int getBottom(ImmutableRect2i area) {
      return area.y() + area.height();
   }

   public void drawScreen(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
      this.updateScreenPropertiesIfDirty();
      this.drawBackground(guiGraphics);
      this.drawForeground(minecraft, guiGraphics, mouseX, mouseY, partialTicks);
   }

   public void drawBackground(GuiGraphicsExtractor guiGraphics) {
      this.updateScreenPropertiesIfDirty();
      boolean contentsDisplayed = this.isListDisplayed();
      List<IngredientGridBackgroundRenderer.Panel> backgroundPanels = new ArrayList<>(2);
      if (contentsDisplayed && this.contents.isBackgroundEnabled()) {
         backgroundPanels.add(new IngredientGridBackgroundRenderer.Panel(this.contents.getBackgroundArea(), this.contents.getSlotBackgroundArea()));
      }

      boolean lookupHistoryDisplayed = this.guiPropertiesCache.hasValidScreen()
         && this.toggleState.isOverlayEnabled()
         && this.lookupHistoryOverlay.isListDisplayed();
      if (lookupHistoryDisplayed && this.lookupHistoryOverlay.isBackgroundEnabled()) {
         backgroundPanels.add(
            new IngredientGridBackgroundRenderer.Panel(this.lookupHistoryOverlay.getBackgroundArea(), this.lookupHistoryOverlay.getSlotBackgroundArea())
         );
      }

      this.backgroundRenderer.draw(guiGraphics, backgroundPanels, this.guiPropertiesCache.getGuiExclusionAreas());
   }

   public void drawForeground(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
      this.updateScreenPropertiesIfDirty();
      if (this.isListDisplayed()) {
         this.bookmarkDragManager.updateDrag(mouseX, mouseY);
         this.drawPageFlipEdgeHighlights(guiGraphics, mouseX, mouseY);
         this.contents.drawForeground(minecraft, guiGraphics, mouseX, mouseY, partialTicks);
      }

      if (this.guiPropertiesCache.hasValidScreen() && this.toggleState.isOverlayEnabled()) {
         this.lookupHistoryOverlay.draw(minecraft, guiGraphics, mouseX, mouseY, partialTicks);
      }

      if (this.guiPropertiesCache.hasValidScreen()) {
         this.bookmarkButton.draw(guiGraphics, mouseX, mouseY, partialTicks);
         this.historyButton.draw(guiGraphics, mouseX, mouseY, partialTicks);
      }
   }

   private void drawPageFlipEdgeHighlights(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      if (this.bookmarkDragManager.isDragging() && this.canFlipPage()) {
         PageFlipHover.Direction hoveredDirection = this.getHoveredPageEdge(mouseX, mouseY);
         drawPageFlipEdgeHighlight(guiGraphics, this.getNextPageEdgeArea(), hoveredDirection == PageFlipHover.Direction.NEXT);
         drawPageFlipEdgeHighlight(guiGraphics, this.getBackPageEdgeArea(), hoveredDirection == PageFlipHover.Direction.PREVIOUS);
      }
   }

   private static void drawPageFlipEdgeHighlight(GuiGraphicsExtractor guiGraphics, ImmutableRect2i area, boolean hovered) {
      JeiGuiColors.GuiColor color;
      if (hovered) {
         color = JeiGuiColors.GuiColor.BOOKMARK_DRAG_PAGE_FLIP_HIGHLIGHT;
      } else {
         color = JeiGuiColors.GuiColor.BOOKMARK_DRAG_PAGE_FLIP_HINT;
      }

      guiGraphics.fill(area.getX(), area.getY(), area.getX() + area.getWidth(), area.getY() + area.getHeight(), JeiGuiColors.getColor(color));
   }

   public InputArea createTooltipInputArea() {
      return this.previewTooltipController.createInputArea();
   }

   Stream<BookmarkOverlay.PreviewSource> getPreviewSourcesUnderMouse(double mouseX, double mouseY) {
      Stream<BookmarkOverlay.PreviewSource> bookmarkSources = this.contents
         .getIngredientUnderMouse(mouseX, mouseY)
         .map(ingredient -> new BookmarkOverlay.PreviewSource((IClickableIngredientInternal<?>)ingredient, this.bookmarkList, this::isListDisplayed));
      IIngredientGridSource lookupHistory = this.lookupHistoryOverlay.getLookupHistory();
      Stream<BookmarkOverlay.PreviewSource> lookupHistorySources = this.lookupHistoryOverlay
         .getIngredientUnderMouse(mouseX, mouseY)
         .map(
            ingredient -> new BookmarkOverlay.PreviewSource(
               (IClickableIngredientInternal<?>)ingredient, lookupHistory, this.lookupHistoryOverlay::isListDisplayed
            )
         );
      return Stream.concat(bookmarkSources, lookupHistorySources);
   }

   public void drawTooltips(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      this.updateScreenPropertiesIfDirty();
      if (!this.bookmarkDragManager.drawDraggedItem(guiGraphics, mouseX, mouseY)) {
         if (this.isListDisplayed() && !this.previewTooltipController.isVisible()) {
            this.contents.drawTooltips(minecraft, guiGraphics, mouseX, mouseY);
         }

         if (this.guiPropertiesCache.hasValidScreen() && this.toggleState.isOverlayEnabled()) {
            this.lookupHistoryOverlay.drawTooltips(minecraft, guiGraphics, mouseX, mouseY);
         }
      }

      if (this.guiPropertiesCache.hasValidScreen()) {
         this.bookmarkButton.drawTooltips(guiGraphics, mouseX, mouseY);
         this.historyButton.drawTooltips(guiGraphics, mouseX, mouseY);
      }
   }

   public void tick() {
      this.bookmarkButton.tick();
      this.historyButton.tick();
      if (this.isListDisplayed()) {
         this.contents.tick();
      }

      if (this.guiPropertiesCache.hasValidScreen() && this.toggleState.isOverlayEnabled()) {
         this.lookupHistoryOverlay.tick();
      }
   }

   @Override
   public Stream<IClickableIngredientInternal<?>> getIngredientUnderMouse(double mouseX, double mouseY) {
      this.updateScreenPropertiesIfDirty();
      if (this.isListDisplayed()) {
         return Stream.concat(this.contents.getIngredientUnderMouse(mouseX, mouseY), this.lookupHistoryOverlay.getIngredientUnderMouse(mouseX, mouseY));
      } else {
         return this.lookupHistoryOverlay.isListDisplayed() ? this.lookupHistoryOverlay.getIngredientUnderMouse(mouseX, mouseY) : Stream.empty();
      }
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      this.updateScreenPropertiesIfDirty();
      if (!this.guiPropertiesCache.hasValidScreen()) {
         return false;
      } else if (this.bookmarkButton.isMouseOver(mouseX, mouseY) || this.historyButton.isMouseOver(mouseX, mouseY)) {
         return true;
      } else {
         return this.isListDisplayed() && this.contents.isMouseOver(mouseX, mouseY)
            ? true
            : this.toggleState.isOverlayEnabled() && this.lookupHistoryOverlay.isMouseOver(mouseX, mouseY);
      }
   }

   @Override
   public Stream<IDraggableIngredientInternal<?>> getDraggableIngredientUnderMouse(double mouseX, double mouseY) {
      this.updateScreenPropertiesIfDirty();
      if (this.isListDisplayed()) {
         return Stream.concat(
            this.contents.getDraggableIngredientUnderMouse(mouseX, mouseY), this.lookupHistoryOverlay.getDraggableIngredientUnderMouse(mouseX, mouseY)
         );
      } else {
         return this.lookupHistoryOverlay.isListDisplayed() ? this.lookupHistoryOverlay.getDraggableIngredientUnderMouse(mouseX, mouseY) : Stream.empty();
      }
   }

   @Override
   public Optional<ITypedIngredient<?>> getIngredientUnderMouse() {
      double mouseX = MouseUtil.getX();
      double mouseY = MouseUtil.getY();
      return this.getIngredientUnderMouse(mouseX, mouseY).map(IClickableIngredientInternal::getTypedIngredient).findFirst();
   }

   @Override
   public <T> @Nullable T getIngredientUnderMouse(IIngredientType<T> ingredientType) {
      double mouseX = MouseUtil.getX();
      double mouseY = MouseUtil.getY();
      return this.getIngredientUnderMouse(mouseX, mouseY)
         .map(IClickableIngredientInternal::getTypedIngredient)
         .map(i -> i.getIngredient(ingredientType))
         .flatMap(Optional::stream)
         .findFirst()
         .orElse(null);
   }

   public InputArea createInputArea(IInternalKeyMappings keys) {
      InputCommands commands = new InputCommands();
      this.registerInputCommands(commands, keys);
      return InputArea.builder("Bookmarks", this)
         .blockUnhandledMouseInput()
         .controls(this.createInputHandler())
         .commands(commands)
         .dragSources(this.createDragSources())
         .build();
   }

   private void registerInputCommands(InputCommands commands, IInternalKeyMappings keys) {
      this.contents.registerInputCommands(commands, keys, this::isListDisplayed);
      this.lookupHistoryOverlay.registerInputCommands(commands, keys, this::isHistoryDisplayed);
   }

   private boolean isHistoryDisplayed() {
      this.updateScreenPropertiesIfDirty();
      return this.guiPropertiesCache.hasValidScreen() && this.toggleState.isOverlayEnabled() && this.lookupHistoryOverlay.isListDisplayed();
   }

   private IInputTarget createInputHandler() {
      return new InputGroup(
         "BookmarkOverlay",
         new InputGroup.Child(this::isHistoryDisplayed, this.lookupHistoryOverlay.getResizeInputHandler()),
         new InputGroup.Child(this::isListDisplayed, this.contents.getResizeInputHandler()),
         new InputGroup.Child(this::isListDisplayed, this.contents.createDeleteItemInputHandler()),
         new InputGroup.Child(this::isListDisplayed, this.contents.createInputHandler()),
         new InputGroup.Child(() -> true, this.bookmarkButton.createInputHandler()),
         new InputGroup.Child(() -> true, this.historyButton.createInputHandler()),
         new InputGroup.Child(this::isHistoryDisplayed, this.lookupHistoryOverlay.createInputHandler())
      );
   }

   public boolean hasBookmarkDrag() {
      return this.bookmarkDragManager.hasDrag();
   }

   private List<DragSource> createDragSources() {
      return List.of(
         new DragSource(this::isListDisplayed, this.contents::beginDrag),
         new DragSource(this::isHistoryDisplayed, this.lookupHistoryOverlay::beginDrag),
         new DragSource(this::isListDisplayed, this.bookmarkDragManager::beginDrag)
      );
   }

   public void drawOnForeground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      this.updateScreenPropertiesIfDirty();
      if (this.isListDisplayed()) {
         this.contents.drawOnForeground(guiGraphics, mouseX, mouseY);
      }

      this.lookupHistoryOverlay.drawOnForeground(guiGraphics, mouseX, mouseY);
   }

   public List<BookmarkDragTarget> createBookmarkDragTargets(IBookmark draggedBookmark) {
      this.updateScreenPropertiesIfDirty();
      List<IElement<?>> elements = this.bookmarkList.getElements();
      List<BookmarkDragTarget> targets = BookmarkDragTarget.createSlotTargets(this.contents.getAllSlots(), elements, draggedBookmark);
      List<IElement<?>> pageElements = this.contents.getPageElements();
      if (pageElements.isEmpty()) {
         return targets;
      }

      int firstIndex = elements.indexOf(pageElements.getFirst());
      int lastIndex = elements.indexOf(pageElements.getLast());
      if (this.canFlipPage()) {
         targets.add(new BookmarkDragTarget(this.contents.getNextPageButtonArea(), (lastIndex + 1) % elements.size()));
         targets.add(new BookmarkDragTarget(this.contents.getBackButtonArea(), Math.floorMod(firstIndex - 1, elements.size())));
      }

      targets.add(new BookmarkDragTarget(this.contents.getSlotBackgroundArea(), lastIndex));
      return targets;
   }

   public void moveBookmark(IBookmark bookmark, int index) {
      this.bookmarkList.moveBookmark(bookmark, index);
      this.contents.setPageAnchorElement(bookmark.getElement());
   }

   public IPaged getPageDelegate() {
      return this.contents.getPageDelegate();
   }

   public void setPageButtonsForcePressed(boolean nextButton, boolean backButton) {
      this.contents.setPageButtonsForcePressed(nextButton, backButton);
   }

   private ImmutableRect2i getNextPageEdgeArea() {
      return this.contents.getSlotBackgroundArea().keepRight(IngredientGridLayout.INGREDIENT_WIDTH / 2);
   }

   private ImmutableRect2i getBackPageEdgeArea() {
      return this.contents.getSlotBackgroundArea().keepLeft(IngredientGridLayout.INGREDIENT_WIDTH / 2);
   }

   PageFlipHover.@Nullable Direction getHoveredPageEdge(double mouseX, double mouseY) {
      if (!this.canFlipPage()) {
         return null;
      } else if (MathUtil.contains(this.getNextPageEdgeArea(), mouseX, mouseY)) {
         return PageFlipHover.Direction.NEXT;
      } else {
         return MathUtil.contains(this.getBackPageEdgeArea(), mouseX, mouseY) ? PageFlipHover.Direction.PREVIOUS : null;
      }
   }

   private boolean canFlipPage() {
      return !((IngredientGridNavigationMode)this.bookmarkListConfig.navigationMode().get()).usesScrollbar() && this.getPageDelegate().getPageCount() > 1;
   }

   void scrollDuringDrag(BookmarkDragScroll dragScroll, double mouseX, double mouseY) {
      double pixels = dragScroll.update(
         this.contents.getSlotBackgroundArea(),
         ((IngredientGridNavigationMode)this.bookmarkListConfig.navigationMode().get()).usesScrollbar(),
         (Boolean)this.clientConfig.smoothScrollingEnabled().get(),
         mouseX,
         mouseY
      );
      if (pixels != 0.0) {
         this.contents.scrollByPixels(pixels);
      }
   }

   public boolean isBookmarkElementUnderMouse(IElement<?> element, double mouseX, double mouseY) {
      return this.isListDisplayed()
         && element.isVisible()
         && this.bookmarkList.containsElement(element)
         && this.contents.getIngredientUnderMouse(mouseX, mouseY).anyMatch(ingredient -> ingredient.getElement() == element);
   }

   record PreviewSource(IClickableIngredientInternal<?> ingredient, IIngredientGridSource owner, BooleanSupplier ownerDisplayed) {
      boolean isPresentAndVisible() {
         IElement<?> element = this.ingredient.getElement();
         return this.ownerDisplayed.getAsBoolean() && element.isVisible() && this.owner.containsElement(element);
      }
   }
}
