package mezz.jei.common.input;

import com.mojang.blaze3d.platform.MacosUtil;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.network.chat.Component;

public final class KeyNameUtil {
   private KeyNameUtil() {
   }

   public static Component getKeyDisplayName(Key key) {
      if (key.getType() == Type.MOUSE) {
         int value = key.getValue();
         if (value == 0) {
            return Component.translatable("jei.key.mouse.left");
         }

         if (value == 1) {
            return Component.translatable("jei.key.mouse.right");
         }
      }

      if (key.getType() != Type.KEYSYM) {
         return key.getDisplayName();
      }

      int value = key.getValue();
      if (!MacosUtil.IS_MACOS || value != 343 && value != 347) {
         return (Component)(switch (value) {
            case 340, 344 -> Component.translatable("jei.key.modifier.shift");
            case 341, 345 -> Component.translatable("jei.key.modifier.control");
            case 342, 346 -> Component.translatable("jei.key.modifier.alt");
            default -> key.getDisplayName();
         });
      } else {
         return Component.translatable("jei.key.modifier.command");
      }
   }
}
