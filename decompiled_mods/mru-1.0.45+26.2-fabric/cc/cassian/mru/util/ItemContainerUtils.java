package cc.cassian.mru.util;

import cc.cassian.mru.compat.AccessoriesCompat;
import cc.cassian.mru.compat.CuriosCompat;
import cc.cassian.mru.compat.ModCompat;
import cc.cassian.mru.compat.OhmegaCompat;
import cc.cassian.mru.compat.SatchelsCompat;
import cc.cassian.mru.compat.SophisticatedBackpacksCompat;
import cc.cassian.mru.compat.TravelersBackpackCompat;
import cc.cassian.mru.compat.TrinketsCompat;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

public class ItemContainerUtils {
   public static void checkPlayerForImportantItems(
      Player player, Consumer<ItemStack> isImportantItem, boolean checkContainers, boolean checkContainersForContainers
   ) {
      Consumer<ItemStack> isImportantItemOrContainer;
      if (checkContainers) {
         isImportantItemOrContainer = isImportantItem.andThen(p -> isImportantItemOrContainer(p, isImportantItem, checkContainersForContainers));
      } else {
         isImportantItemOrContainer = isImportantItem;
      }

      for (EquipmentSlot value : EquipmentSlot.values()) {
         isImportantItemOrContainer.accept(player.getItemBySlot(value));
      }

      if (ModCompat.ACCESSORIES) {
         AccessoriesCompat.checkForImportantAccessories(player, isImportantItemOrContainer);
      }

      if (ModCompat.CURIOS) {
         CuriosCompat.checkForImportantAccessories(player, isImportantItemOrContainer);
      }

      if (ModCompat.TRINKETS_UPDATED) {
         TrinketsCompat.checkForImportantAccessories(player, isImportantItemOrContainer);
      }

      if (ModCompat.OHMEGA) {
         OhmegaCompat.checkForImportantAccessories(player, isImportantItemOrContainer);
      }

      if (ModCompat.TRAVELERS_BACKPACK) {
         TravelersBackpackCompat.checkForImportantAccessories(player, isImportantItemOrContainer);
      }

      checkInventoryForStack(player.getInventory(), isImportantItemOrContainer, checkContainersForContainers);
   }

   public static void findImportantContainerContents(ItemStack container, Consumer<ItemStack> isImportantItemOrContainer, boolean searchContainersForContainers) {
      for (ItemStack itemStack : getContainerContents(container).toList()) {
         if (searchContainersForContainers) {
            isImportantItemOrContainer(itemStack, isImportantItemOrContainer, true);
         } else {
            isImportantItem(itemStack, isImportantItemOrContainer);
         }
      }
   }

   public static boolean checkInventoryForItem(Inventory inventory, Item item, boolean value) {
      return value ? true : checkInventoryForStack(inventory, item) != ItemStack.EMPTY;
   }

   public static void checkInventoryForStack(Inventory inventory, Consumer<ItemStack> isImportantItemOrContainer, boolean searchContainersForContainers) {
      for (ItemStack stack : items(inventory)) {
         isImportantItem(stack, isImportantItemOrContainer);
         if (isContainer(stack)) {
            findImportantContainerContents(stack, isImportantItemOrContainer, searchContainersForContainers);
         }
      }
   }

   private static void isImportantItem(ItemStack stack, Consumer<ItemStack> isImportantItemOrContainer) {
      isImportantItemOrContainer.accept(stack);
   }

   public static void isImportantItemOrContainer(ItemStack stack, Consumer<ItemStack> isImportantItemOrContainer, boolean searchContainersForContainers) {
      isImportantItem(stack, isImportantItemOrContainer);
      if (isContainer(stack)) {
         findImportantContainerContents(stack, isImportantItemOrContainer, searchContainersForContainers);
      }

      if (ModCompat.SOPHISTICATED_BACKPACKS) {
         SophisticatedBackpacksCompat.checkBackpackContents(stack, isImportantItemOrContainer);
      }
   }

   public static ItemStack checkInventoryForStack(Inventory inventory, Item item) {
      for (ItemStack stack : items(inventory)) {
         if (stack.is(item)) {
            return stack;
         }

         if (item != null && stack.is(item)) {
            return stack;
         }

         if (isContainer(stack)) {
            for (ItemStack content : getContainerContents(stack).toList()) {
               if (item != null && content.is(item)) {
                  return content;
               }
            }
         }
      }

      return ItemStack.EMPTY;
   }

   public static boolean isContainer(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      } else {
         DataComponentMap components = stack.getComponents();
         if (components.has(DataComponents.BUNDLE_CONTENTS)) {
            return true;
         } else if (components.has(DataComponents.CONTAINER)) {
            return true;
         } else {
            return ModCompat.SATCHELS && SatchelsCompat.isSatchel(components) ? true : true;
         }
      }
   }

   public static Stream<ItemStack> getContainerContents(ItemStack stack) {
      if (!isContainer(stack)) {
         return Stream.empty();
      }

      DataComponentMap components = stack.getComponents();
      if (components.has(DataComponents.BUNDLE_CONTENTS)) {
         BundleContents bundleContents = (BundleContents)components.get(DataComponents.BUNDLE_CONTENTS);
         if (bundleContents != null) {
            return bundleContents.itemCopyStream();
         }
      } else if (components.has(DataComponents.CONTAINER)) {
         ItemContainerContents containerContents = (ItemContainerContents)components.get(DataComponents.CONTAINER);
         if (containerContents != null) {
            return containerContents.allItemsCopyStream();
         }
      } else if (ModCompat.SATCHELS) {
         return SatchelsCompat.getContents(components);
      }

      return Stream.empty();
   }

   public static List<ItemStack> items(Inventory inventory) {
      return inventory.getNonEquipmentItems();
   }
}
