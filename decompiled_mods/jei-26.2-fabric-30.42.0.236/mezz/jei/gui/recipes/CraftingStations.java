package mezz.jei.gui.recipes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nonnegative;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.inputs.RecipeSlotUnderMouse;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.common.Internal;
import mezz.jei.common.gui.elements.ScalableDrawable;
import mezz.jei.common.gui.textures.Textures;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.MathUtil;
import mezz.jei.gui.input.ClickableIngredientInternal;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.input.IDraggableIngredientInternal;
import mezz.jei.gui.input.IRecipeFocusSource;
import mezz.jei.gui.overlay.elements.IElement;
import mezz.jei.gui.overlay.elements.IngredientElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class CraftingStations implements IRecipeFocusSource {
   private static final int ingredientSize = 16;
   private static final int ingredientBorderSize = 1;
   private static final int borderSize = 5;
   private static final int overlapSize = 6;
   private final ScalableDrawable backgroundTab;
   private final List<IRecipeSlotDrawable> recipeSlots;
   private final ScalableDrawable slotBackground;
   private final IGuiHelper guiHelper;
   private int left = 0;
   private int top = 0;
   private int width = 0;
   private int height = 0;

   public CraftingStations(IGuiHelper guiHelper) {
      this.guiHelper = guiHelper;
      this.recipeSlots = new ArrayList<>();
      Textures textures = Internal.getTextures();
      this.backgroundTab = textures.getCatalystTab();
      this.slotBackground = textures.getRecipeCatalystSlotBackground();
   }

   public boolean isEmpty() {
      return this.recipeSlots.isEmpty();
   }

   @Nonnegative
   public int getWidth() {
      return Math.max(0, this.width - 6);
   }

   public void updateLayout(List<Consumer<IIngredientAcceptor<?>>> craftingStations, ImmutableRect2i recipeArea, ImmutableRect2i optionButtonsArea) {
      this.recipeSlots.clear();
      CraftingStations.Layout layout = calculateLayout(craftingStations.size(), recipeArea, optionButtonsArea);
      this.left = layout.left();
      this.top = layout.top();
      this.width = layout.width();
      this.height = layout.height();
      if (layout.hasSlots()) {
         for (Consumer<IIngredientAcceptor<?>> craftingStation : craftingStations) {
            int index = this.recipeSlots.size();
            IRecipeSlotDrawable recipeSlot = this.createSlot(craftingStation, index, layout.maxIngredientsPerColumn());
            this.recipeSlots.add(recipeSlot);
         }
      }
   }

   static CraftingStations.Layout calculateLayout(int ingredientCount, ImmutableRect2i recipeArea, ImmutableRect2i optionButtonsArea) {
      if (ingredientCount <= 0) {
         return CraftingStations.Layout.EMPTY;
      }

      int availableHeight = recipeArea.getHeight() - optionButtonsArea.getHeight() - 8;
      int borderHeight = 12;
      int maxIngredientsPerColumn = Math.max(1, (availableHeight - borderHeight) / 16);
      int columnCount = MathUtil.divideCeil(ingredientCount, maxIngredientsPerColumn);
      maxIngredientsPerColumn = MathUtil.divideCeil(ingredientCount, columnCount);
      int width = 12 + columnCount * 16;
      int height = 12 + maxIngredientsPerColumn * 16;
      int top = recipeArea.getY();
      int left = recipeArea.getX() - width + 6;
      return new CraftingStations.Layout(left, top, width, height, maxIngredientsPerColumn);
   }

   private IRecipeSlotDrawable createSlot(Consumer<IIngredientAcceptor<?>> craftingStation, int index, int maxIngredientsPerColumn) {
      IRecipeSlotDrawable recipeSlotDrawable = this.guiHelper.createRecipeSlotDrawable(RecipeIngredientRole.CRAFTING_STATION, craftingStation, Set.of(), 0);
      this.setPosition(recipeSlotDrawable, index, maxIngredientsPerColumn);
      return recipeSlotDrawable;
   }

   private void setPosition(IRecipeSlotDrawable recipeSlotDrawable, int index, int maxIngredientsPerColumn) {
      int column = index / maxIngredientsPerColumn;
      int row = index % maxIngredientsPerColumn;
      recipeSlotDrawable.setPosition(this.left + 5 + column * 16 + 1, this.top + 5 + row * 16 + 1);
   }

   public Optional<IRecipeSlotDrawable> draw(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      int ingredientCount = this.recipeSlots.size();
      if (ingredientCount > 0) {
         int slotWidth = this.width - 10;
         int slotHeight = this.height - 10;
         this.backgroundTab.draw(guiGraphics, this.left, this.top, this.width, this.height);
         this.slotBackground.draw(guiGraphics, this.left + 5, this.top + 5, slotWidth, slotHeight);
         IRecipeSlotDrawable hovered = null;

         for (IRecipeSlotDrawable recipeSlot : this.recipeSlots) {
            if (recipeSlot.isMouseOver(mouseX, mouseY)) {
               hovered = recipeSlot;
            }

            recipeSlot.draw(guiGraphics, recipeSlot.isMouseOver(mouseX, mouseY));
         }

         return Optional.ofNullable(hovered);
      } else {
         return Optional.empty();
      }
   }

   private Stream<IRecipeSlotDrawable> getHovered(double mouseX, double mouseY) {
      return this.recipeSlots.stream().filter(recipeSlot -> recipeSlot.isMouseOver(mouseX, mouseY));
   }

   public Optional<RecipeSlotUnderMouse> getSlotUnderMouse(double mouseX, double mouseY) {
      return this.getHovered(mouseX, mouseY).findFirst().map(recipeSlot -> new RecipeSlotUnderMouse(recipeSlot, 0, 0));
   }

   @Override
   public Stream<IClickableIngredientInternal<?>> getIngredientUnderMouse(double mouseX, double mouseY) {
      return this.getHovered(mouseX, mouseY).map(recipeSlot -> recipeSlot.getDisplayedIngredient().map(i -> {
         IElement<?> element = new IngredientElement<>((ITypedIngredient<?>)i);
         return new ClickableIngredientInternal<>(element, recipeSlot::isMouseOver, false, true);
      })).flatMap(Optional::stream);
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      if (this.isEmpty()) {
         return false;
      }

      ImmutableRect2i area = new ImmutableRect2i(this.left, this.top, this.width, this.height);
      return area.contains(mouseX, mouseY);
   }

   @Override
   public Stream<IDraggableIngredientInternal<?>> getDraggableIngredientUnderMouse(double mouseX, double mouseY) {
      return Stream.empty();
   }

   record Layout(int left, int top, int width, int height, int maxIngredientsPerColumn) {
      private static final CraftingStations.Layout EMPTY = new CraftingStations.Layout(0, 0, 0, 0, 0);

      private boolean hasSlots() {
         return this.maxIngredientsPerColumn > 0;
      }
   }
}
