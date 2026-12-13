package mezz.jei.gui.recipes;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.handlers.InputGroup;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.ReleaseInsideBounds;
import mezz.jei.common.util.ErrorUtil;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.input.IClickableIngredientInternal;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;

public class RecipeGuiLayouts implements IInputTarget {
   private static final Logger LOGGER = LogManager.getLogger();
   private final RecipeSlotClickTargetFactory clickTargetFactory;
   private final List<IRecipeLayoutWithButtons<?>> recipeLayoutsWithButtons = new ArrayList<>();
   private @Nullable IInputTarget cachedInputHandler;
   private @Nullable ImmutableRect2i viewport;

   RecipeGuiLayouts(RecipeSlotClickTargetFactory clickTargetFactory) {
      this.clickTargetFactory = clickTargetFactory;
   }

   public void updateLayout(ImmutableRect2i recipeLayoutsArea, RecipeGuiGrid grid, @Nullable RecipeGuiScrollState scrollState) {
      this.viewport = null;
      if (scrollState != null) {
         this.viewport = recipeLayoutsArea;
      }

      if (!this.recipeLayoutsWithButtons.isEmpty()) {
         IRecipeLayoutWithButtons<?> firstLayout = this.recipeLayoutsWithButtons.getFirst();
         ImmutableRect2i layoutAreaWithBorder = new ImmutableRect2i(firstLayout.getRecipeLayout().getRectWithBorder());

         for (int i = 0; i < this.recipeLayoutsWithButtons.size(); i++) {
            IRecipeLayoutWithButtons<?> recipeLayoutWithButtons = this.recipeLayoutsWithButtons.get(i);
            ImmutableRect2i recipeArea = grid.getRecipeArea(i, recipeLayoutsArea, layoutAreaWithBorder.getSize(), recipeLayoutWithButtons.totalWidth());
            int y = recipeArea.y();
            if (scrollState != null) {
               y = recipeLayoutsArea.y() + scrollState.getRecipeY(i);
            }

            recipeLayoutWithButtons.updateBounds(recipeArea.x(), y);
         }
      }
   }

   private IInputTarget getRecipeInputHandler() {
      if (this.cachedInputHandler == null) {
         List<IInputTarget> handlers = this.recipeLayoutsWithButtons.stream().map(IRecipeLayoutWithButtons::createUserInputHandler).toList();
         this.cachedInputHandler = new InputGroup("RecipeGuiLayouts", handlers);
      }

      return this.cachedInputHandler;
   }

