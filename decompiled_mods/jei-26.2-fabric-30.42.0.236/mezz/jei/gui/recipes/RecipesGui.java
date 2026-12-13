package mezz.jei.gui.recipes;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.buttons.IButtonState;
import mezz.jei.api.gui.buttons.IIconButtonController;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.handlers.IGuiProperties;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.gui.inputs.RecipeSlotUnderMouse;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IRecipesGui;
import mezz.jei.common.Internal;
import mezz.jei.common.config.DebugConfig;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.SearchBarPosition;
import mezz.jei.common.gui.GuiProperties;
import mezz.jei.common.gui.JeiGuiColors;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.common.gui.elements.ScalableDrawable;
import mezz.jei.common.gui.textures.Textures;
import mezz.jei.common.input.IGuiInputLayer;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.MouseUtil;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.handlers.InputGroup;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.InputAction;
import mezz.jei.common.input.interaction.MouseDrag;
import mezz.jei.common.transfer.RecipeTransferService;
import mezz.jei.common.util.ErrorUtil;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.ImmutableSize2i;
import mezz.jei.common.util.MathUtil;
import mezz.jei.common.util.StringUtil;
import mezz.jei.gui.bookmarks.BookmarkFactory;
import mezz.jei.gui.bookmarks.BookmarkList;
import mezz.jei.gui.elements.IconButton;
import mezz.jei.gui.elements.ResizeDrag;
import mezz.jei.gui.elements.ResizeHandle;
import mezz.jei.gui.elements.ScrollbarWidget;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.input.IDraggableIngredientInternal;
import mezz.jei.gui.input.IRecipeFocusSource;
import mezz.jei.gui.input.InputArea;
import mezz.jei.gui.input.InputCommands;
import mezz.jei.gui.overlay.bookmarks.history.LookupHistory;
import mezz.jei.gui.recipes.lookups.IFocusedRecipes;
import mezz.jei.gui.recipes.lookups.StaticFocusedRecipes;
import mezz.jei.gui.util.FocusUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

public class RecipesGui extends Screen implements IRecipesGui, IRecipeFocusSource {
   private static final int borderPadding = 6;
   private static final int navBarPadding = 2;
   private static final int titleInnerPadding = 14;
   private static final int smallButtonWidth = 13;
   private static final int smallButtonHeight = 13;
   private static final int minGuiWidth = 198;
   private final RecipesGui.ResizeInputHandler resizeInputHandler = new RecipesGui.ResizeInputHandler(this);
   private @Nullable ResizeDrag resizeDrag;
   private final IInternalKeyMappings keyBindings;
   private final BookmarkList bookmarks;
   private final IFocusFactory focusFactory;
   private int headerHeight;
   private final IRecipeGuiLogic logic;
   private final RecipeGuiLayouts layouts;
   private final ScrollbarWidget scrollbar;
   private String pageString = "1/1";
   private final ScalableDrawable background;
   private final CraftingStations craftingStations;
   private final RecipeGuiTabs recipeGuiTabs;
   private final RecipeOptionButtons optionButtons;
   private final IInputTarget inputHandler;
   private final IconButton nextRecipeCategory;
   private final IconButton previousRecipeCategory;
   private final IconButton nextPage;
   private final IconButton previousPage;
   private final InteractiveIngredientTooltipController interactiveIngredientTooltipController;
   private @Nullable Screen parentScreen;
   private ImmutableRect2i idealArea = ImmutableRect2i.EMPTY;
   private ImmutableRect2i area = ImmutableRect2i.EMPTY;
   private RecipeCategoryTitle recipeCategoryTitle = new RecipeCategoryTitle();
   private boolean init = false;

