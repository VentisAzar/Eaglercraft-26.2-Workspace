package mezz.jei.api.recipe.transfer;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface IRecipeTransferError {
   int DEFAULT_BUTTON_HIGHLIGHT_COLOR = -2130729728;

   IRecipeTransferError.Type getType();

   default int getButtonHighlightColor() {
      return -2130729728;
   }

   default void showError(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, IRecipeSlotsView recipeSlotsView, int recipeX, int recipeY) {
   }

   default void getTooltip(ITooltipBuilder tooltip) {
   }

   default int getMissingCountHint() {
      return -1;
   }

   enum Type {
      INTERNAL(false),
      USER_FACING(false),
      COSMETIC(true);

      public final boolean allowsTransfer;

      Type(boolean allowsTransfer) {
         this.allowsTransfer = allowsTransfer;
      }
   }
}
