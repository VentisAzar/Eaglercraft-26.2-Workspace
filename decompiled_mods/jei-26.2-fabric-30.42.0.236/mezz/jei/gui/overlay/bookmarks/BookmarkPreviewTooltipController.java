package mezz.jei.gui.overlay.bookmarks;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import mezz.jei.common.Internal;
import mezz.jei.common.input.IGuiInputLayer;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.transfer.RecipeTransferService;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.input.IDraggableIngredientInternal;
import mezz.jei.gui.input.IPinnedTooltipHolder;
import mezz.jei.gui.input.IRecipeFocusSource;
import mezz.jei.gui.input.InputArea;
import mezz.jei.gui.input.PinnedTooltipManager;
import mezz.jei.gui.overlay.elements.RecipeBookmarkElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

public class BookmarkPreviewTooltipController implements IGuiInputLayer, IPinnedTooltipHolder, IRecipeFocusSource {
   private final BookmarkOverlay bookmarkOverlay;
   private final RecipeTransferService recipeTransferService;
   private @Nullable BookmarkPreviewTooltip activeTooltip;
   private @Nullable Screen lastScreen;

   public BookmarkPreviewTooltipController(BookmarkOverlay bookmarkOverlay, RecipeTransferService recipeTransferService) {
      this.bookmarkOverlay = bookmarkOverlay;
      this.recipeTransferService = recipeTransferService;
   }

   InputArea createInputArea() {
      return InputArea.builder("Bookmark tooltip", this).blockUnhandledMouseInput().controls(this).build();
   }

   public boolean isVisible() {
      return this.activeTooltip != null;
   }

   boolean isActive(BookmarkPreviewTooltip tooltip) {
      return this.activeTooltip == tooltip;
   }

   @Override
   public void hide() {
      if (this.activeTooltip != null) {
         this.activeTooltip = null;
         PinnedTooltipManager.closed(this);
      }
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      BookmarkPreviewTooltip activeTooltip = this.activeTooltip;
      return activeTooltip != null && activeTooltip.isMouseOver(mouseX, mouseY);
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      BookmarkPreviewTooltip activeTooltip = this.activeTooltip;
      if (activeTooltip != null) {
         PinnedTooltipManager.draw(this, () -> activeTooltip.draw(guiGraphics, mouseX, mouseY));
      }
   }

   @Override
   public void update(double mouseX, double mouseY) {
      if (Internal.getKeyMappings().getPauseRecipeCycling().isDown() && this.bookmarkOverlay.isListDisplayed()) {
         Minecraft minecraft = Minecraft.getInstance();
         Screen screen = minecraft.gui.screen();
         if (screen != this.lastScreen) {
            this.lastScreen = screen;
            this.hide();
         } else {
            BookmarkPreviewTooltip activeTooltip = this.activeTooltip;
            if (activeTooltip == null) {
               this.open(mouseX, mouseY);
            } else if (!activeTooltip.isSourceVisible()) {
               this.hide();
            } else {
               activeTooltip.update();
            }
         }
      } else {
         this.hide();
      }
   }

   private void open(double mouseX, double mouseY) {
      this.bookmarkOverlay
         .getPreviewSourcesUnderMouse(mouseX, mouseY)
         .<BookmarkPreviewTooltip>mapMulti(
            (source, consumer) -> {
               if (source.ingredient().getElement() instanceof RecipeBookmarkElement<?, ?> element) {
                  element.getInteractivePreview()
                     .map(
                        component -> new BookmarkPreviewTooltip(
                           this,
                           element,
                           source::isPresentAndVisible,
                           (PreviewTooltipComponent<?>)component,
                           this.recipeTransferService,
                           (int)mouseX,
                           (int)mouseY
                        )
                     )
                     .ifPresent((Consumer<? super BookmarkPreviewTooltip>)consumer);
               }
            }
         )
         .findFirst()
         .ifPresent(tooltip -> {
            this.hide();
            this.activeTooltip = tooltip;
            PinnedTooltipManager.opened(this);
         });
   }

   @Override
   public Stream<IClickableIngredientInternal<?>> getIngredientUnderMouse(double mouseX, double mouseY) {
      BookmarkPreviewTooltip activeTooltip = this.activeTooltip;
      return activeTooltip == null ? Stream.empty() : activeTooltip.getIngredientUnderMouse(mouseX, mouseY);
   }

   @Override
   public Stream<IDraggableIngredientInternal<?>> getDraggableIngredientUnderMouse(double mouseX, double mouseY) {
      return Stream.empty();
   }

   @Override
   public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keyBindings) {
      BookmarkPreviewTooltip activeTooltip = this.activeTooltip;
      return activeTooltip == null ? Optional.empty() : activeTooltip.beginInput(screen, input, keyBindings);
   }
}
