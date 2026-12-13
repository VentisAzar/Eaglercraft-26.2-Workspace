package com.anthonyhilyard.legendarytooltips.tooltip;

import com.anthonyhilyard.iceberg.events.client.RegisterTooltipComponentFactoryEvent;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public class PaddingComponent implements TooltipComponent, ClientTooltipComponent {
   private final int height;

   public PaddingComponent(int height) {
      this.height = height;
   }

   public int getHeight(Font font) {
      return this.height;
   }

   public int getWidth(Font font) {
      return 0;
   }

   public static void registerFactory() {
      RegisterTooltipComponentFactoryEvent.EVENT
         .register(
            PaddingComponent.class, (RegisterTooltipComponentFactoryEvent)data -> data instanceof PaddingComponent paddingComponent ? paddingComponent : null
         );
   }
}
