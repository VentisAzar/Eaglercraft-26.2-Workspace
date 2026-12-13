package mezz.jei.gui.overlay.bookmarks;

import java.util.Optional;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.Internal;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.MouseDrag;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.input.IDraggableIngredientInternal;
import mezz.jei.gui.overlay.elements.IElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class BookmarkDragManager {
   private final BookmarkOverlay bookmarkOverlay;
   private @Nullable BookmarkDrag<?> bookmarkDrag;

   public BookmarkDragManager(BookmarkOverlay bookmarkOverlay) {
      this.bookmarkOverlay = bookmarkOverlay;
   }

   public void updateDrag(int mouseX, int mouseY) {
      if (this.bookmarkDrag != null) {
         this.bookmarkDrag.update(mouseX, mouseY);
      }
   }

   boolean hasDrag() {
      return this.bookmarkDrag != null;
   }

   boolean isDragging() {
      return this.bookmarkDrag != null && this.bookmarkDrag.isDragging();
   }

   public boolean drawDraggedItem(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      return this.bookmarkDrag != null ? this.bookmarkDrag.drawItem(guiGraphics, mouseX, mouseY) : false;
   }

   public void stopDrag() {
      if (this.bookmarkDrag != null) {
         this.bookmarkDrag.stop();
         this.bookmarkDrag = null;
      }
   }

   private <V> boolean startDrag(IDraggableIngredientInternal<V> clicked, UserInput input) {
      IElement<V> element = clicked.getElement();
      return element.getBookmark()
         .map(
            bookmark -> {
               ITypedIngredient<V> ingredient = clicked.getTypedIngredient();
               IIngredientType<V> type = ingredient.getType();
               IIngredientManager ingredientManager = Internal.getJeiRuntime().getIngredientManager();
               IIngredientRenderer<V> ingredientRenderer = ingredientManager.getIngredientRenderer(type);
               ImmutableRect2i clickedArea = clicked.getArea();
               this.bookmarkDrag = new BookmarkDrag<>(
                  this.bookmarkOverlay, ingredientRenderer, ingredient, bookmark, input.getMouseX(), input.getMouseY(), clickedArea
               );
               return true;
            }
         )
         .orElse(false);
   }

   public Optional<IInputInteraction> beginDrag(Screen ignoredScreen, UserInput input) {
      IClientConfig clientConfig = Internal.getClientConfigs().getClientConfig();
      if (!(Boolean)clientConfig.dragToRearrangeBookmarksEnabled().get()) {
         this.stopDrag();
         return Optional.empty();
      } else {
         Minecraft minecraft = Minecraft.getInstance();
         LocalPlayer player = minecraft.player;
         return player == null
            ? Optional.empty()
            : this.bookmarkOverlay
               .getDraggableIngredientUnderMouse(input.getMouseX(), input.getMouseY())
               .findFirst()
               .flatMap(
                  clicked -> {
                     ItemStack mouseItem = player.containerMenu.getCarried();
                     return mouseItem.isEmpty() && this.startDrag((IDraggableIngredientInternal<?>)clicked, input)
                        ? Optional.of(MouseDrag.forIngredient(this::finishDrag, this::stopDrag))
                        : Optional.empty();
                  }
               );
      }
   }

   private void finishDrag(UserInput input) {
      if (this.bookmarkDrag != null) {
         this.bookmarkDrag.complete(input);
         this.bookmarkDrag = null;
      }
   }
}
