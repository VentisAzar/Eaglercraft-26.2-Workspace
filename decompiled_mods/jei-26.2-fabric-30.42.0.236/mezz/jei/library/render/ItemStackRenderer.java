package mezz.jei.library.render;

import java.util.List;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.rendering.BatchRenderElement;
import mezz.jei.common.platform.IPlatformRenderHelper;
import mezz.jei.common.platform.Services;
import mezz.jei.library.render.batch.IItemStackBatchRenderer;
import mezz.jei.library.render.batch.SimpleItemStackBatchRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import org.jspecify.annotations.Nullable;

public class ItemStackRenderer implements IIngredientRenderer<ItemStack> {
   private final IItemStackBatchRenderer batchRenderer = new SimpleItemStackBatchRenderer();

   public void render(GuiGraphicsExtractor guiGraphics, @Nullable ItemStack ingredient) {
      this.render(guiGraphics, ingredient, 0, 0);
   }

   public void render(GuiGraphicsExtractor guiGraphics, @Nullable ItemStack ingredient, int posX, int posY) {
      if (ingredient != null) {
         Minecraft minecraft = Minecraft.getInstance();
         Font font = this.getFontRenderer(minecraft, ingredient);
         guiGraphics.fakeItem(ingredient, posX, posY);
         guiGraphics.itemDecorations(font, ingredient, posX, posY);
      }
   }

   @Override
   public void renderBatch(GuiGraphicsExtractor guiGraphics, List<BatchRenderElement<ItemStack>> batchRenderElements) {
      this.batchRenderer.renderBatch(guiGraphics, this, batchRenderElements);
   }

   @Deprecated(since = "30.26.0", forRemoval = true)
   public List<Component> getTooltip(ItemStack ingredient, TooltipFlag tooltipFlag) {
      Minecraft minecraft = Minecraft.getInstance();
      TooltipContext tooltipContext = TooltipContext.of(minecraft.level);
      return this.getTooltip(ingredient, tooltipContext, minecraft.player, tooltipFlag);
   }

   @Deprecated(since = "30.26.0", forRemoval = true)
   public void getTooltip(ITooltipBuilder tooltip, ItemStack ingredient, TooltipFlag tooltipFlag) {
      Minecraft minecraft = Minecraft.getInstance();
      TooltipContext tooltipContext = TooltipContext.of(minecraft.level);
      this.getTooltip(tooltip, ingredient, tooltipContext, minecraft.player, tooltipFlag);
   }

   public List<Component> getTooltip(ItemStack ingredient, TooltipContext tooltipContext, @Nullable Player player, TooltipFlag tooltipFlag) {
      return ingredient.getTooltipLines(tooltipContext, player, tooltipFlag);
   }

   public Font getFontRenderer(Minecraft minecraft, ItemStack ingredient) {
      IPlatformRenderHelper renderHelper = Services.PLATFORM.getRenderHelper();
      return renderHelper.getFontRenderer(minecraft, ingredient);
   }

   @Override
   public int getWidth() {
      return 16;
   }

   @Override
   public int getHeight() {
      return 16;
   }
}
