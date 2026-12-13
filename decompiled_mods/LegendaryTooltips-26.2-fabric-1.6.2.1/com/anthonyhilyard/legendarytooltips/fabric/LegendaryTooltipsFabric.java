package com.anthonyhilyard.legendarytooltips.fabric;

import com.anthonyhilyard.legendarytooltips.LegendaryTooltips;
import net.fabricmc.api.ModInitializer;

public final class LegendaryTooltipsFabric implements ModInitializer {
   public void onInitialize() {
      LegendaryTooltips.init();
   }
}
