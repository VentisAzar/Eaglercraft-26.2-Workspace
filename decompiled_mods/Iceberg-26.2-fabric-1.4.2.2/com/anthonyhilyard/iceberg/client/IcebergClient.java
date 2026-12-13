package com.anthonyhilyard.iceberg.client;

import com.anthonyhilyard.iceberg.events.client.RenderTooltipEvents;
import com.anthonyhilyard.iceberg.util.Tooltips;
import com.mojang.datafixers.util.Either;
import java.util.List;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public class IcebergClient {
   public static void init() {
      Tooltips.TitleBreakComponent.registerFactory();
      RenderTooltipEvents.GATHER.register(IcebergClient::onGatherComponentsEventEnd);
   }

   public static RenderTooltipEvents.GatherResult onGatherComponentsEventEnd(
      ItemStack itemStack, int screenWidth, int screenHeight, List<Either<FormattedText, TooltipComponent>> tooltipElements, int maxWidth, int index
   ) {
      if (tooltipElements.size() > 1) {
         for (int i = 0; i < tooltipElements.size(); i++) {
            if (tooltipElements.get(i).left().isPresent()) {
               tooltipElements.add(i + 1, Either.right(new Tooltips.TitleBreakComponent()));
               break;
            }
         }
      }

      return new RenderTooltipEvents.GatherResult(InteractionResult.PASS, maxWidth, tooltipElements);
   }
}
