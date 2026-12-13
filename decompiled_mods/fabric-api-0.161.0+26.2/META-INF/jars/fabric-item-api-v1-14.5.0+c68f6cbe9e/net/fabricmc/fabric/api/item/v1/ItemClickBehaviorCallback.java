package net.fabricmc.fabric.api.item.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.util.EventResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

@FunctionalInterface
public interface ItemClickBehaviorCallback {
   Event<ItemClickBehaviorCallback> EVENT = EventFactory.createArrayBacked(
      ItemClickBehaviorCallback.class, callbacks -> (hoveredItem, hoveredSlot, itemHeldByCursor, slotHeldByCursor, clickAction, player) -> {
         for (ItemClickBehaviorCallback callback : callbacks) {
            EventResult result = callback.onItemClickBehavior(hoveredItem, hoveredSlot, itemHeldByCursor, slotHeldByCursor, clickAction, player);
            if (result != EventResult.PASS) {
               return result;
            }
         }

         return EventResult.PASS;
      }
   );

   EventResult onItemClickBehavior(ItemStack var1, Slot var2, ItemStack var3, SlotAccess var4, ClickAction var5, Player var6);
}
