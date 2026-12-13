package mezz.jei.gui.recipes;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.buttons.IButtonState;
import mezz.jei.api.gui.buttons.IIconButtonController;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.runtime.IJeiKeyMapping;
import mezz.jei.common.Internal;
import mezz.jei.common.gui.JeiGuiColors;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.common.gui.textures.Textures;
import mezz.jei.common.input.keys.JeiKeyModifier;
import mezz.jei.common.transfer.RecipeTransferErrorInternal;
import mezz.jei.common.transfer.RecipeTransferService;
import mezz.jei.common.transfer.RecipeTransferUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

public class RecipeTransferButtonController implements IIconButtonController {
   private final IRecipeLayoutDrawable<?> recipeLayout;
   private final RecipeTransferService recipeTransferService;
   private final Supplier<@Nullable AbstractContainerScreen<?>> screenSupplier;
   private final BooleanSupplier maxTransferSupplier;
   private final Runnable onSuccessfulTransfer;
   private final boolean showButtonShortcuts;
   private @Nullable IRecipeTransferError recipeTransferError;

   public RecipeTransferButtonController(IRecipeLayoutDrawable<?> recipeLayout, RecipesGui recipesGui, RecipeTransferService recipeTransferService) {
      this(recipeLayout, recipeTransferService, recipesGui::getParentContainerScreen, () -> Minecraft.getInstance().hasShiftDown(), recipesGui::onClose, true);
   }

   public static RecipeTransferButtonController createForPinnedRecipe(IRecipeLayoutDrawable<?> recipeLayout, RecipeTransferService recipeTransferService) {
      RecipeTransferButtonController.PinnedTransferState transferState = new RecipeTransferButtonController.PinnedTransferState();
      return new RecipeTransferButtonController(
         recipeLayout,
         recipeTransferService,
         RecipeTransferButtonController::getCurrentContainerScreen,
         transferState::shouldTransferMax,
         transferState::onSuccessfulTransfer,
         false
      );
   }

   private RecipeTransferButtonController(
      IRecipeLayoutDrawable<?> recipeLayout,
      RecipeTransferService recipeTransferService,
      Supplier<@Nullable AbstractContainerScreen<?>> screenSupplier,
      BooleanSupplier maxTransferSupplier,
      Runnable onSuccessfulTransfer,
      boolean showButtonShortcuts
   ) {
      this.recipeLayout = recipeLayout;
      this.recipeTransferService = recipeTransferService;
      this.screenSupplier = screenSupplier;
      this.maxTransferSupplier = maxTransferSupplier;
      this.onSuccessfulTransfer = onSuccessfulTransfer;
      this.showButtonShortcuts = showButtonShortcuts;
   }

   private static @Nullable AbstractContainerScreen<?> getCurrentContainerScreen() {
      return Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?> containerScreen ? containerScreen : null;
   }

   @Override
   public void initState(IButtonState state) {
      Textures textures = Internal.getTextures();
      state.setIcon(textures.getRecipeTransfer());
      this.updateState(state);
   }

   @Override
   public void updateState(IButtonState state) {
      IRecipeTransferError recipeTransferError = this.updateRecipeTransferError();
      updateStateForTransferError(state, recipeTransferError);
   }

   public @Nullable IRecipeTransferError updateRecipeTransferError() {
      Player player = Minecraft.getInstance().player;
      AbstractContainerScreen<?> parentScreen = this.screenSupplier.get();
      if (parentScreen != null && player != null) {
         this.recipeTransferError = this.recipeTransferService.getTransferRecipeError(parentScreen, this.recipeLayout, player).orElse(null);
      } else {
         this.recipeTransferError = RecipeTransferErrorInternal.INSTANCE;
      }

      return this.recipeTransferError;
   }

   static void updateStateForTransferError(IButtonState state, @Nullable IRecipeTransferError recipeTransferError) {
      if (recipeTransferError != null && !recipeTransferError.getType().allowsTransfer) {
         state.setActive(false);
         IRecipeTransferError.Type type = recipeTransferError.getType();
         state.setVisible(type == IRecipeTransferError.Type.USER_FACING);
      } else {
         state.setActive(true);
         state.setVisible(true);
      }
   }

