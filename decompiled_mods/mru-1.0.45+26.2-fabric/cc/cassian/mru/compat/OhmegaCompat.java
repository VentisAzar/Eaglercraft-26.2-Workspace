package cc.cassian.mru.compat;

import com.swacky.ohmega.api.AccessoryHelper;
import com.swacky.ohmega.common.dataattachment.AccessoryContainer;
import java.util.function.Consumer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class OhmegaCompat {
   public static void checkForImportantAccessories(Player player, Consumer<ItemStack> isImportantItemOrContainer) {
      AccessoryContainer container = AccessoryHelper.getContainer(player);
      if (container != null) {
         for (ItemStack slotEntryReference : container.getStacks()) {
            if (slotEntryReference != null && AccessoryHelper.isActive(slotEntryReference)) {
               isImportantItemOrContainer.accept(slotEntryReference);
            }
         }
      }
   }
}
