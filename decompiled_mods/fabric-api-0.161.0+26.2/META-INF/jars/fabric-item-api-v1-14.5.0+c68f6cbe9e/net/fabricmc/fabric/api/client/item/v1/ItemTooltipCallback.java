package net.fabricmc.fabric.api.client.item.v1;

import java.util.List;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;

public interface ItemTooltipCallback {
   Event<ItemTooltipCallback> EVENT = EventFactory.createArrayBacked(ItemTooltipCallback.class, callbacks -> (stack, context, type, lines) -> {
      for (ItemTooltipCallback callback : callbacks) {
         callback.getTooltip(stack, context, type, lines);
      }
   });

   void getTooltip(ItemStack var1, TooltipContext var2, TooltipFlag var3, List<Component> var4);
}