   @Override
   public boolean onPress(IJeiUserInput input) {
      boolean maxTransfer = this.maxTransferSupplier.getAsBoolean();
      return this.transferRecipe(maxTransfer, input.isSimulate());
   }

   public boolean transferRecipe(boolean maxTransfer, boolean simulate) {
      LocalPlayer player = Minecraft.getInstance().player;
      AbstractContainerScreen<?> parentScreen = this.screenSupplier.get();
      if (parentScreen == null || player == null) {
         return false;
      } else if (simulate) {
         IRecipeTransferError recipeTransferError = this.recipeTransferService.getTransferRecipeError(parentScreen, this.recipeLayout, player).orElse(null);
         return recipeTransferError == null || recipeTransferError.getType().allowsTransfer;
      } else if (this.recipeTransferService.transferRecipe(parentScreen, this.recipeLayout, player, maxTransfer)) {
         this.onSuccessfulTransfer.run();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void getTooltips(ITooltipBuilder tooltip) {
      getTooltips(this.recipeTransferError, tooltip);
      if (this.showButtonShortcuts && (this.recipeTransferError == null || this.recipeTransferError.getType().allowsTransfer)) {
         IJeiKeyMapping leftClick = Internal.getKeyMappings().getLeftClick();
         tooltip.addKeyUsageComponent("jei.tooltip.bookmarks.tooltips.transfer.usage", leftClick);
         tooltip.add(
            JeiTooltip.createKeyUsageComponent(
               "jei.tooltip.bookmarks.tooltips.transfer.max.usage", JeiKeyModifier.SHIFT.getCombinedName(leftClick.getTranslatedKeyMessage()).copy()
            )
         );
      }
   }

   static void getTooltips(@Nullable IRecipeTransferError recipeTransferError, ITooltipBuilder tooltip) {
      RecipeTransferUtil.addTransferRecipeTooltip(recipeTransferError, tooltip);
   }

   @Override
   public void drawExtras(GuiGraphicsExtractor guiGraphics, Rect2i buttonArea, int mouseX, int mouseY, float partialTicks) {
      IRecipeTransferError recipeTransferError = this.recipeTransferError;
      if (recipeTransferError != null) {
         if (recipeTransferError.getType() == IRecipeTransferError.Type.COSMETIC) {
            int color = recipeTransferError.getButtonHighlightColor();
            if (color == -2130729728) {
               color = JeiGuiColors.getColor(JeiGuiColors.GuiColor.RECIPE_TRANSFER_BUTTON_HIGHLIGHT);
            }

            guiGraphics.fill(buttonArea.getX(), buttonArea.getY(), buttonArea.getX() + buttonArea.getWidth(), buttonArea.getY() + buttonArea.getHeight(), color);
         }

         if (buttonArea.contains(mouseX, mouseY)) {
            IRecipeSlotsView recipeSlotsView = this.recipeLayout.getRecipeSlotsView();
            Rect2i recipeRect = this.recipeLayout.getRect();
            Matrix3x2fStack poseStack = guiGraphics.pose();
            runWithRestoredPose(
               poseStack, () -> recipeTransferError.showError(guiGraphics, mouseX, mouseY, recipeSlotsView, recipeRect.getX(), recipeRect.getY())
            );
         }
      }
   }

   static void runWithRestoredPose(Matrix3x2fStack poseStack, Runnable action) {
      poseStack.pushMatrix();

      try {
         action.run();
      } finally {
         poseStack.popMatrix();
      }
   }

   public @Nullable IRecipeTransferError getRecipeTransferError() {
      return this.recipeTransferError;
   }

   public int getMissingCountHint() {
      return getMissingCountHint(this.recipeTransferError);
   }

   static int getMissingCountHint(@Nullable IRecipeTransferError recipeTransferError) {
      return recipeTransferError == null ? 0 : recipeTransferError.getMissingCountHint();
   }

   private static class PinnedTransferState {
      private boolean transferred;

      public boolean shouldTransferMax() {
         return this.transferred;
      }

      public void onSuccessfulTransfer() {
         this.transferred = true;
      }
   }
}
