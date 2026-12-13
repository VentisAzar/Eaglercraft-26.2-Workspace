package com.terraformersmc.modmenu.util;

import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.util.mod.Mod;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class DrawingUtil {
   private static final Minecraft CLIENT = Minecraft.getInstance();

   public static void drawRandomVersionBackground(Mod mod, GuiGraphicsExtractor drawContext, int x, int y, int width, int height) {
      int seed = mod.getName().hashCode() + mod.getVersion().hashCode();
      Random random = new Random(seed);
      int color = 0xFF000000 | Mth.hsvToRgb(random.nextFloat(1.0F), random.nextFloat(0.7F, 0.8F), 0.9F);
      if (!ModMenuConfig.RANDOM_JAVA_COLORS.getValue()) {
         color = -2271658;
      }

      drawContext.fill(x, y, x + width, y + height, color);
   }

   public static void drawWrappedString(GuiGraphicsExtractor drawContext, String string, int x, int y, int wrapWidth, int lines, int color) {
      while (string != null && string.endsWith("\n")) {
         string = string.substring(0, string.length() - 1);
      }

      List<FormattedText> strings = CLIENT.font.getSplitter().splitLines(Component.literal(string), wrapWidth, Style.EMPTY);

      for (int i = 0; i < strings.size() && i < lines; i++) {
         FormattedText renderable = strings.get(i);
         if (i == lines - 1 && strings.size() > lines) {
            renderable = FormattedText.composite(new FormattedText[]{strings.get(i), FormattedText.of("...")});
         }

         FormattedCharSequence line = Language.getInstance().getVisualOrder(renderable);
         int x1 = x;
         if (CLIENT.font.isBidirectional()) {
            x1 += wrapWidth - CLIENT.font.width(line);
         }

         drawContext.text(CLIENT.font, line, x1, y + i * 9, color);
      }
   }

   public static void drawBadge(
      GuiGraphicsExtractor drawContext, int x, int y, int tagWidth, FormattedCharSequence text, int outlineColor, int fillColor, int textColor
   ) {
      drawContext.fill(x + 1, y - 1, x + tagWidth, y, outlineColor);
      drawContext.fill(x, y, x + 1, y + 9, outlineColor);
      drawContext.fill(x + 1, y + 1 + 9 - 1, x + tagWidth, y + 9 + 1, outlineColor);
      drawContext.fill(x + tagWidth, y, x + tagWidth + 1, y + 9, outlineColor);
      drawContext.fill(x + 1, y, x + tagWidth, y + 9, fillColor);
      drawContext.text(CLIENT.font, text, (int)(x + 1 + (tagWidth - CLIENT.font.width(text)) / 2.0F), y + 1, textColor, false);
   }
}
