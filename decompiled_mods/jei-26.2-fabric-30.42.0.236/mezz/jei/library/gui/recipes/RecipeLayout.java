package mezz.jei.library.gui.recipes;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.drawable.IScalableDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawablesView;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.inputs.IJeiGuiEventListener;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.RecipeSlotUnderMouse;
import mezz.jei.api.gui.placement.IPlaceable;
import mezz.jei.api.gui.widgets.IDrawableWidget;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.gui.widgets.IScrollBoxWidget;
import mezz.jei.api.gui.widgets.IScrollGridWidget;
import mezz.jei.api.gui.widgets.ISlottedRecipeWidget;
import mezz.jei.api.gui.widgets.ITextWidget;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryDecorator;
import mezz.jei.common.Internal;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.common.gui.elements.DrawableAnimated;
import mezz.jei.common.gui.elements.DrawableBlank;
import mezz.jei.common.gui.elements.DrawableCombined;
import mezz.jei.common.gui.elements.DrawableRecipeWidget;
import mezz.jei.common.gui.elements.OffsetDrawable;
import mezz.jei.common.gui.elements.TextWidget;
import mezz.jei.common.gui.textures.Textures;
import mezz.jei.common.util.ErrorUtil;
import mezz.jei.common.util.ImmutablePoint2i;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.LimitedLogger;
import mezz.jei.common.util.MathUtil;
import mezz.jei.library.gui.ingredients.CycleTicker;
import mezz.jei.library.gui.ingredients.RecipeSlot;
import mezz.jei.library.gui.recipes.layout.builder.RecipeLayoutBuilder;
import mezz.jei.library.gui.widgets.ScrollBoxRecipeWidget;
import mezz.jei.library.gui.widgets.ScrollGridRecipeWidget;
import mezz.jei.library.ingredients.IIngredientManagerInternal;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.context.ContextMap;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Unmodifiable;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

public class RecipeLayout<R> implements IRecipeLayoutDrawable<R>, IRecipeExtrasBuilder {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final LimitedLogger LIMITED_LOGGER = new LimitedLogger(LOGGER, Duration.ofSeconds(10L));
   public static final int RECIPE_BUTTON_SIZE = 13;
   public static final int RECIPE_BUTTON_SPACING = 2;
   private final IRecipeCategory<R> recipeCategory;
   private final Collection<IRecipeCategoryDecorator<R>> recipeCategoryDecorators;
   private final List<IRecipeSlotDrawable> slots;
   private final IRecipeSlotsView recipeSlotsView;
   private final List<IDrawable> drawables;
   private final List<ISlottedRecipeWidget> slottedWidgets;
   private final CycleTicker cycleTicker;
   private final IFocusGroup focuses;
   private final List<IRecipeWidget> allWidgets;
   private final R recipe;
   private final IScalableDrawable recipeBackground;
   private final int recipeBorderPadding;
   private final ImmutableRect2i recipeTransferButtonArea;
   private final @Nullable ShapelessIcon shapelessIcon;
   private final RecipeLayoutInputHandler<R> inputHandler;
   private boolean extrasCreated = false;
   private boolean displayedIngredientsUpdatePending;
   private ImmutableRect2i area;

   public static <T> Optional<IRecipeLayoutDrawable<T>> create(
      IRecipeCategory<T> recipeCategory,
      Collection<IRecipeCategoryDecorator<T>> decorators,
      T recipe,
      IFocusGroup focuses,
      IIngredientManagerInternal ingredientManager,
      IScalableDrawable recipeBackground,
      int recipeBorderPadding,
      ContextMap contextMap
   ) {
      RecipeLayoutBuilder<T> builder = new RecipeLayoutBuilder<>(recipeCategory, recipe, ingredientManager, contextMap);

      try {
         recipeCategory.setRecipe(builder, recipe, focuses);
         return builder.buildRecipeLayout(focuses, decorators, recipeBackground, recipeBorderPadding).map(layout -> (IRecipeLayoutDrawable<T>)layout);
      } catch (RuntimeException | LinkageError e) {
         String recipeInfo = ErrorUtil.getRecipeInfo(recipeCategory, recipe);
         LOGGER.error("Recipe crashed during Recipe Layout creation:\n{}", recipeInfo, e);
         return Optional.empty();
      }
   }

