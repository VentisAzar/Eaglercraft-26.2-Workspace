package net.caffeinemc.mods.lithium.api.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.item.ItemStack;

public interface LithiumInventory extends Container {
   NonNullList<ItemStack> getInventoryLithium();

   void setInventoryLithium(NonNullList<ItemStack> var1);

   default void generateLootLithium() {
      if (this instanceof RandomizableContainer) {
         ((RandomizableContainer)this).unpackLootTable(null);
      }

      if (this instanceof ContainerEntity) {
         ((ContainerEntity)this).unpackChestVehicleLootTable(null);
      }
   }
}
