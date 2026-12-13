package cc.cassian.mru.compat;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.slot.SlotEntryReference;
import java.util.function.Consumer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class AccessoriesCompat {
   public static void checkForImportantAccessories(Player player, Consumer<ItemStack> isImportantItemOrContainer) {
      AccessoriesCapability capability = AccessoriesCapability.get(player);
      if (capability != null) {
         for (SlotEntryReference slotEntryReference : capability.getAllEquipped()) {
            isImportantItemOrContainer.accept(slotEntryReference.stack());
         }
      }
   }
}