   public RecipeLayout(
      IRecipeCategory<R> recipeCategory,
      Collection<IRecipeCategoryDecorator<R>> recipeCategoryDecorators,
      R recipe,
      IScalableDrawable recipeBackground,
      int recipeBorderPadding,
      @Nullable ShapelessIcon shapelessIcon,
      ImmutablePoint2i recipeTransferButtonPos,
      List<RecipeSlot> slots,
      CycleTicker cycleTicker,
      IFocusGroup focuses
   ) {
      this.recipeCategory = recipeCategory;
      this.recipeCategoryDecorators = recipeCategoryDecorators;
      this.drawables = new ArrayList<>();
      this.slottedWidgets = new ArrayList<>();
      this.allWidgets = new ArrayList<>();
      this.cycleTicker = cycleTicker;
      this.focuses = focuses;
      this.inputHandler = new RecipeLayoutInputHandler<>(this);
      this.slots = new ArrayList<>(slots);
      this.recipeSlotsView = new RecipeLayout.RecipeSlotsView(List.copyOf(this.slots));
      this.recipeBorderPadding = recipeBorderPadding;
      this.area = new ImmutableRect2i(0, 0, recipeCategory.getWidth(), recipeCategory.getHeight());
      this.recipeTransferButtonArea = new ImmutableRect2i(recipeTransferButtonPos.x(), recipeTransferButtonPos.y(), 13, 13);
      this.recipe = recipe;
      this.recipeBackground = recipeBackground;
      this.shapelessIcon = shapelessIcon;

      for (RecipeSlot slot : slots) {
         slot.setDisplayOverridesChangedListener(this::onDisplayOverridesChanged);
      }

      this.updateDisplayedIngredients(false);
   }

   public void ensureRecipeExtrasAreCreated() {
      if (!this.extrasCreated) {
         this.extrasCreated = true;
         this.recipeCategory.createRecipeExtras(this, this.recipe, this.focuses);
      }
   }

   @Override
   public void setPosition(int posX, int posY) {
      this.area = this.area.setPosition(posX, posY);
   }

   @Override
   public void drawRecipe(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      this.ensureRecipeExtrasAreCreated();
      this.recipeBackground.draw(guiGraphics, this.getRectWithBorder());
      double recipeMouseX = mouseX - this.area.getX();
      double recipeMouseY = mouseY - this.area.getY();
      IRecipeSlotsView recipeCategorySlotsView = () -> Collections.unmodifiableList(this.slots);
      RecipeSlotUnderMouse hoveredSlotResult = this.getSlotUnderMouse(mouseX, mouseY).orElse(null);
      Matrix3x2fStack poseStack = guiGraphics.pose();
      poseStack.pushMatrix();
      poseStack.translate(this.area.getX(), this.area.getY());
      poseStack.pushMatrix();
      this.recipeCategory.draw(this.recipe, recipeCategorySlotsView, guiGraphics, recipeMouseX, recipeMouseY);

      for (IRecipeSlotDrawable slot : this.slots) {
         boolean hovered = hoveredSlotResult != null && hoveredSlotResult.slot() == slot;
         slot.draw(guiGraphics, hovered);
      }

      RecipeWidgetRenderer.forEachWidget(this.allWidgets, recipeMouseX, recipeMouseY, (widget, position, relativeMouseX, relativeMouseY) -> {
         poseStack.pushMatrix();

         try {
            poseStack.translate(position.x(), position.y());
            widget.drawWidget(guiGraphics, relativeMouseX, relativeMouseY);
         } finally {
            poseStack.popMatrix();
         }
      });
      poseStack.popMatrix();

      for (IDrawable drawable : this.drawables) {
         poseStack.pushMatrix();
         drawable.draw(guiGraphics);
         poseStack.popMatrix();
      }

      for (IRecipeCategoryDecorator<R> decorator : this.recipeCategoryDecorators) {
         poseStack.pushMatrix();
         decorator.draw(this.recipe, this.recipeCategory, recipeCategorySlotsView, guiGraphics, recipeMouseX, recipeMouseY);
         poseStack.popMatrix();
      }

      if (this.shapelessIcon != null) {
         this.shapelessIcon.draw(guiGraphics);
      }

      poseStack.popMatrix();
   }

