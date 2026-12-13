package mezz.jei.library.render.batch;

import java.util.List;
import mezz.jei.api.ingredients.rendering.BatchRenderElement;
import mezz.jei.library.render.ItemStackRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public interface IItemStackBatchRenderer {
   void renderBatch(GuiGraphicsExtractor var1, ItemStackRenderer var2, List<BatchRenderElement<ItemStack>> var3);
}
