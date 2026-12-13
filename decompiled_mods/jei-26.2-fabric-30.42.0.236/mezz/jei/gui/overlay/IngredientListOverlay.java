package mezz.jei.gui.overlay;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientListOverlay;
import mezz.jei.api.runtime.IScreenHelper;
import mezz.jei.common.Internal;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.IClientToggleState;
import mezz.jei.common.config.IIngredientGridConfig;
import mezz.jei.common.gui.InventoryEffectRenderer;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.MouseUtil;
import mezz.jei.common.input.handlers.InputGroup;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.elements.IconButton;
import mezz.jei.gui.filter.IFilterTextSource;
import mezz.jei.gui.input.DragSource;
import mezz.jei.gui.input.GuiTextFieldFilter;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.input.IDraggableIngredientInternal;
import mezz.jei.gui.input.IRecipeFocusSource;
import mezz.jei.gui.input.InputArea;
import mezz.jei.gui.input.InputCommands;
import mezz.jei.gui.input.handlers.SearchInputLayer;
import mezz.jei.gui.overlay.bookmarks.history.LookupHistoryOverlay;
import mezz.jei.gui.overlay.ingredients.IIngredientGridSource;
import mezz.jei.gui.overlay.ingredients.IIngredientListOverlayContents;
import mezz.jei.gui.overlay.ingredients.IngredientGridBackgroundRenderer;
import mezz.jei.gui.search.ISearchCompletionProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;

public class IngredientListOverlay implements IIngredientListOverlay, IRecipeFocusSource {
   private final IconButton configButton;
   private final IIngredientListOverlayContents contents;
   private final LookupHistoryOverlay lookupHistoryOverlay;
   private final IClientToggleState toggleState;
   private final IClientConfig clientConfig;
   private final GuiPropertiesCache<Screen> guiPropertiesCache;
   private final IngredientGridBackgroundRenderer backgroundRenderer;
   private final GuiTextFieldFilter searchField;
   private final SearchInputLayer searchInputLayer;
   private final IngredientListOverlayController controller;
   private boolean screenPropertiesDirty;

