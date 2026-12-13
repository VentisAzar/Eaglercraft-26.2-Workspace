package cc.cassian.mru.compat;

import com.tiviacz.travelersbackpack.attachment.AttachmentUtils;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.handler.ItemStackHandler;
import java.util.function.Consumer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class TravelersBackpackCompat {
   public static void checkForImportantAccessories(Player player, Consumer<ItemStack> isImportantItemOrContainer) {
      if (AttachmentUtils.isWearingBackpack(player)) {
         BackpackWrapper backpackWrapper = AttachmentUtils.getBackpackWrapper(player);
         if (backpackWrapper != null) {
            ItemStackHandler inventory = backpackWrapper.getStorage();

            for (int i = 0; i < inventory.getSlots(); i++) {
               isImportantItemOrContainer.accept(inventory.getStackInSlot(i));
            }
         }
      }
   }
}
