package mezz.jei.library.transfer;

import java.util.Collection;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.common.gui.JeiGuiColors;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;

public class RecipeTransferErrorMissingSlots extends RecipeTransferErrorTooltip {
   private final Collection<IRecipeSlotView> slots;

   public RecipeTransferErrorMissingSlots(Component message, Collection<IRecipeSlotView> slots) {
      super(message);
      this.slots = slots;
   }

   @Override
   public void showError(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, IRecipeSlotsView recipeSlotsView, int recipeX, int recipeY) {
      Matrix3x2fStack poseStack = guiGraphics.pose();
      poseStack.pushMatrix();
      poseStack.translate(recipeX, recipeY);

      for (IRecipeSlotView slot : this.slots) {
         slot.drawHighlight(guiGraphics, JeiGuiColors.getColor(JeiGuiColors.GuiColor.RECIPE_TRANSFER_MISSING_SLOT_HIGHLIGHT));
      }

      poseStack.popMatrix();
   }

   @Override
   public int getMissingCountHint() {
      return this.slots.size();
   }
}
