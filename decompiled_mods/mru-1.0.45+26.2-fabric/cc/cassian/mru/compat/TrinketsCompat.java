package cc.cassian.mru.compat;

import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import java.util.function.Consumer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class TrinketsCompat {
   public static void checkForImportantAccessories(Player player, Consumer<ItemStack> isImportantItemOrContainer) {
      TrinketsApi.getAttachment(player).allEquipped(false).stream().<ItemStack>map(TrinketSlotAccess::get).forEach(isImportantItemOrContainer);
   }
}