   @Override
   public void drawOverlays(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      this.ensureRecipeExtrasAreCreated();
      int recipeMouseX = mouseX - this.area.getX();
      int recipeMouseY = mouseY - this.area.getY();
      IRecipeSlotsView recipeCategorySlotsView = () -> Collections.unmodifiableList(this.slots);
      RecipeSlotUnderMouse hoveredSlotResult = this.getSlotUnderMouse(mouseX, mouseY).orElse(null);
      Matrix3x2fStack poseStack = guiGraphics.pose();
      if (hoveredSlotResult != null) {
         IRecipeSlotDrawable hoveredSlot = hoveredSlotResult.slot();
         hoveredSlot.drawTooltip(guiGraphics, mouseX, mouseY);
      } else if (this.isMouseOver(mouseX, mouseY)) {
         JeiTooltip tooltip = new JeiTooltip();

         try {
            this.recipeCategory.getTooltip(tooltip, this.recipe, recipeCategorySlotsView, recipeMouseX, recipeMouseY);

            for (IRecipeCategoryDecorator<R> decorator : this.recipeCategoryDecorators) {
               decorator.decorateTooltips(tooltip, this.recipe, this.recipeCategory, recipeCategorySlotsView, recipeMouseX, recipeMouseY);
            }
         } catch (RuntimeException e) {
            LIMITED_LOGGER.log(
               Level.ERROR,
               "recipe.category.tooltip.crash",
               logger -> logger.error("Error while getting tooltip from recipe:\n{}", ErrorUtil.getRecipeInfo(this.recipeCategory, this.recipe), e)
            );
         }

         RecipeWidgetTooltipDispatcher.addWidgetTooltips(tooltip, this.allWidgets, recipeMouseX, recipeMouseY, this.area.width(), this.area.height());
         if (tooltip.isEmpty() && this.shapelessIcon != null && this.shapelessIcon.isMouseOver(recipeMouseX, recipeMouseY)) {
            this.shapelessIcon.addTooltip(tooltip);
         }

         tooltip.draw(guiGraphics, mouseX, mouseY);
      }
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return MathUtil.contains(this.area, mouseX, mouseY);
   }

   @Override
   public Rect2i getRect() {
      return this.area.toMutable();
   }

   @Override
   public Rect2i getRectWithBorder() {
      return this.area.expandBy(this.recipeBorderPadding).toMutable();
   }

   @Override
   public <T> Optional<T> getIngredientUnderMouse(int mouseX, int mouseY, IIngredientType<T> ingredientType) {
      return this.getSlotUnderMouse(mouseX, mouseY).map(RecipeSlotUnderMouse::slot).flatMap(slot -> slot.getDisplayedIngredient(ingredientType));
   }

   @Override
   public Optional<RecipeSlotUnderMouse> getSlotUnderMouse(double mouseX, double mouseY) {
      this.ensureRecipeExtrasAreCreated();
      double recipeMouseX = mouseX - this.area.getX();
      double recipeMouseY = mouseY - this.area.getY();

      for (ISlottedRecipeWidget widget : this.slottedWidgets) {
         ScreenPosition position = widget.getPosition();
         double relativeMouseX = recipeMouseX - position.x();
         double relativeMouseY = recipeMouseY - position.y();
         Optional<RecipeSlotUnderMouse> slotResult = widget.getSlotUnderMouse(relativeMouseX, relativeMouseY);
         if (slotResult.isPresent()) {
            return slotResult.map(slotx -> slotx.addOffset(this.area.x(), this.area.y()));
         }
      }

      for (IRecipeSlotDrawable slot : this.slots) {
         if (slot.isMouseOver(recipeMouseX, recipeMouseY)) {
            return Optional.of(new RecipeSlotUnderMouse(slot, this.area.getScreenPosition()));
         }
      }

      return Optional.empty();
   }

   @Override
   public IRecipeCategory<R> getRecipeCategory() {
      return this.recipeCategory;
   }

   @Override
   public Rect2i getSideButtonArea(int buttonIndex) {
      Rect2i buttonArea = this.recipeTransferButtonArea.toMutable();
      if (buttonIndex > 0) {
         int maxRows = (this.getRectWithBorder().getHeight() + 2) / (buttonArea.getHeight() + 2);
         int xIndex = buttonIndex / maxRows;
         int yIndex = buttonIndex % maxRows;
         int xOffset = xIndex * (buttonArea.getWidth() + 2);
         int yOffset = yIndex * (buttonArea.getHeight() + 2);
         buttonArea.setX(buttonArea.getX() + xOffset);
         buttonArea.setY(buttonArea.getY() - yOffset);
      }

      return buttonArea;
   }

