package net.caffeinemc.mods.sodium.client.gui.widgets;

import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class KeyBoundButtonWidget extends FlatButtonWidget {
   private final int shortcutKey;
   private final Component underlinedLabel;

   public KeyBoundButtonWidget(Dim2i dim, Component label, Runnable action, boolean drawBackground, boolean leftAlign, int shortcutKey) {
      super(dim, label, action, drawBackground, leftAlign);
      this.shortcutKey = shortcutKey;
      this.underlinedLabel = buildUnderlinedLabel(label, shortcutKey);
   }

   private static Component buildUnderlinedLabel(Component label, int shortcutKey) {
      String text = label.getString();
      char keyChar = (char)shortcutKey;
      int index = indexOfIgnoreCase(text, keyChar);
      return index >= 0
         ? Component.empty()
            .append(Component.literal(text.substring(0, index)))
            .append(Component.literal(text.substring(index, index + 1)).withStyle(ChatFormatting.UNDERLINE))
            .append(Component.literal(text.substring(index + 1)))
         : Component.empty()
            .append(label)
            .append(Component.literal(" ["))
            .append(Component.literal(String.valueOf(keyChar)).withStyle(ChatFormatting.UNDERLINE))
            .append(Component.literal("]"));
   }

   private static int indexOfIgnoreCase(String text, char target) {
      char lowerTarget = Character.toLowerCase(target);

      for (int i = 0; i < text.length(); i++) {
         if (Character.toLowerCase(text.charAt(i)) == lowerTarget) {
            return i;
         }
      }

      return -1;
   }

   @Override
   protected Component getRenderedLabel() {
      return this.isEnabled() && Minecraft.getInstance().hasAltDown() ? this.underlinedLabel : super.getRenderedLabel();
   }

   public boolean tryActivateShortcut(KeyEvent event) {
      if (this.isEnabled() && this.isVisible() && event.hasAltDown() && event.key() == this.shortcutKey) {
         this.doAction();
         return true;
      } else {
         return false;
      }
   }
}