   public RecipesGui(
      IRecipeManager recipeManager,
      IIngredientManager ingredientManager,
      RecipeTransferService recipeTransferService,
      IInternalKeyMappings keyBindings,
      IFocusFactory focusFactory,
      BookmarkList bookmarks,
      LookupHistory lookupHistory,
      IGuiHelper guiHelper,
      BookmarkFactory bookmarkFactory,
      FocusUtil focusUtil
   ) {
      super(Component.literal("Recipes"));
      this.bookmarks = bookmarks;
      this.keyBindings = keyBindings;
      this.logic = new RecipeGuiLogic(recipeManager, ingredientManager, lookupHistory, recipeTransferService, this::updateLayout, focusFactory, bookmarkFactory);
      this.scrollbar = new ScrollbarWidget(this.logic);
      this.craftingStations = new CraftingStations(guiHelper);
      this.recipeGuiTabs = new RecipeGuiTabs(this.logic, recipeManager, guiHelper);
      this.optionButtons = new RecipeOptionButtons(this.logic::goToFirstPage);
      this.focusFactory = focusFactory;
      RecipeSlotClickTargetFactory clickTargetFactory = new RecipeSlotClickTargetFactory(recipeManager, keyBindings.getPauseRecipeCycling()::isDown);
      this.layouts = new RecipeGuiLayouts(clickTargetFactory);
      this.interactiveIngredientTooltipController = new InteractiveIngredientTooltipController(
         this, focusUtil, guiHelper, ingredientManager, clickTargetFactory
      );
      IClientConfig clientConfig = Internal.getClientConfigs().getClientConfig();
      Internal.registerRuntimeListenerRemoval(clientConfig.searchBarPosition().addListener(v -> this.reopenIfOpen()));
      Internal.registerRuntimeListenerRemoval(clientConfig.maxRecipeGuiHeight().addListener(v -> this.reopenIfOpen()));
      Internal.registerRuntimeListenerRemoval(clientConfig.recipeGuiWidth().addListener(v -> this.reopenIfOpen()));
      Internal.registerRuntimeListenerRemoval(clientConfig.recipeGuiNavigationMode().addListener(v -> this.reopenIfOpen()));
      Internal.registerRuntimeListenerRemoval(clientConfig.maxRecipeGuiColumns().addListener(v -> this.reopenIfOpen()));
      Internal.registerRuntimeListenerRemoval(clientConfig.guiResizeEnabled().addListener(v -> this.resizeInputHandler.resetInput()));
      Textures textures = Internal.getTextures();
      final IDrawableStatic arrowNext = textures.getArrowNext();
      final IDrawableStatic arrowPrevious = textures.getArrowPrevious();
      ImmutableRect2i buttonSize = new ImmutableRect2i(0, 0, 13, 13);
      this.nextRecipeCategory = new IconButton(new IIconButtonController() {
         @Override
         public boolean onPress(IJeiUserInput input) {
            return input.isSimulate() || RecipesGui.this.logic.nextRecipeCategory();
         }

         @Override
         public void initState(IButtonState state) {
            state.setIcon(arrowNext);
            this.updateState(state);
         }

         @Override
         public void updateState(IButtonState state) {
            state.setActive(RecipesGui.this.logic.hasMultipleCategories());
         }
      }, buttonSize);
      this.previousRecipeCategory = new IconButton(new IIconButtonController() {
         @Override
         public boolean onPress(IJeiUserInput input) {
            return input.isSimulate() || RecipesGui.this.logic.previousRecipeCategory();
         }

         @Override
         public void initState(IButtonState state) {
            state.setIcon(arrowPrevious);
            this.updateState(state);
         }

         @Override
         public void updateState(IButtonState state) {
            state.setActive(RecipesGui.this.logic.hasMultipleCategories());
         }
      }, buttonSize);
      this.nextPage = new IconButton(new IIconButtonController() {
         @Override
         public boolean onPress(IJeiUserInput input) {
            return input.isSimulate() || RecipesGui.this.logic.nextPage();
         }

         @Override
         public void initState(IButtonState state) {
            state.setIcon(arrowNext);
            this.updateState(state);
         }

         @Override
         public void updateState(IButtonState state) {
            state.setVisible(!RecipesGui.this.logic.isScrolling());
            state.setActive(!RecipesGui.this.logic.isScrolling() && RecipesGui.this.logic.hasMultiplePages());
         }
      }, buttonSize);
      this.previousPage = new IconButton(new IIconButtonController() {
         @Override
         public boolean onPress(IJeiUserInput input) {
            return input.isSimulate() || RecipesGui.this.logic.previousPage();
         }

         @Override
         public void initState(IButtonState state) {
            state.setIcon(arrowPrevious);
            this.updateState(state);
         }

         @Override
         public void updateState(IButtonState state) {
            state.setVisible(!RecipesGui.this.logic.isScrolling());
            state.setActive(!RecipesGui.this.logic.isScrolling() && RecipesGui.this.logic.hasMultiplePages());
         }
      }, buttonSize);
      this.background = textures.getRecipeGuiBackground();
      this.inputHandler = new InputGroup(
         "RecipesGui",
         new RecipesGui.RecipeCategoryScrollInputHandler(this),
         this.resizeInputHandler,
         this.scrollbar,
         this.layouts,
         new RecipesGui.RecipeNavigationInputHandler(this),
         this.optionButtons.createInputHandler(),
         this.recipeGuiTabs,
         this.nextRecipeCategory.createInputHandler(),
         this.previousRecipeCategory.createInputHandler(),
         this.nextPage.createInputHandler(),
         this.previousPage.createInputHandler()
      );
   }

