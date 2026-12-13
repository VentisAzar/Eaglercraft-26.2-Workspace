package dev.isxander.yacl3.gui.utils;

import dev.isxander.yacl3.mixin.GuiAccessor;
import dev.isxander.yacl3.platform.YACLPlatform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public class GuiUtils {
   public static final WidgetSprites BUTTON_SPRITES = new WidgetSprites(
      YACLPlatform.mcRl("widget/button"),
      YACLPlatform.mcRl("widget/button_disabled"),
      YACLPlatform.mcRl("widget/button_highlighted"),
      YACLPlatform.mcRl("widget/slider_highlighted")
   );

   public static MutableComponent translatableFallback(String key, Component fallback) {
      return Language.getInstance().has(key) ? Component.translatable(key) : fallback.copy();
   }

   public static String shortenString(String string, Font font, int maxWidth, String suffix) {
      if (string.isEmpty()) {
         return string;
      }

      for (boolean firstIter = true; font.width(string) > maxWidth; firstIter = false) {
         string = string.substring(0, Math.max(string.length() - 1 - (firstIter ? 1 : suffix.length() + 1), 0)).trim();
         string = string + suffix;
         if (string.equals(suffix)) {
            break;
         }
      }

      return string;
   }

   public static FormattedCharSequence applyFallbackStyle(FormattedCharSequence seq, Style fallback) {
      return output -> seq.accept((c, s, t) -> output.accept(c, s.applyTo(fallback), t));
   }

   public static void setScreen(Screen screen, boolean ignoreVanilla) {
      if (ignoreVanilla) {
         ((GuiAccessor)Minecraft.getInstance().gui).yacl$setScreen(screen);
      } else {
         Minecraft.getInstance().gui.setScreen(screen);
      }
   }

   public static void setScreen(Screen screen) {
      setScreen(screen, false);
   }

   public static Screen getCurrentScreen() {
      return Minecraft.getInstance().gui.screen();
   }
}
