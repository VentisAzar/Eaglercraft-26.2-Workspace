package squeek.appleskin.client;

import java.util.ArrayList;
import java.util.List;
import me.shedaniel.rei.api.client.entry.renderer.EntryRendererRegistry;
import me.shedaniel.rei.api.client.gui.widgets.Tooltip.Entry;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.common.entry.type.VanillaEntryTypes;

public class REITooltipPlugin implements REIClientPlugin {
   public void registerEntryRenderers(EntryRendererRegistry registry) {
      registry.transformTooltip(VanillaEntryTypes.ITEM, (itemstack, mouse, tooltip) -> {
         if (tooltip == null) {
            return null;
         }

         List<Entry> foodComponents = new ArrayList<>();

         for (Entry entry : tooltip.entries()) {
            if (entry.isText() && entry.getAsText() instanceof TooltipOverlayHandler.FoodOverlayTextComponent) {
               foodComponents.add(entry);
            }
         }

         for (Entry entry : foodComponents) {
            tooltip.entries().remove(entry);
            tooltip.add(((TooltipOverlayHandler.FoodOverlayTextComponent)entry.getAsText()).foodOverlay);
         }

         return tooltip;
      });
   }
}