   public IngredientListOverlay(
      IIngredientGridSource ingredientGridSource,
      IFilterTextSource filterTextSource,
      IScreenHelper screenHelper,
      IIngredientListOverlayContents contents,
      LookupHistoryOverlay lookupHistoryOverlay,
      IngredientGridBackgroundRenderer backgroundRenderer,
      IIngredientGridConfig ingredientGridConfig,
      IClientConfig clientConfig,
      IClientToggleState toggleState,
      IInternalKeyMappings keyBindings,
      ISearchCompletionProvider searchCompletionProvider
   ) {
      this.guiPropertiesCache = new GuiPropertiesCache<>(screen -> screenHelper.getGuiProperties(screen).orElse(null));
      this.contents = contents;
      this.lookupHistoryOverlay = lookupHistoryOverlay;
      this.backgroundRenderer = backgroundRenderer;
      this.toggleState = toggleState;
      this.clientConfig = clientConfig;
      this.searchField = new GuiTextFieldFilter(contents::isEmpty, clientConfig, searchCompletionProvider);
      this.searchInputLayer = new SearchInputLayer(this.searchField, this::isSearchDisplayed);
      this.configButton = new IconButton(new ConfigButtonController(this::isSearchDisplayed, toggleState, keyBindings));
      this.controller = IngredientListOverlayController.create(
         this.guiPropertiesCache,
         clientConfig,
         toggleState,
         keyBindings,
         filterTextSource,
         contents,
         contents,
         lookupHistoryOverlay,
         this.searchField,
         this.configButton::updateBounds
      );
      this.controller.init();
      this.searchField.setResponder(filterTextSource::setFilterText);
      ingredientGridSource.addSourceListChangedListener(this::markScreenPropertiesDirty);
      lookupHistoryOverlay.getLookupHistory().addSourceListChangedListener(this::markScreenPropertiesDirty);
      Internal.registerRuntimeListenerRemoval(clientConfig.searchBarPosition().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(clientConfig.lookupHistoryEnabled().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(clientConfig.maxLookupHistoryRows().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(clientConfig.maxLookupHistoryColumns().addListener(v -> this.markScreenPropertiesDirty()));
      Internal.registerRuntimeListenerRemoval(clientConfig.lookupHistoryDisplaySide().addListener(v -> this.markScreenPropertiesDirty()));
      this.addGridConfigListeners(ingredientGridConfig);
   }

   @Override
   public boolean isListDisplayed() {
      this.updateScreenPropertiesIfDirty();
      return this.controller.isListDisplayed();
   }

   public boolean shouldRenderCompactInventoryEffects(AbstractContainerScreen<?> screen) {
      this.updateScreenPropertiesIfDirty();
      return (Boolean)this.clientConfig.compactInventoryEffects().get()
         && InventoryEffectRenderer.getEffectAreas(screen, false).stream().anyMatch(this::intersects);
   }

   private boolean intersects(ImmutableRect2i area) {
      if (this.isListDisplayed() && this.contents.getBackgroundArea().intersects(area)) {
         return true;
      }

      if (this.isSearchDisplayed() && this.searchField.getArea().intersects(area)) {
         return true;
      }

      if (this.controller.hasValidScreen()) {
         if (this.configButton.isVisible() && this.configButton.getArea().intersects(area)) {
            return true;
         }

         if (this.toggleState.isOverlayEnabled() && this.lookupHistoryOverlay.isListDisplayed()) {
            return this.lookupHistoryOverlay.getBackgroundArea().intersects(area);
         }
      }

      return false;
   }

   private boolean isSearchDisplayed() {
      this.updateScreenPropertiesIfDirty();
      return this.controller.isSearchDisplayed();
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
      return this.controller.getScreenPropertiesUpdater();
   }

   public SearchInputLayer getSearchInputLayer() {
      return this.searchInputLayer;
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
      if (this.isSearchDisplayed()) {
         this.searchField.extractBackgroundRenderState(guiGraphics);
      }

      if (contentsDisplayed && this.contents.isBackgroundEnabled()) {
         backgroundPanels.add(new IngredientGridBackgroundRenderer.Panel(this.contents.getBackgroundArea(), this.contents.getSlotBackgroundArea()));
      }

      boolean lookupHistoryDisplayed = this.controller.hasValidScreen() && this.toggleState.isOverlayEnabled() && this.lookupHistoryOverlay.isListDisplayed();
      if (lookupHistoryDisplayed && this.lookupHistoryOverlay.isBackgroundEnabled()) {
         backgroundPanels.add(
            new IngredientGridBackgroundRenderer.Panel(this.lookupHistoryOverlay.getBackgroundArea(), this.lookupHistoryOverlay.getSlotBackgroundArea())
         );
      }

      this.backgroundRenderer.draw(guiGraphics, backgroundPanels, this.guiPropertiesCache.getGuiExclusionAreas());
   }

   public void drawForeground(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
      if (this.isListDisplayed()) {
         this.contents.drawForeground(minecraft, guiGraphics, mouseX, mouseY, partialTicks);
      }

      if (this.isSearchDisplayed()) {
         this.searchField.extractForegroundRenderState(guiGraphics, mouseX, mouseY, partialTicks);
      }

      if (this.controller.hasValidScreen()) {
         this.configButton.draw(guiGraphics, mouseX, mouseY, partialTicks);
      }

      if (this.controller.hasValidScreen() && this.toggleState.isOverlayEnabled()) {
         this.lookupHistoryOverlay.draw(minecraft, guiGraphics, mouseX, mouseY, partialTicks);
      }
   }

   public void drawTooltips(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      this.updateScreenPropertiesIfDirty();
      if (this.isListDisplayed()) {
         this.contents.drawTooltips(minecraft, guiGraphics, mouseX, mouseY);
      }

      if (this.controller.hasValidScreen()) {
         this.configButton.drawTooltips(guiGraphics, mouseX, mouseY);
      }

      if (this.controller.hasValidScreen() && this.toggleState.isOverlayEnabled()) {
         this.lookupHistoryOverlay.drawTooltips(minecraft, guiGraphics, mouseX, mouseY);
      }
   }

   public void drawOnForeground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      this.updateScreenPropertiesIfDirty();
      if (this.isListDisplayed()) {
         this.contents.drawOnForeground(guiGraphics, mouseX, mouseY);
      }

      this.lookupHistoryOverlay.drawOnForeground(guiGraphics, mouseX, mouseY);
   }

   public void tick() {
      this.configButton.tick();
      if (this.isListDisplayed()) {
         this.contents.tick();
      }

      if (this.controller.hasValidScreen() && this.toggleState.isOverlayEnabled()) {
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
      if (!this.controller.hasValidScreen()) {
         return false;
      } else if (this.configButton.isMouseOver(mouseX, mouseY)) {
         return true;
      } else if (this.isListDisplayed() && this.contents.isMouseOver(mouseX, mouseY)) {
         return true;
      } else {
         return this.isSearchDisplayed() && this.searchField.isMouseOver(mouseX, mouseY)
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

   public InputArea createInputArea(IInternalKeyMappings keys) {
      InputCommands commands = new InputCommands();
      this.registerInputCommands(commands, keys);
      return InputArea.builder("Ingredients", this)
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
      return this.controller.hasValidScreen() && this.toggleState.isOverlayEnabled() && this.lookupHistoryOverlay.isListDisplayed();
   }

   private IInputTarget createInputHandler() {
      return new InputGroup(
         "IngredientListOverlay",
         new InputGroup.Child(this::isHistoryDisplayed, this.lookupHistoryOverlay.getResizeInputHandler()),
         new InputGroup.Child(this::isListDisplayed, this.contents.getResizeInputHandler()),
         new InputGroup.Child(this::isListDisplayed, this.contents.createDeleteItemInputHandler()),
         new InputGroup.Child(this.controller::hasValidScreen, this.configButton.createInputHandler()),
         new InputGroup.Child(this::isListDisplayed, this.contents.createInputHandler()),
         new InputGroup.Child(this::isHistoryDisplayed, this.lookupHistoryOverlay.createInputHandler())
      );
   }

   private List<DragSource> createDragSources() {
      return List.of(
         new DragSource(this::isListDisplayed, this.contents::beginDrag), new DragSource(this::isHistoryDisplayed, this.lookupHistoryOverlay::beginDrag)
      );
   }

   @Override
   public boolean hasKeyboardFocus() {
      return this.isSearchDisplayed() && this.searchField.isFocused();
   }

   @Override
   public Optional<ITypedIngredient<?>> getIngredientUnderMouse() {
      if (this.isListDisplayed()) {
         double mouseX = MouseUtil.getX();
         double mouseY = MouseUtil.getY();
         return this.contents.getIngredientUnderMouse(mouseX, mouseY).map(IClickableIngredientInternal::getTypedIngredient).findFirst();
      } else {
         return Optional.empty();
      }
   }

   @Override
   public <T> @Nullable T getIngredientUnderMouse(IIngredientType<T> ingredientType) {
      if (this.isListDisplayed()) {
         double mouseX = MouseUtil.getX();
         double mouseY = MouseUtil.getY();
         return this.contents
            .getIngredientUnderMouse(mouseX, mouseY)
            .map(IClickableIngredientInternal::getTypedIngredient)
            .map(i -> i.getIngredient(ingredientType))
            .flatMap(Optional::stream)
            .findFirst()
            .orElse(null);
      } else {
         return null;
      }
   }

   @Override
   public <T> List<T> getVisibleIngredients(IIngredientType<T> ingredientType) {
      this.updateScreenPropertiesIfDirty();
      return this.isListDisplayed() ? this.contents.getVisibleIngredients(ingredientType).toList() : Collections.emptyList();
   }
}
