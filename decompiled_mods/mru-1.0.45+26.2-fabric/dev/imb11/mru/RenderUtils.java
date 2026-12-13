package dev.imb11.mru;

import java.util.Objects;
import java.util.function.Function;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

public class RenderUtils {
   public static void extractTexture(GuiGraphicsExtractor guiGraphics, Identifier texture, int x, int y, int textureWidth, int textureHeight) {
      guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, textureWidth, textureHeight, textureWidth, textureHeight);
   }

   public static void drawTextWrapped(GuiGraphicsExtractor guiGraphics, Font font, FormattedText text, int x, int y, int width, int color) {
      for (FormattedCharSequence orderedText : font.split(text, width)) {
         guiGraphics.text(font, orderedText, x, y, color, false);
         Objects.requireNonNull(font);
         y += 9;
      }
   }

   public enum Easing {
      easeInSine(x -> 1.0 - Math.cos(x * Math.PI) / 2.0),
      easeOutSine(x -> Math.sin(x * Math.PI) / 2.0),
      easeInOutSine(x -> -(Math.cos(Math.PI * x) - 1.0) / 2.0),
      easeInQuad(x -> x * x),
      easeOutQuad(x -> 1.0 - (1.0 - x) * (1.0 - x)),
      easeInOutQuad(x -> x < 0.5 ? 2.0 * x * x : 1.0 - Math.pow(-2.0 * x + 2.0, 2.0) / 2.0),
      easeInCubic(x -> x * x * x),
      easeOutCubic(x -> 1.0 - Math.pow(1.0 - x, 3.0)),
      easeInOutCubic(x -> x < 0.5 ? 4.0 * x * x * x : 1.0 - Math.pow(-2.0 * x + 2.0, 3.0) / 2.0),
      easeInQuart(x -> x * x * x * x),
      easeOutQuart(x -> 1.0 - Math.pow(1.0 - x, 4.0)),
      easeInOutQuart(x -> x < 0.5 ? 8.0 * x * x * x * x : 1.0 - Math.pow(-2.0 * x + 2.0, 4.0) / 2.0),
      easeInQuint(x -> x * x * x * x * x),
      easeOutQuint(x -> 1.0 - Math.pow(1.0 - x, 5.0)),
      easeInOutQuint(x -> x < 0.5 ? 16.0 * x * x * x * x * x : 1.0 - Math.pow(-2.0 * x + 2.0, 5.0) / 2.0),
      easeInExpo(x -> x == 0.0 ? 0.0 : Math.pow(2.0, 10.0 * x - 10.0)),
      easeOutExpo(x -> x == 1.0 ? 1.0 : 1.0 - Math.pow(2.0, -10.0 * x)),
      easeInOutExpo(x -> x == 0.0 ? 0.0 : (x == 1.0 ? 1.0 : (x < 0.5 ? Math.pow(2.0, 20.0 * x - 10.0) / 2.0 : (2.0 - Math.pow(2.0, -20.0 * x + 10.0)) / 2.0))),
      easeInCirc(x -> 1.0 - Math.sqrt(1.0 - Math.pow(x, 2.0))),
      easeOutCirc(x -> Math.sqrt(1.0 - Math.pow(x - 1.0, 2.0))),
      easeInOutCirc(x -> x < 0.5 ? (1.0 - Math.sqrt(1.0 - Math.pow(2.0 * x, 2.0))) / 2.0 : (Math.sqrt(1.0 - Math.pow(-2.0 * x + 2.0, 2.0)) + 1.0) / 2.0),
      easeInBack(x -> 2.70158 * x * x * x - 1.70158 * x * x),
      easeOutBack(x -> 1.0 + 2.70158 * Math.pow(x - 1.0, 3.0) + 1.70158 * Math.pow(x - 1.0, 2.0)),
      easeInOutBack(
         x -> x < 0.5
            ? Math.pow(2.0 * x, 2.0) * (7.189819 * x - 2.5949095) / 2.0
            : (Math.pow(2.0 * x - 2.0, 2.0) * (3.5949095 * (x * 2.0 - 2.0) + 2.5949095) + 2.0) / 2.0
      ),
      easeInElastic(x -> x == 0.0 ? 0.0 : (x == 1.0 ? 1.0 : -Math.pow(2.0, 10.0 * x - 10.0) * Math.sin((x * 10.0 - 10.75) * (Math.PI * 2.0 / 3.0)))),
      easeOutElastic(x -> x == 0.0 ? 0.0 : (x == 1.0 ? 1.0 : Math.pow(2.0, -10.0 * x) * Math.sin((x * 10.0 - 0.75) * (Math.PI * 2.0 / 3.0)) + 1.0)),
      easeInOutElastic(
         x -> x == 0.0
            ? 0.0
            : (
               x == 1.0
                  ? 1.0
                  : (
                     x < 0.5
                        ? -(Math.pow(2.0, 20.0 * x - 10.0) * Math.sin((20.0 * x - 11.125) * (Math.PI * 4.0 / 9.0))) / 2.0
                        : Math.pow(2.0, -20.0 * x + 10.0) * Math.sin((20.0 * x - 11.125) * (Math.PI * 4.0 / 9.0)) / 2.0 + 1.0
                  )
            )
      );

      final Function<Double, Number> function;

      Easing(Function<Double, Number> function) {
         this.function = function;
      }

      public Function<Double, Number> getFunction() {
         return this.function;
      }
   }
}
