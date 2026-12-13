package cc.cassian.mru.compat;

import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

public class CuriosCompat {
   public static void checkForImportantAccessories(Player player, Consumer<ItemStack> isImportantItemOrContainer) {
      Optional<ICuriosItemHandler> capability = CuriosApi.getCuriosInventory(player);
      if (capability.isPresent()) {
         IItemHandlerModifiable allEquipped = capability.get().getEquippedCurios();

         for (int i = 0; i < allEquipped.getSlots(); i++) {
            isImportantItemOrContainer.accept(allEquipped.getStackInSlot(i));
         }
      }
   }
}
