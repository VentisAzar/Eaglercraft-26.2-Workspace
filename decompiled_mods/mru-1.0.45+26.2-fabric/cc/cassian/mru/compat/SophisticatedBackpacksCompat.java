package cc.cassian.mru.compat;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;

public class SophisticatedBackpacksCompat {
   public static void checkBackpackContents(ItemStack stack, Consumer<ItemStack> function) {
      BackpackWrapper.fromExistingData(stack).ifPresent(backpackWrapper -> {
         InventoryHandler inventory = backpackWrapper.getInventoryHandler();

         for (Object slot : getSlots(inventory)) {
            function.accept(getStack(slot));
         }
      });
   }

   private static ItemStack getStack(Object slot) {
      return ItemStack.EMPTY;
   }

   private static List<Object> getSlots(InventoryHandler inventory) {
      return List.of();
   }
}