   @Override
   public IRecipeSlotsView getRecipeSlotsView() {
      return this.recipeSlotsView;
   }

   @Override
   public IRecipeSlotDrawablesView getRecipeSlots() {
      this.ensureRecipeExtrasAreCreated();
      return () -> Collections.unmodifiableList(this.slots);
   }

   @Override
   public R getRecipe() {
      return this.recipe;
   }

   @Override
   public IJeiInputHandler getInputHandler() {
      return this.inputHandler;
   }

   @Override
   public void tick() {
      this.ensureRecipeExtrasAreCreated();

      for (IRecipeWidget widget : this.allWidgets) {
         widget.tick();
      }

      boolean ingredientsCycled = this.cycleTicker.tick();
      if (ingredientsCycled || this.displayedIngredientsUpdatePending) {
         this.updateDisplayedIngredients(ingredientsCycled);
      }
   }

   private void onDisplayOverridesChanged() {
      this.displayedIngredientsUpdatePending = true;
   }

   private void updateDisplayedIngredients(boolean clearDisplayOverrides) {
      try {
         if (clearDisplayOverrides) {
            for (IRecipeSlotDrawable slot : this.slots) {
               slot.clearDisplayOverrides();
            }
         }

         this.recipeCategory.onDisplayedIngredientsUpdate(this.recipe, Collections.unmodifiableList(this.slots), this.focuses);
      } finally {
         this.displayedIngredientsUpdatePending = false;
      }
   }

   @Deprecated(since = "30.29.0", forRemoval = true)
   @Override
   public void addDrawable(IDrawable drawable, int xPos, int yPos) {
      this.drawables.add(OffsetDrawable.create(drawable, xPos, yPos));
   }

   @Deprecated(since = "30.29.0", forRemoval = true)
   @Override
   public IPlaceable<?> addDrawable(IDrawable drawable) {
      OffsetDrawable offsetDrawable = new OffsetDrawable(drawable, 0, 0);
      this.drawables.add(offsetDrawable);
      return offsetDrawable;
   }

   @Override
   public IDrawableWidget addDrawableWidget(IDrawable drawable) {
      ErrorUtil.checkNotNull(drawable, "drawable");
      DrawableRecipeWidget widget = new DrawableRecipeWidget(drawable);
      this.addWidget(widget);
      return widget;
   }

   @Override
   public IDrawableWidget addTooltipArea(int xPos, int yPos, int width, int height) {
      if (width < 0) {
         throw new IllegalArgumentException("width must be non-negative");
      }

      if (height < 0) {
         throw new IllegalArgumentException("height must be non-negative");
      }

      DrawableRecipeWidget widget = new DrawableRecipeWidget(new DrawableBlank(width, height));
      widget.setPosition(xPos, yPos);
      this.addWidget(widget);
      return widget;
   }

   @Override
   public void addWidget(IRecipeWidget widget) {
      this.allWidgets.add(widget);
      if (widget instanceof ISlottedRecipeWidget slottedWidget) {
         this.slottedWidgets.add(slottedWidget);
      }
   }

   @Override
   public void addSlottedWidget(ISlottedRecipeWidget widget, List<IRecipeSlotDrawable> slots) {
      this.allWidgets.add(widget);
      this.slottedWidgets.add(widget);
      this.slots.removeAll(slots);
   }

   @Override
   public void addInputHandler(IJeiInputHandler inputHandler) {
      this.inputHandler.addInputHandler(inputHandler);
   }

   @Override
   public void addGuiEventListener(IJeiGuiEventListener guiEventListener) {
      this.inputHandler.addGuiEventListener(guiEventListener);
   }

   @Override
   public IScrollBoxWidget addScrollBoxWidget(int width, int height, int xPos, int yPos) {
      ScrollBoxRecipeWidget widget = new ScrollBoxRecipeWidget(width, height, xPos, yPos);
      this.addWidget(widget);
      this.addInputHandler(widget);
      return widget;
   }

