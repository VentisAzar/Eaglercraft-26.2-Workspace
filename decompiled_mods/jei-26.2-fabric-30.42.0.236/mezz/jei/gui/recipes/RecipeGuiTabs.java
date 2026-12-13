package mezz.jei.gui.recipes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.handlers.InputGroup;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.MathUtil;
import mezz.jei.gui.PageNavigation;
import mezz.jei.gui.input.IPaged;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public class RecipeGuiTabs implements IPaged, IInputTarget {
   private static final int TAB_GUI_OVERLAP = 3;
   private static final int TAB_HORIZONTAL_INSET = 2;
   private static final int NAVIGATION_HEIGHT = 20;
   private final IRecipeGuiLogic recipeGuiLogic;
   private final List<RecipeGuiTab> tabs = new ArrayList<>();
   private final PageNavigation pageNavigation;
   private final IRecipeManager recipeManager;
   private final IGuiHelper guiHelper;
   private IInputTarget inputHandler;
   private ImmutableRect2i area = ImmutableRect2i.EMPTY;
   private int pageCount = 1;
   private int pageNumber = 0;
   private int categoriesPerPage = 1;

   public RecipeGuiTabs(IRecipeGuiLogic recipeGuiLogic, IRecipeManager recipeManager, IGuiHelper guiHelper) {
      this.recipeGuiLogic = recipeGuiLogic;
      this.pageNavigation = new PageNavigation(this, true);
      this.recipeManager = recipeManager;
      this.guiHelper = guiHelper;
      this.inputHandler = this.pageNavigation.createInputHandler();
   }

   public void initLayout(ImmutableRect2i recipeGuiArea) {
      List<IRecipeCategory<?>> categories = this.recipeGuiLogic.getRecipeCategories();
      if (!categories.isEmpty()) {
         ImmutableRect2i tabsArea = recipeGuiArea.keepTop(24).moveUp(21).cropLeft(2).cropRight(2);
         this.categoriesPerPage = Math.min(tabsArea.getWidth() / 24, categories.size());
         int tabsWidth = this.categoriesPerPage * 24;
         this.area = tabsArea.keepLeft(tabsWidth);
         this.pageCount = MathUtil.divideCeil(categories.size(), this.categoriesPerPage);
         IRecipeCategory<?> currentCategory = this.recipeGuiLogic.getSelectedRecipeCategory();
         int categoryIndex = categories.indexOf(currentCategory);
         this.pageNumber = categoryIndex / this.categoriesPerPage;
         ImmutableRect2i navigationArea = tabsArea.keepTop(20).moveUp(22);
         this.pageNavigation.updateBounds(navigationArea);
         this.updateLayout();
      }
   }

   private void updateLayout() {
      this.tabs.clear();
      List<IInputTarget> inputHandlers = new ArrayList<>();
      List<IRecipeCategory<?>> categories = this.recipeGuiLogic.getRecipeCategories();
      int tabX = this.area.getX();
      int startIndex = this.pageNumber * this.categoriesPerPage;

      for (int i = 0; i < this.categoriesPerPage; i++) {
         int index = i + startIndex;
         if (index >= categories.size()) {
            break;
         }

         IRecipeCategory<?> category = categories.get(index);
         RecipeGuiTab tab = new RecipeCategoryTab(this.recipeGuiLogic, category, tabX, this.area.getY(), this.recipeManager, this.guiHelper);
         this.tabs.add(tab);
         inputHandlers.add(tab);
         tabX += 24;
      }

      inputHandlers.add(this.pageNavigation.createInputHandler());
      this.inputHandler = new InputGroup("RecipeGuiTabs", inputHandlers);
      this.pageNavigation.updatePageNumber();
   }

   public void draw(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
      IRecipeCategory<?> selectedCategory = this.recipeGuiLogic.getSelectedRecipeCategory();
      RecipeGuiTab hovered = null;

      for (RecipeGuiTab tab : this.tabs) {
         boolean selected = tab.isSelected(selectedCategory);
         tab.draw(selected, guiGraphics, mouseX, mouseY);
         if (tab.isMouseOver(mouseX, mouseY)) {
            hovered = tab;
         }
      }

      this.pageNavigation.draw(minecraft, guiGraphics, mouseX, mouseY, partialTicks);
      if (hovered != null) {
         JeiTooltip tooltip = hovered.getTooltip();
         tooltip.draw(guiGraphics, mouseX, mouseY);
      }
   }

   @Override
   public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keys) {
      return this.inputHandler.beginInput(screen, input, keys);
   }

   @Override
   public boolean scroll(double mouseX, double mouseY, double scrollX, double scrollY) {
      return this.inputHandler.scroll(mouseX, mouseY, scrollX, scrollY);
   }

   @Override
   public void resetInput() {
      this.inputHandler.resetInput();
   }

   public boolean isMouseOver(double mouseX, double mouseY) {
      return this.area.contains(mouseX, mouseY) || this.pageNavigation.isMouseOver(mouseX, mouseY);
   }

   @Override
   public boolean nextPage() {
      if (this.hasNext()) {
         this.pageNumber++;
      } else {
         this.pageNumber = 0;
      }

      this.updateLayout();
      return true;
   }

   @Override
   public boolean hasNext() {
      return this.pageNumber + 1 < this.pageCount;
   }

   @Override
   public boolean previousPage() {
      if (this.hasPrevious()) {
         this.pageNumber--;
      } else {
         this.pageNumber = this.pageCount - 1;
      }

      this.updateLayout();
      return true;
   }

   @Override
   public boolean hasPrevious() {
      return this.pageNumber > 0;
   }

   @Override
   public int getPageCount() {
      return this.pageCount;
   }

   @Override
   public int getPageNumber() {
      return this.pageNumber;
   }
}
