package dev.imb11.sounds.util;

import java.util.HashSet;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

public class MixinStatics {
   public static Slot CURRENT_SLOT;
   public static Slot DELETE_ITEM_SLOT;
   public static boolean temporarilyDisableInventorySounds = false;
   public static boolean hasOpenedInventorioScreen = false;
   public static final HashSet<Identifier> FOUND_SOUND_EVENTS = new HashSet<>();
   public static ContainerInput previousAction;

   public static boolean isNotSpecialKey(int keycode) {
      return switch (keycode) {
         case 256, 257, 258, 260, 261, 266, 267, 268, 269, 280, 281, 282, 283, 284, 290, 291, 292, 293, 294, 295, 296, 297, 298, 299, 300, 301, 335, 340, 341, 342, 344, 345, 346 -> false;
         default -> true;
      };
   }
}
