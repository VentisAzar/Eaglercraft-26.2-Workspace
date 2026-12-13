package mezz.jei.gui.overlay.bookmarks;

import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.common.transfer.RecipeTransferService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

public class PreviewTooltipComponent<R> implements ClientTooltipComponent, TooltipComponent {
   private static final int UPDATE_INTERVAL_MS = 2000;
   private final IRecipeLayoutDrawable<R> drawable;
   private final RecipeTransferService recipeTransferService;
   private @Nullable IRecipeTransferError transferError;
   private long lastUpdateTime = 0L;
   private boolean interactive;
   private int interactiveWidth;
   private double mouseX = -1.0;
   private double mouseY = -1.0;

   public PreviewTooltipComponent(IRecipeLayoutDrawable<R> drawable, RecipeTransferService recipeTransferService) {
      this.drawable = drawable;
      this.recipeTransferService = recipeTransferService;
   }

   public IRecipeLayoutDrawable<R> getRecipeLayout() {
      return this.drawable;
   }

   public void setInteractive(double mouseX, double mouseY, int interactiveWidth) {
      this.interactive = true;
      this.interactiveWidth = interactiveWidth;
      this.mouseX = mouseX;
      this.mouseY = mouseY;
   }

   public void setStatic() {
      this.interactive = false;
      this.interactiveWidth = 0;
   }

   public int getHeight(Font font) {
      return this.drawable.getRect().getHeight() + 10;
   }

   public int getWidth(Font font) {
      int width = this.drawable.getRect().getWidth() + 4;
      return Math.max(width, this.interactiveWidth);
   }

   public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor guiGraphics) {
      if (this.interactive) {
         int mouseX = (int)this.mouseX;
         int mouseY = (int)this.mouseY;
         this.drawable.setPosition(x + 2, y + 5);
         this.drawable.drawRecipe(guiGraphics, mouseX, mouseY);
      } else {
         Matrix3x2fStack pose = guiGraphics.pose();
         pose.pushMatrix();
         pose.translate(x + 2, y + 5);
         this.drawable.setPosition(0, 0);
         this.drawable.drawRecipe(guiGraphics, 0, 0);
         this.drawTransferError(guiGraphics, x, y);
         pose.popMatrix();
      }
   }

   private void drawTransferError(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      this.updateTransferError();
      if (this.transferError != null) {
         Rect2i recipeRect = this.drawable.getRect();
         this.transferError.showError(guiGraphics, mouseX, mouseY, this.drawable.getRecipeSlotsView(), recipeRect.getX(), recipeRect.getY());
      }
   }

   public void tick() {
      this.drawable.tick();
   }

   private void updateTransferError() {
      long currentTime = System.currentTimeMillis();
      if (currentTime - this.lastUpdateTime >= 2000L) {
         this.lastUpdateTime = currentTime;
         Minecraft minecraft = Minecraft.getInstance();
         LocalPlayer player = minecraft.player;
         if (player == null) {
            this.transferError = null;
         } else {
            if (Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?> containerScreen) {
               this.transferError = this.recipeTransferService.getTransferRecipeError(containerScreen, this.drawable, player).orElse(null);
            } else {
               this.transferError = null;
            }
         }
      }
   }
}
