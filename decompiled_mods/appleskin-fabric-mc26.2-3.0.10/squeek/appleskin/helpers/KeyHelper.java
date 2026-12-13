package squeek.appleskin.helpers;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import net.minecraft.util.Util.OS;

public class KeyHelper {
   public static boolean isCtrlKeyDown() {
      Window window = Minecraft.getInstance().getWindow();
      boolean isCtrlKeyDown = InputConstants.isKeyDown(window, 341) || InputConstants.isKeyDown(window, 345);
      if (!isCtrlKeyDown && Util.getPlatform() == OS.OSX) {
         isCtrlKeyDown = InputConstants.isKeyDown(window, 343) || InputConstants.isKeyDown(window, 347);
      }

      return isCtrlKeyDown;
   }

   public static boolean isShiftKeyDown() {
      Window window = Minecraft.getInstance().getWindow();
      return InputConstants.isKeyDown(window, 340) || InputConstants.isKeyDown(window, 344);
   }
}
