package mezz.jei.gui.ghost;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IScreenHelper;
import mezz.jei.common.config.IClientToggleState;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.MouseDrag;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.input.IDraggableIngredientInternal;
import mezz.jei.gui.input.IRecipeFocusSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class GhostIngredientDragManager {
   private final IRecipeFocusSource source;
   private final IScreenHelper screenHelper;
   private final IIngredientManager ingredientManager;
   private final IClientToggleState toggleState;
   private final List<GhostIngredientReturning<?>> ghostIngredientsReturning = new ArrayList<>();
   private @Nullable GhostIngredientDrag<?> ghostIngredientDrag;
   private @Nullable ITypedIngredient<?> hoveredIngredient;
   private List<Rect2i> hoveredTargetAreas = List.of();

   public GhostIngredientDragManager(
      IRecipeFocusSource source, IScreenHelper screenHelper, IIngredientManager ingredientManager, IClientToggleState toggleState
   ) {
      this.source = source;
      this.screenHelper = screenHelper;
      this.ingredientManager = ingredientManager;
      this.toggleState = toggleState;
   }

   public void drawTooltips(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      if (!(minecraft.gui.screen() instanceof AbstractContainerScreen)) {
         this.drawGhostIngredientHighlights(guiGraphics, mouseX, mouseY);
      }

      if (this.ghostIngredientDrag != null) {
         this.ghostIngredientDrag.drawItem(guiGraphics, mouseX, mouseY);
      }

      this.ghostIngredientsReturning.forEach(returning -> returning.drawItem(guiGraphics));
      this.ghostIngredientsReturning.removeIf(GhostIngredientReturning::isComplete);
   }

   public void drawOnForeground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      this.drawGhostIngredientHighlights(guiGraphics, mouseX, mouseY);
   }

   private void drawGhostIngredientHighlights(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      if (this.ghostIngredientDrag != null) {
         this.ghostIngredientDrag.drawTargets(guiGraphics, mouseX, mouseY);
      } else {
         ITypedIngredient<?> hovered = this.source
            .getIngredientUnderMouse(mouseX, mouseY)
            .map(IClickableIngredientInternal::getTypedIngredient)
            .findFirst()
            .orElse(null);
         if (!equals(hovered, this.hoveredIngredient)) {
            this.hoveredIngredient = hovered;
            this.hoveredTargetAreas = this.getHoveredTargetAreas(hovered);
         }

         if (!this.hoveredTargetAreas.isEmpty() && !this.toggleState.isCheatItemsEnabled()) {
            GhostIngredientDrag.drawTargets(guiGraphics, mouseX, mouseY, this.hoveredTargetAreas);
         }
      }
   }

   private List<Rect2i> getHoveredTargetAreas(@Nullable ITypedIngredient<?> hovered) {
      if (hovered == null) {
         return List.of();
      }

      Minecraft minecraft = Minecraft.getInstance();
      Screen currentScreen = minecraft.gui.screen();
      if (currentScreen == null) {
         return List.of();
      }

      List<Rect2i> targetAreas = new ArrayList<>();

      for (IGhostIngredientHandler<Screen> handler : this.screenHelper.getGhostIngredientHandlers(currentScreen)) {
         if (handler.shouldHighlightTargets()) {
            for (IGhostIngredientHandler.Target<?> target : handler.getTargetsTyped(currentScreen, hovered, false)) {
               Rect2i area = target.getArea();
               targetAreas.add(area);
            }
         }
      }

      return targetAreas;
   }

   private static boolean equals(@Nullable ITypedIngredient<?> a, @Nullable ITypedIngredient<?> b) {
      if (a == b) {
         return true;
      } else {
         return a != null && b != null ? a.getIngredient() == b.getIngredient() : false;
      }
   }

   public void stopDrag() {
      if (this.ghostIngredientDrag != null) {
         this.ghostIngredientDrag.stop();
         this.ghostIngredientDrag = null;
      }

      this.hoveredIngredient = null;
      this.hoveredTargetAreas = List.of();
   }

   private <T extends Screen, V> boolean startDrag(T currentScreen, IDraggableIngredientInternal<V> clicked, UserInput input) {
      List<IGhostIngredientHandler<T>> handlers = this.screenHelper.getGhostIngredientHandlers(currentScreen);
      List<GhostIngredientDrag.HandlerData<V>> handlerDataList = new ArrayList<>();

      for (IGhostIngredientHandler<T> handler : handlers) {
         ITypedIngredient<V> ingredient = clicked.getTypedIngredient();
         List<IGhostIngredientHandler.Target<V>> targets = handler.getTargetsTyped(currentScreen, ingredient, true);
         if (!targets.isEmpty()) {
            handlerDataList.add(new GhostIngredientDrag.HandlerData<>(handler, targets));
         }
      }

      if (handlerDataList.isEmpty()) {
         return false;
      }

      ITypedIngredient<V> ingredient = clicked.getTypedIngredient();
      IIngredientType<V> type = ingredient.getType();
      IIngredientRenderer<V> ingredientRenderer = this.ingredientManager.getIngredientRenderer(type);
      ImmutableRect2i clickedArea = clicked.getArea();
      this.ghostIngredientDrag = new GhostIngredientDrag<>(handlerDataList, ingredientRenderer, ingredient, input.getMouseX(), input.getMouseY(), clickedArea);
      return true;
   }

   public Optional<IInputInteraction> beginDrag(Screen screen, UserInput input) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      return player == null
         ? Optional.empty()
         : this.source
            .getDraggableIngredientUnderMouse(input.getMouseX(), input.getMouseY())
            .findFirst()
            .flatMap(
               clicked -> {
                  ItemStack mouseItem = player.containerMenu.getCarried();
                  return mouseItem.isEmpty() && this.startDrag(screen, (IDraggableIngredientInternal<?>)clicked, input)
                     ? Optional.of(MouseDrag.forIngredient(this::finishDrag, this::stopDrag))
                     : Optional.empty();
               }
            );
   }

   private void finishDrag(UserInput input) {
      if (this.ghostIngredientDrag != null) {
         boolean success = this.ghostIngredientDrag.complete(input);
         double mouseX = input.getMouseX();
         double mouseY = input.getMouseY();
         if (!success && GhostIngredientDrag.canStart(this.ghostIngredientDrag, mouseX, mouseY)) {
            GhostIngredientReturning.create(this.ghostIngredientDrag, mouseX, mouseY).ifPresent(this.ghostIngredientsReturning::add);
         }

         this.ghostIngredientDrag = null;
         this.hoveredTargetAreas = List.of();
      }
   }
}
