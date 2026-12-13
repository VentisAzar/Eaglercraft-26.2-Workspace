package com.noxcrew.noxesium.core.fabric.util;

import com.noxcrew.noxesium.core.fabric.mixin.InventoryExt;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class InventoryHelper {
   public static ItemStack getRealSelected(Inventory inventory) {
      return Inventory.isHotbarSlot(inventory.getSelectedSlot())
         ? (ItemStack)((InventoryExt)inventory).getItems().get(inventory.getSelectedSlot())
         : ItemStack.EMPTY;
   }
}