   @Override
   public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keyBindings) {
      return !this.isInsideViewport(input.getMouseX(), input.getMouseY())
         ? Optional.empty()
         : this.getRecipeInputHandler().beginInput(screen, input, keyBindings).map(interaction -> new ReleaseInsideBounds(interaction, this::isInsideViewport));
   }

   @Override
   public boolean scroll(double mouseX, double mouseY, double scrollX, double scrollY) {
      return !this.isInsideViewport(mouseX, mouseY) ? false : this.getRecipeInputHandler().scroll(mouseX, mouseY, scrollX, scrollY);
   }

   @Override
   public void resetInput() {
      this.getRecipeInputHandler().resetInput();
   }

   public boolean isInsideViewport(double mouseX, double mouseY) {
      return this.viewport == null || this.viewport.contains(mouseX, mouseY);
   }

   public void tick() {
      this.safeCallOnRecipeLayouts(IRecipeLayoutWithButtons::tick);
   }

   public void setRecipeLayoutsWithButtons(List<IRecipeLayoutWithButtons<?>> recipeLayoutsWithButtons) {
      this.recipeLayoutsWithButtons.clear();
      this.recipeLayoutsWithButtons.addAll(recipeLayoutsWithButtons);
      this.cachedInputHandler = null;
   }

   public Stream<IClickableIngredientInternal<?>> getIngredientUnderMouse(double mouseX, double mouseY) {
      return !this.isInsideViewport(mouseX, mouseY)
         ? Stream.empty()
         : this.recipeLayoutsWithButtons
            .stream()
            .map(IRecipeLayoutWithButtons::getRecipeLayout)
            .flatMap(recipeLayout -> this.clickTargetFactory.create((IRecipeLayoutDrawable<?>)recipeLayout, mouseX, mouseY).stream());
   }

   public Optional<IRecipeLayoutWithButtons<?>> getRecipeLayoutUnderMouse(double mouseX, double mouseY) {
      if (!this.isInsideViewport(mouseX, mouseY)) {
         return Optional.empty();
      }

      for (IRecipeLayoutWithButtons<?> recipeLayoutWithButtons : this.recipeLayoutsWithButtons) {
         IRecipeLayoutDrawable<?> recipeLayout = recipeLayoutWithButtons.getRecipeLayout();
         if (recipeLayout.isMouseOver(mouseX, mouseY)) {
            return Optional.of(recipeLayoutWithButtons);
         }
      }

      return Optional.empty();
   }

   public boolean handleApiMouseDragged(double mouseX, double mouseY, Key button, double dragX, double dragY) {
      if (!this.isInsideViewport(mouseX, mouseY)) {
         return false;
      }

      for (IRecipeLayoutWithButtons<?> layout : this.recipeLayoutsWithButtons) {
         IRecipeLayoutDrawable<?> recipe = layout.getRecipeLayout();
         if (recipe.isMouseOver(mouseX, mouseY) && recipe.getInputHandler().handleMouseDragged(mouseX, mouseY, button, dragX, dragY)) {
            return true;
         }
      }

      return false;
   }

   public void mouseMoved(double mouseX, double mouseY) {
      if (this.isInsideViewport(mouseX, mouseY)) {
         for (IRecipeLayoutWithButtons<?> recipeLayoutWithButtons : this.recipeLayoutsWithButtons) {
            IRecipeLayoutDrawable<?> recipeLayout = recipeLayoutWithButtons.getRecipeLayout();
            if (recipeLayout.isMouseOver(mouseX, mouseY)) {
               IJeiInputHandler inputHandler = recipeLayout.getInputHandler();
               inputHandler.handleMouseMoved(mouseX, mouseY);
            }
         }
      }
   }

   public Optional<IRecipeLayoutDrawable<?>> draw(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      if (this.viewport == null) {
         return this.drawContents(guiGraphics, mouseX, mouseY);
      }

      guiGraphics.enableScissor(this.viewport.x(), this.viewport.y(), this.viewport.x() + this.viewport.width(), this.viewport.y() + this.viewport.height());

      try {
         return !this.isInsideViewport(mouseX, mouseY)
            ? this.drawContents(guiGraphics, Integer.MIN_VALUE, Integer.MIN_VALUE)
            : this.drawContents(guiGraphics, mouseX, mouseY);
      } finally {
         guiGraphics.disableScissor();
      }
   }

   private Optional<IRecipeLayoutDrawable<?>> drawContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      IRecipeLayoutDrawable<?> hoveredLayout = null;
      Minecraft minecraft = Minecraft.getInstance();
      DeltaTracker deltaTracker = minecraft.getDeltaTracker();
      float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
      this.safeCallOnRecipeLayouts(r -> r.draw(guiGraphics, mouseX, mouseY, partialTicks));

      for (IRecipeLayoutWithButtons<?> recipeLayoutWithButtons : this.recipeLayoutsWithButtons) {
         IRecipeLayoutDrawable<?> recipeLayout = recipeLayoutWithButtons.getRecipeLayout();
         if (recipeLayout.isMouseOver(mouseX, mouseY)) {
            hoveredLayout = recipeLayout;
            break;
         }
      }

      return Optional.ofNullable(hoveredLayout);
   }

   private void safeCallOnRecipeLayouts(Consumer<IRecipeLayoutWithButtons<?>> consumer) {
      for (int i = 0; i < this.recipeLayoutsWithButtons.size(); i++) {
         IRecipeLayoutWithButtons<?> recipeLayoutWithButtons = this.recipeLayoutsWithButtons.get(i);
         IRecipeLayoutDrawable<?> recipeLayout = recipeLayoutWithButtons.getRecipeLayout();

         try {
            consumer.accept(recipeLayoutWithButtons);
         } catch (RuntimeException e) {
            String recipeInfo = ErrorUtil.getRecipeInfo(recipeLayout);
            LOGGER.error("Recipe crashed:\n{}", recipeInfo, e);
            this.recipeLayoutsWithButtons.set(i, new RecipeLayoutWithButtonsErrored<>(recipeLayout));
         }
      }
   }

   public void drawTooltips(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      if (this.isInsideViewport(mouseX, mouseY)) {
         this.safeCallOnRecipeLayouts(r -> r.drawTooltips(guiGraphics, mouseX, mouseY));
      }
   }

   public int getWidth() {
      if (this.recipeLayoutsWithButtons.isEmpty()) {
         return 0;
      }

      IRecipeLayoutWithButtons<?> first = this.recipeLayoutsWithButtons.getFirst();
      return first.totalWidth();
   }
}
