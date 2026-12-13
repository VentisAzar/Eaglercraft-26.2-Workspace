package mezz.jei.gui.recipes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.buttons.IIconButtonController;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.advanced.IRecipeButtonControllerFactory;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.runtime.IJeiKeyMapping;
import mezz.jei.common.Internal;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.handlers.InputGroup;
import mezz.jei.common.input.interaction.ApiInputAdapter;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.InputAction;
import mezz.jei.common.input.interaction.ReleaseInsideBounds;
import mezz.jei.common.transfer.RecipeTransferService;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.bookmarks.BookmarkList;
import mezz.jei.gui.bookmarks.RecipeBookmark;
import mezz.jei.gui.elements.IconButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class RecipeLayoutWithButtons<R> implements IRecipeLayoutWithButtons<R> {
   private final IRecipeLayoutDrawable<R> recipeLayout;
   private final RecipeTransferButtonController transferButton;
   private final @Nullable RecipeBookmark<?, ?> recipeBookmark;
   private final List<IconButton> buttons;

   public static <T> IRecipeLayoutWithButtons<T> create(
      IRecipeLayoutDrawable<T> recipeLayoutDrawable,
      @Nullable RecipeBookmark<?, ?> recipeBookmark,
      BookmarkList bookmarks,
      RecipesGui recipesGui,
      RecipeTransferService recipeTransferService,
      List<IRecipeButtonControllerFactory> extraButtonControllerFactories
   ) {
      RecipeTransferButtonController transferButton = new RecipeTransferButtonController(recipeLayoutDrawable, recipesGui, recipeTransferService);
      RecipeBookmarkButtonController bookmarkButton = new RecipeBookmarkButtonController(bookmarks, recipeBookmark);
      List<IconButton> buttons = new ArrayList<>();
      buttons.add(new IconButton(transferButton));
      buttons.add(new IconButton(bookmarkButton));

      for (IRecipeButtonControllerFactory buttonControllerFactory : extraButtonControllerFactories) {
         IIconButtonController buttonController = buttonControllerFactory.createButtonController(recipeLayoutDrawable);
         if (buttonController != null) {
            buttons.add(new IconButton(buttonController));
         }
      }

      return new RecipeLayoutWithButtons<>(recipeLayoutDrawable, transferButton, recipeBookmark, buttons);
   }

   private RecipeLayoutWithButtons(
      IRecipeLayoutDrawable<R> recipeLayout,
      RecipeTransferButtonController transferButton,
      @Nullable RecipeBookmark<?, ?> recipeBookmark,
      List<IconButton> buttons
   ) {
      this.recipeLayout = recipeLayout;
      this.transferButton = transferButton;
      this.recipeBookmark = recipeBookmark;
      this.buttons = buttons;
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
      this.recipeLayout.drawRecipe(guiGraphics, mouseX, mouseY);
      if (this.isMouseOverNonSlotLayout(mouseX, mouseY)) {
         this.drawRecipeTransferError(guiGraphics, mouseX, mouseY);
      }

      for (IconButton button : this.buttons) {
         if (button.isVisible()) {
            button.draw(guiGraphics, mouseX, mouseY, partialTicks);
         }
      }
   }

   private void drawRecipeTransferError(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      IRecipeTransferError recipeTransferError = this.transferButton.getRecipeTransferError();
      if (recipeTransferError != null && recipeTransferError.getType().allowsTransfer) {
         Rect2i recipeRect = this.recipeLayout.getRect();
         IRecipeSlotsView recipeSlotsView = this.recipeLayout.getRecipeSlotsView();
         RecipeTransferButtonController.runWithRestoredPose(
            guiGraphics.pose(), () -> recipeTransferError.showError(guiGraphics, mouseX, mouseY, recipeSlotsView, recipeRect.getX(), recipeRect.getY())
         );
      }
   }

   private boolean isMouseOverNonSlotLayout(int mouseX, int mouseY) {
      return this.recipeLayout.isMouseOver(mouseX, mouseY) && this.recipeLayout.getSlotUnderMouse(mouseX, mouseY).isEmpty();
   }

   private ImmutableRect2i getAbsoluteButtonArea(int buttonIndex) {
      Rect2i recipeLayoutRect = this.recipeLayout.getRect();
      Rect2i buttonArea = this.recipeLayout.getSideButtonArea(buttonIndex);
      return new ImmutableRect2i(
         buttonArea.getX() + recipeLayoutRect.getX(), buttonArea.getY() + recipeLayoutRect.getY(), buttonArea.getWidth(), buttonArea.getHeight()
      );
   }

   @Override
   public void updateBounds(int recipeXOffset, int recipeYOffset) {
      Rect2i rectWithBorder = this.recipeLayout.getRectWithBorder();
      Rect2i rect = this.recipeLayout.getRect();
      this.recipeLayout.setPosition(recipeXOffset - rectWithBorder.getX() + rect.getX(), recipeYOffset - rectWithBorder.getY() + rect.getY());
      int i = 0;

      for (IconButton button : this.buttons) {
         if (button.isVisible()) {
            ImmutableRect2i buttonArea = this.getAbsoluteButtonArea(i);
            if (buttonArea.getWidth() * buttonArea.getHeight() > 0) {
               button.updateBounds(buttonArea);
            }

            i++;
         }
      }
   }

   @Override
   public int totalWidth() {
      Rect2i area = this.recipeLayout.getRect();
      Rect2i areaWithBorder = this.recipeLayout.getRectWithBorder();
      int leftBorderWidth = area.getX() - areaWithBorder.getX();
      int rightAreaWidth = areaWithBorder.getWidth() - leftBorderWidth;
      int i = 0;

      for (IconButton button : this.buttons) {
         if (button.isVisible()) {
            Rect2i buttonArea = this.recipeLayout.getSideButtonArea(i);
            int buttonRight = buttonArea.getX() + buttonArea.getWidth();
            rightAreaWidth = Math.max(buttonRight, rightAreaWidth);
            i++;
         }
      }

      return leftBorderWidth + rightAreaWidth;
   }

   @Override
   public IInputTarget createUserInputHandler() {
      List<IInputTarget> inputHandlers = new ArrayList<>();

      for (IconButton button : this.buttons) {
         inputHandlers.add(button.createInputHandler());
      }

      inputHandlers.add(new RecipeLayoutWithButtons.RecipeLayoutInputTarget<>(this.transferButton, this.recipeLayout));
      return new InputGroup("RecipeLayoutWithButtons", inputHandlers);
   }

   @Override
   public void tick() {
      this.recipeLayout.tick();

      for (IconButton button : this.buttons) {
         button.tick();
      }
   }

   @Override
   public IRecipeLayoutDrawable<R> getRecipeLayout() {
      return this.recipeLayout;
   }

   @Override
   public @Nullable RecipeBookmark<?, ?> getRecipeBookmark() {
      return this.recipeBookmark;
   }

   @Override
   public void drawTooltips(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      for (IconButton button : this.buttons) {
         if (button.isVisible() && button.isMouseOver(mouseX, mouseY)) {
            button.drawTooltips(guiGraphics, mouseX, mouseY);
            return;
         }
      }

      if (this.isMouseOverNonSlotLayout(mouseX, mouseY)) {
         this.drawRecipeTransferTooltip(guiGraphics, mouseX, mouseY);
      }
   }

   private void drawRecipeTransferTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      IInternalKeyMappings keyMappings = Internal.getKeyMappings();
      IJeiKeyMapping transferRecipeGui = keyMappings.getTransferRecipeGui();
      IJeiKeyMapping maxTransferRecipeGui = keyMappings.getMaxTransferRecipeGui();
      if (!transferRecipeGui.isUnbound() || !maxTransferRecipeGui.isUnbound()) {
         IRecipeTransferError recipeTransferError = this.transferButton.getRecipeTransferError();
         if (recipeTransferError == null || recipeTransferError.getType().allowsTransfer) {
            JeiTooltip tooltip = new JeiTooltip();
            if (!transferRecipeGui.isUnbound()) {
               tooltip.addKeyUsageComponent("jei.tooltip.bookmarks.tooltips.transfer.usage", transferRecipeGui);
            }

            if (!maxTransferRecipeGui.isUnbound()) {
               tooltip.addKeyUsageComponent("jei.tooltip.bookmarks.tooltips.transfer.max.usage", maxTransferRecipeGui);
            }

            tooltip.draw(guiGraphics, mouseX, mouseY);
         }
      }
   }

   @Override
   public int getMissingCountHint() {
      return this.transferButton.getMissingCountHint();
   }

   private record RecipeLayoutInputTarget<R>(RecipeTransferButtonController transferButton, IRecipeLayoutDrawable<R> recipeLayout) implements IInputTarget {
      @Override
      public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keyBindings) {
         if (!this.recipeLayout.isMouseOver(input.getMouseX(), input.getMouseY())) {
            return Optional.empty();
         }

         Optional<IInputInteraction> extension = ApiInputAdapter.beginInput(screen, input, keyBindings, this.recipeLayout.getInputHandler());
         if (extension.isPresent()) {
            return extension.map(interaction -> new ReleaseInsideBounds(interaction, this.recipeLayout::isMouseOver));
         }

         if (input.is(keyBindings.getCopyRecipeId())) {
            return Optional.of(InputAction.run(this::copyRecipeId).within(this.recipeLayout::isMouseOver));
         }

         if (this.recipeLayout.getSlotUnderMouse(input.getMouseX(), input.getMouseY()).isEmpty()) {
            boolean transferOnce = input.is(keyBindings.getTransferRecipeGui());
            boolean transferMax = input.is(keyBindings.getMaxTransferRecipeGui());
            if ((transferOnce || transferMax) && this.transferButton.transferRecipe(transferMax, true)) {
               return Optional.of(
                  InputAction.run(() -> this.transferButton.transferRecipe(transferMax, false))
                     .within((x, y) -> this.recipeLayout.isMouseOver(x, y) && this.recipeLayout.getSlotUnderMouse(x, y).isEmpty())
               );
            }
         }

         return Optional.empty();
      }

      private void copyRecipeId() {
         Minecraft minecraft = Minecraft.getInstance();
         LocalPlayer player = minecraft.player;
         IRecipeCategory<R> recipeCategory = this.recipeLayout.getRecipeCategory();
         R recipe = this.recipeLayout.getRecipe();
         List<Identifier> sourceRecipeIds = recipeCategory.getSourceRecipeIds(recipe);
         if (sourceRecipeIds.isEmpty()) {
            MutableComponent message = Component.translatable("jei.message.copy.recipe.id.failure");
            if (player != null) {
               player.sendSystemMessage(message);
            }
         } else {
            String recipeId;
            if (sourceRecipeIds.size() == 1) {
               recipeId = sourceRecipeIds.getFirst().toString();
            } else {
               recipeId = sourceRecipeIds.toString();
            }

            minecraft.keyboardHandler.setClipboard(recipeId);
            MutableComponent message = Component.translatable("jei.message.copy.recipe.id.success", new Object[]{Component.literal(recipeId)});
            if (player != null) {
               player.sendSystemMessage(message);
            }
         }
      }

      @Override
      public boolean scroll(double mouseX, double mouseY, double scrollDeltaX, double scrollDeltaY) {
         return this.recipeLayout.isMouseOver(mouseX, mouseY)
            && this.recipeLayout.getInputHandler().handleMouseScrolled(mouseX, mouseY, scrollDeltaX, scrollDeltaY);
      }
   }
}
