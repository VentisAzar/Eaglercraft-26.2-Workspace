package mezz.jei.library.plugins.vanilla.gui;

import java.util.List;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.common.Internal;
import mezz.jei.common.gui.InventoryEffectRenderer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;

public final class InventoryEffectRendererGuiHandler implements IGuiContainerHandler<AbstractContainerScreen<?>> {
   @Override
   public List<Rect2i> getGuiExtraAreas(AbstractContainerScreen<?> containerScreen) {
      if (!Internal.getJeiFeatures().getInventoryEffectRendererGuiHandlerEnabled()) {
         return List.of();
      }

      boolean compact = (Boolean)Internal.getClientConfigs().getClientConfig().compactInventoryEffects().get();
      return InventoryEffectRenderer.getEffectAreas(containerScreen, compact).stream().map(area -> area.toMutable()).toList();
   }
}
