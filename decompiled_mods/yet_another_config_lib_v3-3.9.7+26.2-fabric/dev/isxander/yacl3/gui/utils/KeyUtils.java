package dev.isxander.yacl3.gui.utils;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;

public final class KeyUtils {
   public static boolean hasShiftDown() {
      return isKeyDown(340) || isKeyDown(344);
   }

   public static boolean hasControlDown() {
      return isKeyDown(341) || isKeyDown(345);
   }

   public static boolean isKeyDown(int key) {
      return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key);
   }

   private KeyUtils() {
   }
}