   @Override
   public IScrollGridWidget addScrollGridWidget(List<IRecipeSlotDrawable> slots, int columns, int visibleRows) {
      ScrollGridRecipeWidget widget = ScrollGridRecipeWidget.create(slots, columns, visibleRows, this.slots::removeAll);
      this.addSlottedWidget(widget, slots);
      this.addInputHandler(widget);
      return widget;
   }

   @Deprecated(since = "30.29.0", forRemoval = true)
   @Override
   public IPlaceable<?> addRecipeArrow() {
      Textures textures = Internal.getTextures();
      IDrawable drawable = textures.getRecipeArrow();
      return this.addDrawable(drawable);
   }

   @Override
   public IDrawableWidget addRecipeArrowWidget() {
      Textures textures = Internal.getTextures();
      return this.addDrawableWidget(textures.getRecipeArrow());
   }

   @Deprecated(since = "30.29.0", forRemoval = true)
   @Override
   public IPlaceable<?> addRecipePlusSign() {
      Textures textures = Internal.getTextures();
      IDrawable drawable = textures.getRecipePlusSign();
      return this.addDrawable(drawable);
   }

   @Override
   public IDrawableWidget addRecipePlusSignWidget() {
      Textures textures = Internal.getTextures();
      return this.addDrawableWidget(textures.getRecipePlusSign());
   }

   @Deprecated(since = "30.29.0", forRemoval = true)
   @Override
   public IPlaceable<?> addAnimatedRecipeArrow(int ticksPerCycle) {
      Textures textures = Internal.getTextures();
      IDrawableStatic recipeArrowFilled = textures.getRecipeArrowFilled();
      IDrawable animatedFill = new DrawableAnimated(recipeArrowFilled, ticksPerCycle, IDrawableAnimated.StartDirection.LEFT, false);
      IDrawable drawableCombined = new DrawableCombined(textures.getRecipeArrow(), animatedFill);
      OffsetDrawable offsetDrawable = new OffsetDrawable(drawableCombined, 0, 0);
      return this.addDrawable(offsetDrawable);
   }

   @Override
   public IDrawableWidget addAnimatedRecipeArrowWidget(int ticksPerCycle) {
      Textures textures = Internal.getTextures();
      IDrawableStatic recipeArrowFilled = textures.getRecipeArrowFilled();
      IDrawable animatedFill = new DrawableAnimated(recipeArrowFilled, ticksPerCycle, IDrawableAnimated.StartDirection.LEFT, false);
      IDrawable drawable = new DrawableCombined(textures.getRecipeArrow(), animatedFill);
      return this.addDrawableWidget(drawable);
   }

   @Deprecated(since = "30.29.0", forRemoval = true)
   @Override
   public IPlaceable<?> addAnimatedRecipeFlame(int cookTime) {
      Textures textures = Internal.getTextures();
      IDrawableStatic flameIcon = textures.getFlameIcon();
      IDrawableAnimated animatedFill = new DrawableAnimated(flameIcon, cookTime, IDrawableAnimated.StartDirection.TOP, true);
      IDrawable drawableCombined = new DrawableCombined(textures.getFlameEmptyIcon(), animatedFill);
      OffsetDrawable offsetDrawable = new OffsetDrawable(drawableCombined, 0, 0);
      return this.addDrawable(offsetDrawable);
   }

   @Override
   public IDrawableWidget addAnimatedRecipeFlameWidget(int cookTime) {
      Textures textures = Internal.getTextures();
      IDrawableStatic flameIcon = textures.getFlameIcon();
      IDrawableAnimated animatedFill = new DrawableAnimated(flameIcon, cookTime, IDrawableAnimated.StartDirection.TOP, true);
      IDrawable drawable = new DrawableCombined(textures.getFlameEmptyIcon(), animatedFill);
      return this.addDrawableWidget(drawable);
   }

   @Override
   public ITextWidget addText(List<FormattedText> text, int maxWidth, int maxHeight) {
      TextWidget textWidget = new TextWidget(text, 0, 0, maxWidth, maxHeight);
      this.addWidget(textWidget);
      return textWidget;
   }

   private record RecipeSlotsView(@Unmodifiable List<IRecipeSlotView> slots) implements IRecipeSlotsView {
      @Override
      public @Unmodifiable List<IRecipeSlotView> getSlotViews() {
         return this.slots;
      }
   }
}
