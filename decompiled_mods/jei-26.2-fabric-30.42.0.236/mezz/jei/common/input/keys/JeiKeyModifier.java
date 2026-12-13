package mezz.jei.common.input.keys;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.network.chat.Component;

public enum JeiKeyModifier {
   CONTROL {
      @Override
      public boolean isActive(JeiKeyConflictContext context) {
         Minecraft minecraft = Minecraft.getInstance();
         return minecraft.hasControlDown();
      }

      @Override
      public Component getCombinedName(Component component) {
         return Component.translatable("jei.key.combo.control", new Object[]{component});
      }
   },
   CONTROL_OR_COMMAND {
      @Override
      public boolean isActive(JeiKeyConflictContext context) {
         if (!InputQuirks.REPLACE_CTRL_KEY_WITH_CMD_KEY) {
            return CONTROL.isActive(context);
         }

         Minecraft minecraft = Minecraft.getInstance();
         Window window = minecraft.getWindow();
         return InputConstants.isKeyDown(window, 343) || InputConstants.isKeyDown(window, 347);
      }

      @Override
      public Component getCombinedName(Component component) {
         return (Component)(InputQuirks.REPLACE_CTRL_KEY_WITH_CMD_KEY
            ? Component.translatable("jei.key.combo.command", new Object[]{component})
            : CONTROL.getCombinedName(component));
      }
   },
   SHIFT {
      @Override
      public boolean isActive(JeiKeyConflictContext context) {
         Minecraft minecraft = Minecraft.getInstance();
         return minecraft.hasShiftDown();
      }

      @Override
      public Component getCombinedName(Component component) {
         return Component.translatable("jei.key.combo.shift", new Object[]{component});
      }
   },
   ALT {
      @Override
      public boolean isActive(JeiKeyConflictContext context) {
         Minecraft minecraft = Minecraft.getInstance();
         return minecraft.hasAltDown();
      }

      @Override
      public Component getCombinedName(Component component) {
         return Component.translatable("jei.key.combo.alt", new Object[]{component});
      }
   },
   NONE {
      @Override
      public boolean isActive(JeiKeyConflictContext context) {
         return context.conflicts(JeiKeyConflictContext.IN_GAME)
            ? true
            : !CONTROL.isActive(context) && !CONTROL_OR_COMMAND.isActive(context) && !SHIFT.isActive(context) && !ALT.isActive(context);
      }

      @Override
      public Component getCombinedName(Component component) {
         return component;
      }
   };

   public abstract boolean isActive(JeiKeyConflictContext var1);

   public abstract Component getCombinedName(Component var1);
}
