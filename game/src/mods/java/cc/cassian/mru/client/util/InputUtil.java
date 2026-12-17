package cc.cassian.mru.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;

public class InputUtil {
   public static boolean isLeftClick(MouseButtonEvent mouseButtonEvent) {
      return mouseButtonEvent.button() == 0;
   }

   public static boolean isMiddleClick(MouseButtonEvent mouseButtonEvent) {
      return mouseButtonEvent.button() == 2;
   }

   public static boolean isRightClick(MouseButtonEvent mouseButtonEvent) {
      return mouseButtonEvent.button() == 1;
   }

   public static boolean hasShiftDown() {
      return Minecraft.getInstance().hasShiftDown();
   }

   public static boolean hasControlDown() {
      return Minecraft.getInstance().hasControlDown();
   }

   public static boolean hasAltDown() {
      return Minecraft.getInstance().hasAltDown();
   }
}