   public RecipeGuiLayouts getRecipeLayouts() {
      return this.layouts;
   }

   public ImmutableRect2i getArea() {
      return this.area;
   }

   public int getLeftSideExtraWidth() {
      return this.craftingStations.isEmpty() ? this.optionButtons.getWidth() : Math.max(this.craftingStations.getWidth(), this.optionButtons.getWidth());
   }

   public boolean isPauseScreen() {
      return false;
   }

   public boolean isInGameUi() {
      return true;
   }

   public void init() {
      super.init();
      this.resizeDrag = null;
      this.scrollbar.resetInput();
      this.updateSize();
   }

   private void updateSize() {
      IClientConfig clientConfig = Internal.getClientConfigs().getClientConfig();
      int maxWidth = Math.max(198, this.width - 2 * Math.max(6, this.getLeftSideExtraWidth()));
      int xSize = Math.clamp(((Integer)clientConfig.recipeGuiWidth().get()).intValue(), 198, maxWidth);
      RecipeGuiSizing.Size recipeGuiSize = RecipeGuiSizing.calculateInitialSize(
         this.height, ((SearchBarPosition)clientConfig.searchBarPosition().get()).isCentered(), (Integer)clientConfig.maxRecipeGuiHeight().get()
      );
      int ySize = recipeGuiSize.ySize();
      int extraSpace = recipeGuiSize.extraSpace();
      int guiLeft = (this.width - xSize) / 2;
      int guiTop = 45 + extraSpace / 2;
      this.idealArea = new ImmutableRect2i(guiLeft, guiTop, xSize, ySize);
      this.area = this.idealArea;
      this.updateNavigation();
      this.init = true;
      this.updateLayout();
   }

   private void updateNavigation() {
      int guiLeft = this.idealArea.x();
      int guiTop = this.idealArea.y();
      int xSize = this.idealArea.width();
      int rightButtonX = guiLeft + xSize - 6 - 13;
      int leftButtonX = guiLeft + 6;
      int titleHeight = 9 + 6;
      int recipeClassButtonTop = guiTop + titleHeight - 13 + 2;
      this.nextRecipeCategory.updateBounds(this.nextRecipeCategory.getArea().setPosition(rightButtonX, recipeClassButtonTop));
      this.previousRecipeCategory.updateBounds(this.previousRecipeCategory.getArea().setPosition(leftButtonX, recipeClassButtonTop));
      int pageButtonTop = recipeClassButtonTop + 13 + 2;
      this.nextPage.updateBounds(this.nextPage.getArea().setPosition(rightButtonX, pageButtonTop));
      this.previousPage.updateBounds(this.previousPage.getArea().setPosition(leftButtonX, pageButtonTop));
      int headerBottom = pageButtonTop;
      if (this.logic.isScrolling()) {
         headerBottom = recipeClassButtonTop;
      }

      this.headerHeight = headerBottom + 13 - guiTop;
   }

