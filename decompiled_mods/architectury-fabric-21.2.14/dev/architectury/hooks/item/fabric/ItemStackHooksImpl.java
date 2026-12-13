package dev.architectury.hooks.item.fabric;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

public class ItemStackHooksImpl {
   public static boolean hasCraftingRemainingItem(ItemStack stack) {
      return !getCraftingRemainingItem(stack).isEmpty();
   }

   public static ItemStack getCraftingRemainingItem(ItemStack stack) {
      ItemStackTemplate remainder = stack.getItem().getCraftingRemainder(stack);
      if (remainder != null) {
         ItemStack remainderStack = remainder.create();
         if (!remainderStack.isEmpty()) {
            return remainderStack;
         }
      }

      return ItemStack.EMPTY;
   }
}
