package mezz.jei.gui.overlay.ingredients;

import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IRecipesGui;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.IClientToggleState;
import mezz.jei.common.config.IIngredientGridConfig;
import mezz.jei.common.config.IngredientGridNavigationMode;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.IMouseOverable;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.InputAction;
import mezz.jei.gui.elements.IScrollbarController;
import mezz.jei.gui.ghost.GhostIngredientQuickMoveManager;
import mezz.jei.gui.input.DelegatingClickableIngredientInternal;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.input.IPaged;
import mezz.jei.gui.input.InputCommands;
import mezz.jei.gui.overlay.elements.IElement;
import mezz.jei.gui.recipes.RecipesGui;
import mezz.jei.gui.util.CommandUtil;
import mezz.jei.gui.util.FocusUtil;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class IngredientGridWithNavigationController implements IPaged, IInputTarget, IScrollbarController {
   private final IngredientGridPageState pageState = new IngredientGridPageState();
   private final IngredientGridScrollController scrollController;
   private final IIngredientGridSource ingredientSource;
   private final IIngredientGrid ingredientGrid;
   private final IIngredientGridConfig gridConfig;
   private final IClientToggleState toggleState;
   private final IClientConfig clientConfig;
   private final IMouseOverable mouseOverable;
   private final CommandUtil commandUtil;
   private final IIngredientManager ingredientManager;
   private final GhostIngredientQuickMoveManager ghostIngredientQuickMoveManager;
   private Runnable onLayoutChanged = () -> {};

   public IngredientGridWithNavigationController(
      IIngredientGridSource ingredientSource,
      IIngredientGrid ingredientGrid,
      IIngredientGridConfig gridConfig,
      IClientToggleState toggleState,
      IClientConfig clientConfig,
      CommandUtil commandUtil,
      IIngredientManager ingredientManager,
      IMouseOverable mouseOverable,
      GhostIngredientQuickMoveManager ghostIngredientQuickMoveManager
   ) {
      this.ingredientSource = ingredientSource;
      this.ingredientGrid = ingredientGrid;
      this.gridConfig = gridConfig;
      this.toggleState = toggleState;
      this.clientConfig = clientConfig;
      this.mouseOverable = mouseOverable;
      this.commandUtil = commandUtil;
      this.ingredientManager = ingredientManager;
      this.ghostIngredientQuickMoveManager = ghostIngredientQuickMoveManager;
      this.scrollController = new IngredientGridScrollController(ingredientSource, ingredientGrid, gridConfig, clientConfig);
   }

   public void setOnLayoutChanged(Runnable onLayoutChanged) {
      this.onLayoutChanged = onLayoutChanged;
   }

   public void updateLayoutToFirstPage() {
      this.updateLayoutStartingAt(0);
   }

   public void updateLayoutKeepingPageAnchorVisible(@Nullable IElement<?> pageAnchorElement) {
      if (this.usesScrollbar()) {
         this.scrollController.updateLayoutKeepingScrollAnchorVisible(pageAnchorElement);
      } else {
         List<IElement<?>> ingredientList = this.ingredientSource.getElements();
         int firstItemIndex = this.pageState.updateKeepingPageAnchorVisible(pageAnchorElement, ingredientList, this.ingredientGrid.size());
         this.ingredientGrid.set(firstItemIndex, ingredientList);
      }

      this.onLayoutChanged.run();
   }

   public void setPageAnchorElement(IElement<?> pageAnchorElement) {
      if (this.usesScrollbar()) {
         this.scrollController.setScrollAnchorElement(pageAnchorElement);
      } else {
         this.pageState.setPageAnchorElement(pageAnchorElement);
      }
   }

   public List<IElement<?>> getPageElements() {
      List<IElement<?>> elements = this.ingredientSource.getElements();
      int firstIndex;
      if (this.usesScrollbar()) {
         firstIndex = this.scrollController.getFirstVisibleScrollRow() * this.ingredientGrid.getColumnCount();
      } else {
         firstIndex = this.pageState.getFirstItemIndex();
      }

      firstIndex = Math.min(firstIndex, elements.size());
      int endIndex = Math.min(firstIndex + this.ingredientGrid.size(), elements.size());
      return elements.subList(firstIndex, endIndex);
   }

   public @Nullable IElement<?> getPageAnchorElement() {
      if (this.usesScrollbar()) {
         return this.scrollController.getScrollAnchorElement();
      }

      IElement<?> pageAnchorElement = this.pageState.getPageAnchorElement(this.ingredientSource.getElements());
      return pageAnchorElement != null ? pageAnchorElement : this.ingredientGrid.getVisibleElements().findFirst().orElse(null);
   }

   public <T> IClickableIngredientInternal<T> createPageAnchorIngredient(IClickableIngredientInternal<T> delegate) {
      return new IngredientGridWithNavigationController.PageAnchorClickableIngredient<>(delegate);
   }

   private void updateLayoutStartingAt(int firstItemIndex) {
      if (this.usesScrollbar()) {
         this.scrollController.updateLayoutStartingAt(firstItemIndex);
      } else {
         List<IElement<?>> ingredientList = this.ingredientSource.getElements();
         int renderFirstItemIndex = this.pageState.updateForPageNavigation(firstItemIndex, ingredientList.size(), this.ingredientGrid.size());
         this.ingredientGrid.set(renderFirstItemIndex, ingredientList);
         this.rememberFirstVisibleElementAsPageAnchor();
      }

      this.onLayoutChanged.run();
   }

   private void rememberFirstVisibleElementAsPageAnchor() {
      Optional<IElement<?>> firstVisibleElement = this.ingredientGrid.getVisibleElements().findFirst();
      if (firstVisibleElement.isPresent()) {
         this.pageState.setPageAnchorElement(firstVisibleElement.get());
      } else {
         List<IElement<?>> ingredientList = this.ingredientSource.getElements();
         int firstItemIndex = this.pageState.getFirstItemIndex();
         if (firstItemIndex < ingredientList.size()) {
            this.pageState.setPageAnchorElement(ingredientList.get(firstItemIndex));
         }
      }
   }

   @Override
   public boolean nextPage() {
      if (this.usesScrollbar()) {
         return this.updateLayoutWhenChanged(this.scrollController.scrollByRows(this.scrollController.getVisibleScrollRows()));
      }

      if (this.getPageCount() <= 1) {
         return false;
      }

      int itemsCount = this.ingredientSource.getElements().size();
      if (itemsCount > 0) {
         int nextFirstItemIndex = this.pageState.getFirstItemIndex() + this.ingredientGrid.size();
         if (nextFirstItemIndex >= itemsCount) {
            nextFirstItemIndex = 0;
         }

         this.updateLayoutStartingAt(nextFirstItemIndex);
         return true;
      } else {
         this.updateLayoutStartingAt(0);
         return false;
      }
   }

   @Override
   public boolean previousPage() {
      if (this.usesScrollbar()) {
         return this.updateLayoutWhenChanged(this.scrollController.scrollByRows(-this.scrollController.getVisibleScrollRows()));
      }

      if (this.getPageCount() <= 1) {
         return false;
      }

      int itemsPerPage = this.ingredientGrid.size();
      if (itemsPerPage == 0) {
         this.updateLayoutStartingAt(0);
         return false;
      }

      int itemsCount = this.ingredientSource.getElements().size();
      int pageNum = this.pageState.getFirstItemIndex() / itemsPerPage;
      if (pageNum == 0) {
         pageNum = itemsCount / itemsPerPage;
      } else {
         pageNum--;
      }

      int previousFirstItemIndex = itemsPerPage * pageNum;
      if (previousFirstItemIndex > 0 && previousFirstItemIndex == itemsCount) {
         previousFirstItemIndex = itemsPerPage * --pageNum;
      }

      this.updateLayoutStartingAt(previousFirstItemIndex);
      return true;
   }

   @Override
   public boolean hasNext() {
      return this.usesScrollbar() ? this.scrollController.canScroll() : this.getPageCount() > 1;
   }

   @Override
   public boolean hasPrevious() {
      return this.usesScrollbar() ? this.scrollController.canScroll() : this.getPageCount() > 1;
   }

   @Override
   public int getPageCount() {
      return this.usesScrollbar()
         ? this.scrollController.getHiddenScrollRows() + 1
         : IngredientGridPageState.getPageCount(this.ingredientSource.getElements().size(), this.ingredientGrid.size());
   }

   @Override
   public int getPageNumber() {
      return this.usesScrollbar()
         ? this.scrollController.getFirstVisibleScrollRow()
         : IngredientGridPageState.getPageNumberForFirstItemIndex(
            this.pageState.getFirstItemIndex(), this.ingredientGrid.size(), this.ingredientSource.getElements().size()
         );
   }

   @Override
   public boolean scroll(double mouseX, double mouseY, double scrollDeltaX, double scrollDeltaY) {
      if (!this.mouseOverable.isMouseOver(mouseX, mouseY)) {
         return false;
      }

      if (this.usesScrollbar()) {
         IngredientGridScrollController.ScrollResult scrollResult = this.scrollController.scrollByMouse(scrollDeltaY);
         this.updateLayoutWhenChanged(scrollResult.changed());
         return scrollResult.consumed();
      }

      if (scrollDeltaY < 0.0) {
         if (this.nextPage()) {
            return true;
         }
      } else if (scrollDeltaY > 0.0 && this.previousPage()) {
         return true;
      }

      return false;
   }

   @Override
   public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keys) {
      return Optional.empty();
   }

   public void registerInputCommands(InputCommands commands, IInternalKeyMappings keys, BooleanSupplier active) {
      commands.add("Next Page", keys.getNextPage(), active, this::nextPage);
      commands.add("Previous Page", keys.getPreviousPage(), active, this::previousPage);
      commands.add(
         InputCommands.Scope.HOVERED,
         "Quick move",
         input -> active.getAsBoolean() && input.is(keys.getQuickMove()),
         (screen, input) -> this.ghostIngredientQuickMoveManager.prepareQuickMove(screen, input).map(action -> action.when(active))
      );
      commands.add(InputCommands.Scope.HOVERED, "Hotbar assignment", input -> active.getAsBoolean(), this::checkHotbarKeys);
   }

   private boolean usesScrollbar() {
      return ((IngredientGridNavigationMode)this.gridConfig.navigationMode().get()).usesScrollbar();
   }

   public boolean canScroll() {
      return this.scrollController.canScroll();
   }

   @Override
   public int getVisibleScrollAmount() {
      return this.scrollController.getVisibleScrollAmount();
   }

   @Override
   public int getHiddenScrollAmount() {
      return this.scrollController.getHiddenScrollAmount();
   }

   @Override
   public float getScrollOffsetY() {
      return this.scrollController.getScrollOffsetY();
   }

   @Override
   public void setScrollOffsetY(float scrollOffsetY) {
      this.updateLayoutWhenChanged(this.scrollController.setScrollOffsetY(scrollOffsetY));
   }

   public boolean scrollByPixels(double pixels) {
      return this.usesScrollbar() && this.updateLayoutWhenChanged(this.scrollController.scrollByPixels(pixels));
   }

   private boolean updateLayoutWhenChanged(boolean layoutChanged) {
      if (layoutChanged) {
         this.onLayoutChanged.run();
      }

      return layoutChanged;
   }

   private Optional<IInputInteraction> checkHotbarKeys(Screen screen, UserInput input) {
      if ((Boolean)this.clientConfig.cheatToHotbarUsingHotkeysEnabled().get() && this.toggleState.isCheatItemsEnabled() && !(screen instanceof RecipesGui)) {
         double mouseX = input.getMouseX();
         double mouseY = input.getMouseY();
         if (!this.mouseOverable.isMouseOver(mouseX, mouseY)) {
            return Optional.empty();
         }

         Minecraft minecraft = Minecraft.getInstance();
         Options gameSettings = minecraft.options;
         int hotbarSlot = getHotbarSlotForInput(input, gameSettings);
         if (hotbarSlot < 0) {
            return Optional.empty();
         }

         for (IClickableIngredientInternal<?> clicked : this.ingredientGrid.getIngredientUnderMouse(mouseX, mouseY).toList()) {
            ItemStack cheatItemStack = clicked.getCheatItemStack(this.ingredientManager);
            if (!cheatItemStack.isEmpty()) {
               return Optional.of(
                  InputAction.run(() -> this.commandUtil.setHotbarStack(cheatItemStack, hotbarSlot))
                     .within(clicked::isMouseOver)
                     .when(clicked.getElement()::isVisible)
                     .when(this.toggleState::isCheatItemsEnabled)
               );
            }
         }

         return Optional.empty();
      } else {
         return Optional.empty();
      }
   }

   private static int getHotbarSlotForInput(UserInput input, Options gameSettings) {
      for (int hotbarSlot = 0; hotbarSlot < gameSettings.keyHotbarSlots.length; hotbarSlot++) {
         KeyMapping keyHotbarSlot = gameSettings.keyHotbarSlots[hotbarSlot];
         if (input.is(keyHotbarSlot)) {
            return hotbarSlot;
         }
      }

      return -1;
   }

   private class PageAnchorClickableIngredient<T> extends DelegatingClickableIngredientInternal<T> {
      PageAnchorClickableIngredient(IClickableIngredientInternal<T> delegate) {
         super(delegate);
      }

      @Override
      public void show(IRecipesGui recipesGui, FocusUtil focusUtil, List<RecipeIngredientRole> roles) {
         IElement<T> element = this.getElement();
         if (element.isVisible()) {
            IngredientGridWithNavigationController.this.pageState.setPageAnchorElement(element);
            IngredientGridWithNavigationController.this.scrollController.setScrollAnchorElement(element);
         }

         super.show(recipesGui, focusUtil, roles);
      }
   }
}