   public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      super.extractBackground(graphics, mouseX, mouseY, a);
      this.background.draw(graphics, this.area);
   }

   public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
      ResizeHandle resizeHandle = this.getResizeHandle(mouseX, mouseY);
      if (this.resizeDrag != null) {
         resizeHandle = this.resizeDrag.handle();
      }

      resizeHandle.requestCursor(guiGraphics);
      guiGraphics.fill(
         this.previousRecipeCategory.getX() + this.previousRecipeCategory.getWidth(),
         this.previousRecipeCategory.getY(),
         this.nextRecipeCategory.getX(),
         this.nextRecipeCategory.getY() + this.nextRecipeCategory.getHeight(),
         JeiGuiColors.getColor(JeiGuiColors.GuiColor.PAGE_NAVIGATION_BACKGROUND)
      );
      if (!this.logic.isScrolling()) {
         guiGraphics.fill(
            this.previousPage.getX() + this.previousPage.getWidth(),
            this.previousPage.getY(),
            this.nextPage.getX(),
            this.nextPage.getY() + this.nextPage.getHeight(),
            JeiGuiColors.getColor(JeiGuiColors.GuiColor.PAGE_NAVIGATION_BACKGROUND)
         );
      }

      this.recipeCategoryTitle.draw(guiGraphics, this.font);
      if (!this.logic.isScrolling()) {
         ImmutableRect2i pageArea = MathUtil.union(this.previousPage.getArea(), this.nextPage.getArea());
         StringUtil.drawCenteredStringWithShadow(
            guiGraphics, this.font, this.pageString, pageArea, JeiGuiColors.getColor(JeiGuiColors.GuiColor.PAGE_NAVIGATION_TEXT)
         );
      }

      this.nextRecipeCategory.draw(guiGraphics, mouseX, mouseY, partialTicks);
      this.previousRecipeCategory.draw(guiGraphics, mouseX, mouseY, partialTicks);
      if (!this.logic.isScrolling()) {
         this.nextPage.draw(guiGraphics, mouseX, mouseY, partialTicks);
         this.previousPage.draw(guiGraphics, mouseX, mouseY, partialTicks);
      }

      this.scrollbar.draw(guiGraphics, mouseX, mouseY);
      this.updateInteractiveIngredientTooltip(mouseX, mouseY);
      Optional<IRecipeLayoutDrawable<?>> hoveredRecipeLayout = this.layouts.draw(guiGraphics, mouseX, mouseY);
      this.optionButtons.draw(guiGraphics, mouseX, mouseY, partialTicks);
      Optional<IRecipeSlotDrawable> hoveredRecipeCatalyst = this.craftingStations.draw(guiGraphics, mouseX, mouseY);
      this.recipeGuiTabs.draw(this.minecraft, guiGraphics, mouseX, mouseY, partialTicks);
      if (!this.interactiveIngredientTooltipController.isVisible()) {
         this.layouts.drawTooltips(guiGraphics, mouseX, mouseY);
         this.optionButtons.drawTooltips(guiGraphics, mouseX, mouseY);
         hoveredRecipeLayout.ifPresent(l -> l.drawOverlays(guiGraphics, mouseX, mouseY));
         hoveredRecipeCatalyst.ifPresent(h -> h.drawTooltip(guiGraphics, mouseX, mouseY));
      }

      if (!this.interactiveIngredientTooltipController.isVisible() && this.recipeCategoryTitle.isMouseOver(mouseX, mouseY)) {
         JeiTooltip tooltip = new JeiTooltip();
         this.recipeCategoryTitle.getTooltip(tooltip);
         if (!this.logic.hasAllCategories()) {
            tooltip.addKeyUsageComponent("jei.tooltip.show.all.recipes.hotkey", this.keyBindings.getLeftClick());
         }

         tooltip.draw(guiGraphics, mouseX, mouseY);
      }

      if (DebugConfig.isDebugGuisEnabled()) {
         guiGraphics.fill(
            this.idealArea.getX(),
            this.idealArea.getY(),
            this.idealArea.getX() + this.idealArea.getWidth(),
            this.idealArea.getY() + this.idealArea.getHeight(),
            JeiGuiColors.getColor(JeiGuiColors.GuiColor.DEBUG_RECIPE_GUI_IDEAL_AREA)
         );
         guiGraphics.fill(
            this.area.getX(),
            this.area.getY(),
            this.area.getX() + this.area.getWidth(),
            this.area.getY() + this.area.getHeight(),
            JeiGuiColors.getColor(JeiGuiColors.GuiColor.DEBUG_RECIPE_GUI_AREA)
         );
         ImmutableRect2i recipeLayoutsArea = this.getRecipeLayoutsArea(this.area);
         guiGraphics.fill(
            recipeLayoutsArea.getX(),
            recipeLayoutsArea.getY(),
            recipeLayoutsArea.getX() + recipeLayoutsArea.getWidth(),
            recipeLayoutsArea.getY() + recipeLayoutsArea.getHeight(),
            JeiGuiColors.getColor(JeiGuiColors.GuiColor.DEBUG_RECIPE_LAYOUTS_AREA)
         );
      }
   }

   private static ImmutableRect2i calculateAreaToFitLayouts(ImmutableRect2i idealArea, int screenWidth, int recipeWidth) {
      if (recipeWidth == 0) {
         return idealArea;
      }

      int padding = 12;
      int width = idealArea.getWidth() - 12;
      width = Math.max(recipeWidth, width);
      int newWidth = width + 12;
      int newX = (screenWidth - newWidth) / 2;
      return new ImmutableRect2i(newX, idealArea.getY(), newWidth, idealArea.getHeight());
   }

   public void tick() {
      super.tick();
      this.layouts.tick();
      this.optionButtons.tick();
      this.logic.tick();
   }

   @Override
   public Stream<IClickableIngredientInternal<?>> getIngredientUnderMouse(double mouseX, double mouseY) {
      if (this.isOpen()) {
         return this.interactiveIngredientTooltipController.isMouseOver(mouseX, mouseY)
            ? this.interactiveIngredientTooltipController.getIngredientUnderMouse(mouseX, mouseY)
            : Stream.concat(this.craftingStations.getIngredientUnderMouse(mouseX, mouseY), this.layouts.getIngredientUnderMouse(mouseX, mouseY));
      } else {
         return Stream.empty();
      }
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return !this.isOpen()
         ? false
         : this.area.contains(mouseX, mouseY)
            || this.getResizeHandle(mouseX, mouseY).isPresent()
            || this.optionButtons.getArea().contains(mouseX, mouseY)
            || this.recipeGuiTabs.isMouseOver(mouseX, mouseY)
            || this.craftingStations.isMouseOver(mouseX, mouseY);
   }

   @Override
   public Stream<IDraggableIngredientInternal<?>> getDraggableIngredientUnderMouse(double mouseX, double mouseY) {
      return Stream.empty();
   }

   public void mouseMoved(double mouseX, double mouseY) {
      this.updateInteractiveIngredientTooltip(mouseX, mouseY);
      this.layouts.mouseMoved(mouseX, mouseY);
   }

   private void updateInteractiveIngredientTooltip(double mouseX, double mouseY) {
      if (!this.keyBindings.getPauseRecipeCycling().isDown()) {
         this.interactiveIngredientTooltipController.hide();
      } else {
         if (!this.interactiveIngredientTooltipController.isVisible()) {
            this.openInteractiveIngredientTooltip(mouseX, mouseY);
         }
      }
   }

   public InputArea createTooltipInputArea() {
      return this.interactiveIngredientTooltipController.createInputArea();
   }

   public IGuiInputLayer getForegroundInputLayer() {
      return this.interactiveIngredientTooltipController;
   }

   private ResizeHandle getResizeHandle(double mouseX, double mouseY) {
      return Internal.getClientConfigs().getClientConfig().guiResizeEnabled().get()
            && this.isOpen()
            && !this.recipeGuiTabs.isMouseOver(mouseX, mouseY)
            && !this.optionButtons.getArea().contains(mouseX, mouseY)
         ? ResizeHandle.at(this.area, mouseX, mouseY)
         : ResizeHandle.NONE;
   }

   public InputArea createInputArea(IInternalKeyMappings keys) {
      InputCommands commands = new InputCommands();
      this.registerInputCommands(commands, keys);
      return InputArea.builder("Recipes", this)
         .blockUnhandledMouseInput()
         .controls(this.inputHandler)
         .commands(commands)
         .apiDragHandler(this.layouts::handleApiMouseDragged)
         .build();
   }

   private void registerInputCommands(InputCommands commands, IInternalKeyMappings keys) {
      this.interactiveIngredientTooltipController.registerInputCommands(commands, keys);
      commands.add("Close Recipe Gui", keys.getCloseRecipeGui(), this::isOpen, this::onClose);
      commands.add(
         "Close inventory",
         input -> this.isOpen() && input.is(Minecraft.getInstance().options.keyInventory),
         (screen, input) -> Optional.of(InputAction.run(this::onClose))
      );
      commands.add("Recipe Back", keys.getRecipeBack(), this::isOpen, this::back);
      commands.add("Recipe Forward", keys.getRecipeForward(), this::isOpen, this::forward);
      commands.add("Next Category", keys.getNextCategory(), this::isOpen, this.logic::nextRecipeCategory);
      commands.add("Previous Category", keys.getPreviousCategory(), this::isOpen, this.logic::previousRecipeCategory);
      commands.add("Next Recipe Page", keys.getNextRecipePage(), this::isOpen, this.logic::nextPage);
      commands.add("Previous Recipe Page", keys.getPreviousRecipePage(), this::isOpen, this.logic::previousPage);
   }

   public boolean isOpen() {
      return this.minecraft.gui.screen() == this;
   }

   private void reopenIfOpen() {
      if (this.resizeDrag == null && this.isOpen() && this.minecraft != null) {
         Screen currentParentScreen = this.parentScreen;
         this.minecraft.gui.setScreen(currentParentScreen);
         this.parentScreen = currentParentScreen;
         this.open();
      }
   }

   private void open() {
      if (!this.isOpen()) {
         this.parentScreen = this.minecraft.gui.screen();
      }

      this.minecraft.gui.setScreen(this);
   }

   public void removed() {
      this.resizeInputHandler.resetInput();
      this.inputHandler.resetInput();
      this.interactiveIngredientTooltipController.hide();
      super.removed();
   }

   public void onClose() {
      this.resizeDrag = null;
      this.inputHandler.resetInput();
      if (this.isOpen()) {
         this.minecraft.gui.setScreen(this.parentScreen);
         this.parentScreen = null;
         this.logic.clearHistory();
      } else {
         super.onClose();
      }
   }

   @Override
   public void show(List<IFocus<?>> focuses) {
      IFocusGroup checkedFocuses = this.focusFactory.createFocusGroup(focuses);
      if (this.logic.showFocus(checkedFocuses)) {
         this.open();
      }
   }

   @Override
   public void showTypes(List<IRecipeType<?>> recipeTypes) {
      ErrorUtil.checkNotEmpty(recipeTypes, "recipeTypes");
      if (this.logic.showCategories(recipeTypes)) {
         this.open();
      }
   }

   @Override
   public <T> void showRecipes(IRecipeCategory<T> recipeCategory, List<T> recipes, List<IFocus<?>> focuses) {
      ErrorUtil.checkNotNull(recipeCategory, "recipeCategory");
      ErrorUtil.checkNotEmpty(recipes, "recipes");
      IFocusGroup checkedFocuses = this.focusFactory.createFocusGroup(focuses);
      IFocusedRecipes<T> focusedRecipes = new StaticFocusedRecipes<>(recipeCategory, recipes);
      if (this.logic.showRecipes(focusedRecipes, checkedFocuses)) {
         this.open();
      }
   }

   @Override
   public <T> Optional<T> getIngredientUnderMouse(IIngredientType<T> ingredientType) {
      double x = MouseUtil.getX();
      double y = MouseUtil.getY();
      return this.getIngredientUnderMouse(x, y)
         .map(IClickableIngredientInternal::getTypedIngredient)
         .flatMap(i -> i.getIngredient(ingredientType).stream())
         .findFirst();
   }

   public Optional<IRecipeLayoutWithButtons<?>> getRecipeLayoutUnderMouse(double mouseX, double mouseY) {
      return this.isOpen() && !this.interactiveIngredientTooltipController.isMouseOver(mouseX, mouseY)
         ? this.layouts.getRecipeLayoutUnderMouse(mouseX, mouseY)
         : Optional.empty();
   }

   public void back() {
      this.logic.back();
   }

   public void forward() {
      this.logic.forward();
   }

   private boolean openInteractiveIngredientTooltip(double mouseX, double mouseY) {
      Optional<RecipeSlotUnderMouse> craftingStation = this.craftingStations.getSlotUnderMouse(mouseX, mouseY);
      if (craftingStation.isPresent()) {
         RecipeSlotUnderMouse slotUnderMouse = craftingStation.get();
         return this.interactiveIngredientTooltipController.show(slotUnderMouse, slotUnderMouse::isMouseOver, mouseX, mouseY);
      } else {
         return this.getRecipeLayoutUnderMouse(mouseX, mouseY)
            .map(IRecipeLayoutWithButtons::getRecipeLayout)
            .flatMap(
               layout -> layout.getSlotUnderMouse(mouseX, mouseY)
                  .map(
                     slotUnderMousex -> this.interactiveIngredientTooltipController
                        .show(
                           slotUnderMousex,
                           (x, y) -> this.layouts.isInsideViewport(x, y)
                              && RecipeSlotClickTargetFactory.createMouseOverable(layout, slotUnderMousex).isMouseOver(x, y),
                           mouseX,
                           mouseY
                        )
                  )
            )
            .orElse(false);
      }
   }

   private void updateLayout() {
      if (this.init) {
         this.interactiveIngredientTooltipController.hide();
         ImmutableRect2i titleArea = MathUtil.union(this.previousRecipeCategory.getArea(), this.nextRecipeCategory.getArea())
            .cropLeft(this.previousRecipeCategory.getWidth() + 14)
            .cropRight(this.nextRecipeCategory.getWidth() + 14);
         IRecipeCategory<?> recipeCategory = this.logic.getSelectedRecipeCategory();
         this.recipeCategoryTitle = RecipeCategoryTitle.create(recipeCategory, this.font, titleArea);
         ImmutableRect2i recipeLayoutsArea = this.getRecipeLayoutsArea(this.idealArea);
         AbstractContainerMenu containerMenu = this.getParentContainerMenu();
         List<IRecipeLayoutWithButtons<?>> recipeLayoutsWithButtons = this.logic
            .getVisibleRecipeLayoutsWithButtons(recipeLayoutsArea.getSize(), containerMenu, this.bookmarks, this);
         RecipeGuiGrid grid = this.logic.getRecipeGuiGrid();
         this.layouts.setRecipeLayoutsWithButtons(recipeLayoutsWithButtons);
         this.layouts.tick();
         int scrollbarSpace = this.getScrollbarSpace();
         this.area = calculateAreaToFitLayouts(this.idealArea, this.width, this.layouts.getWidth() + scrollbarSpace);
         recipeLayoutsArea = this.getRecipeLayoutsArea(this.area);
         RecipeGuiScrollState scrollState = null;
         if (this.logic.isScrolling()) {
            scrollState = this.logic.getScrollState();
         }

         this.layouts.updateLayout(recipeLayoutsArea, grid, scrollState);
         ImmutableRect2i scrollbarArea = ImmutableRect2i.EMPTY;
         if (this.logic.isScrolling()) {
            scrollbarArea = new ImmutableRect2i(
               recipeLayoutsArea.x() + recipeLayoutsArea.width() + 2 + 1, recipeLayoutsArea.y(), 14, recipeLayoutsArea.height()
            );
         }

         this.scrollbar.updateBounds(scrollbarArea);
         this.nextRecipeCategory.tick();
         this.previousRecipeCategory.tick();
         this.nextPage.tick();
         this.previousPage.tick();
         this.pageString = this.logic.getPageString();
         this.optionButtons.updateLayout(this.area);
         ImmutableRect2i optionButtonsArea = this.optionButtons.getArea();
         List<Consumer<IIngredientAcceptor<?>>> craftingStations = this.logic.getCraftingStations().toList();
         this.craftingStations.updateLayout(craftingStations, this.area, optionButtonsArea);
         this.recipeGuiTabs.initLayout(this.idealArea);
      }
   }

   private int getScrollbarSpace() {
      return this.logic.isScrolling() ? 16 : 0;
   }

   private ImmutableRect2i getRecipeLayoutsArea(ImmutableRect2i area) {
      return new ImmutableRect2i(
         area.getX() + 6, area.getY() + this.headerHeight + 2, area.getWidth() - 12 - this.getScrollbarSpace(), area.getHeight() - (this.headerHeight + 6 + 2)
      );
   }

   public @Nullable AbstractContainerMenu getParentContainerMenu() {
      AbstractContainerScreen<?> containerScreen = this.getParentContainerScreen();
      return containerScreen == null ? null : containerScreen.getMenu();
   }

   public @Nullable AbstractContainerScreen<?> getParentContainerScreen() {
      Screen screen;
      if (this.parentScreen == null) {
         screen = Minecraft.getInstance().gui.screen();
      } else {
         screen = this.parentScreen;
      }

      return screen instanceof AbstractContainerScreen<?> containerScreen ? containerScreen : null;
   }

   @Override
   public Optional<Screen> getParentScreen() {
      return Optional.ofNullable(this.parentScreen);
   }

   public @Nullable IGuiProperties getProperties() {
      if (this.width > 0 && this.height > 0) {
         int extraWidth = this.getLeftSideExtraWidth();
         ImmutableRect2i recipeArea = this.getArea();
         int guiXSize = recipeArea.getWidth() + extraWidth;
         int guiYSize = recipeArea.getHeight();
         return guiXSize > 0 && guiYSize > 0
            ? new GuiProperties(
               (Class<? extends Screen>)this.getClass(), recipeArea.getX() - extraWidth, recipeArea.getY(), guiXSize, guiYSize, this.width, this.height
            )
            : null;
      } else {
         return null;
      }
   }

   private static final class RecipeCategoryScrollInputHandler implements IInputTarget {
      private final RecipesGui recipesGui;

      private RecipeCategoryScrollInputHandler(RecipesGui recipesGui) {
         this.recipesGui = recipesGui;
      }

      @Override
      public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keyBindings) {
         return Optional.empty();
      }

      @Override
      public boolean scroll(double mouseX, double mouseY, double scrollDeltaX, double scrollDeltaY) {
         if (this.recipesGui.isMouseOver(mouseX, mouseY) && Minecraft.getInstance().hasShiftDown()) {
            double scrollDelta = scrollDeltaY;
            if (scrollDelta == 0.0) {
               scrollDelta = scrollDeltaX;
            }

            if (scrollDelta < 0.0) {
               this.recipesGui.logic.nextRecipeCategory();
               return true;
            } else if (scrollDelta > 0.0) {
               this.recipesGui.logic.previousRecipeCategory();
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   private static final class RecipeNavigationInputHandler implements IInputTarget {
      private final RecipesGui recipesGui;

      private RecipeNavigationInputHandler(RecipesGui recipesGui) {
         this.recipesGui = recipesGui;
      }

      @Override
      public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keyBindings) {
         double mouseX = input.getMouseX();
         double mouseY = input.getMouseY();
         return this.recipesGui.isMouseOver(mouseX, mouseY)
               && this.recipesGui.recipeCategoryTitle.isMouseOver(mouseX, mouseY)
               && input.is(keyBindings.getLeftClick())
            ? Optional.of(InputAction.run(this.recipesGui.logic::showAllRecipes).within(this.recipesGui.recipeCategoryTitle::isMouseOver))
            : Optional.empty();
      }

      @Override
      public boolean scroll(double mouseX, double mouseY, double scrollDeltaX, double scrollDeltaY) {
         if (this.recipesGui.isMouseOver(mouseX, mouseY)) {
            if (this.recipesGui.logic.isScrolling() && scrollDeltaY != 0.0) {
               int scrollRate = (Integer)Internal.getClientConfigs().getClientConfig().smoothScrollRate().get();
               this.recipesGui.logic.scrollRecipes(-scrollDeltaY * scrollRate);
               return true;
            }

            if (scrollDeltaY < 0.0) {
               this.recipesGui.logic.nextPage();
               return true;
            }

            if (scrollDeltaY > 0.0) {
               this.recipesGui.logic.previousPage();
               return true;
            }
         }

         return false;
      }
   }

   private static final class ResizeInputHandler implements IInputTarget {
      private final RecipesGui recipesGui;
      private ImmutableSize2i initialPreferredSize = ImmutableSize2i.EMPTY;

      private ResizeInputHandler(RecipesGui recipesGui) {
         this.recipesGui = recipesGui;
      }

      @Override
      public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keyBindings) {
         if (this.recipesGui.isOpen()
            && (Boolean)Internal.getClientConfigs().getClientConfig().guiResizeEnabled().get()
            && input.is(keyBindings.getLeftClick())) {
            ResizeHandle handle = this.recipesGui.getResizeHandle(input.getMouseX(), input.getMouseY());
            if (!handle.isPresent()) {
               return Optional.empty();
            }

            this.recipesGui.resizeDrag = new ResizeDrag(handle, input.getMouseX(), input.getMouseY(), this.recipesGui.area.getSize());
            IClientConfig config = Internal.getClientConfigs().getClientConfig();
            this.initialPreferredSize = new ImmutableSize2i((Integer)config.recipeGuiWidth().get(), (Integer)config.maxRecipeGuiHeight().get());
            this.recipesGui.interactiveIngredientTooltipController.hide();
            return Optional.of(MouseDrag.forWidget(this::drag, this::resetInput));
         } else {
            return Optional.empty();
         }
      }

      private void drag(double mouseX, double mouseY, Key mouseKey, double dragX, double dragY) {
         ResizeDrag drag = this.recipesGui.resizeDrag;
         if (drag != null && mouseKey.getValue() == 0) {
            IClientConfig config = Internal.getClientConfigs().getClientConfig();
            int maxHeight = RecipeGuiSizing.calculateInitialSize(
                  this.recipesGui.height, ((SearchBarPosition)config.searchBarPosition().get()).isCentered(), Integer.MAX_VALUE
               )
               .ySize();
            int maxWidth = Math.max(198, this.recipesGui.width - 2 * Math.max(6, this.recipesGui.getLeftSideExtraWidth()));
            ImmutableSize2i size = drag.resize(mouseX, mouseY, true, true, new ImmutableSize2i(198, 175), new ImmutableSize2i(maxWidth, maxHeight));
            int preferredWidth = this.initialPreferredSize.width();
            int preferredHeight = this.initialPreferredSize.height();
            if (drag.handle().horizontal() && size.width() != drag.size().width()) {
               preferredWidth = size.width();
            }

            if (drag.handle().vertical() && size.height() != drag.size().height()) {
               preferredHeight = size.height();
            }

            if (preferredWidth != (Integer)config.recipeGuiWidth().get() || preferredHeight != (Integer)config.maxRecipeGuiHeight().get()) {
               config.recipeGuiWidth().set(preferredWidth);
               config.maxRecipeGuiHeight().set(preferredHeight);
               this.recipesGui.updateSize();
            }
         }
      }

      @Override
      public void resetInput() {
         this.recipesGui.resizeDrag = null;
      }
   }
}
