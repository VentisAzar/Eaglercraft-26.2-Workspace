package eu.pb4.placeholders.api;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public final class PlaceholderResult {
   private final Component component;
   private final boolean valid;

   private PlaceholderResult(Component text, String reason) {
      if (text != null) {
         this.component = text;
         this.valid = true;
      } else {
         this.component = Component.literal("[" + (reason != null ? reason : "Invalid placeholder!") + "]")
            .setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true));
         this.valid = false;
      }
   }

   public Component component() {
      return this.component;
   }

   public boolean isValid() {
      return this.valid;
   }

   public static PlaceholderResult invalid(String reason) {
      return new PlaceholderResult(null, reason);
   }

   public static PlaceholderResult invalid() {
      return new PlaceholderResult(null, null);
   }

   public static PlaceholderResult value(Component component) {
      return new PlaceholderResult(component, null);
   }

   public static PlaceholderResult value(String component) {
      return new PlaceholderResult(Component.literal(component), null);
   }
}
