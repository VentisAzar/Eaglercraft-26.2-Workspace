package dev.isxander.controlify.gui.controllers;

import dev.isxander.controlify.controller.input.DeadzoneGroup;
import dev.isxander.controlify.controller.input.InputComponent;
import dev.isxander.controlify.utils.render.elements.CircleElementRenderState;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.gui.image.ImageRenderer;
import java.text.DecimalFormat;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class Deadzone2DImageRenderer implements ImageRenderer {
   private final InputComponent input;
   private final DeadzoneGroup deadzoneGroup;
   private final Supplier<Option<Float>> deadzoneOption;

   public Deadzone2DImageRenderer(InputComponent input, DeadzoneGroup deadzoneGroup, Supplier<Option<Float>> deadzoneOption) {
      this.input = input;
      this.deadzoneGroup = deadzoneGroup;
      this.deadzoneOption = deadzoneOption;
   }

   public int render(GuiGraphicsExtractor graphics, int x, int y, int renderWidth, float tickDelta) {
      float radius = renderWidth / 4.0F;
      int renderHeight = (int)(radius * 2.0F);
      List<Identifier> deadzones = this.deadzoneGroup.axes();
      float up = this.input.rawStateNow().getAxisState(deadzones.get(0));
      float down = this.input.rawStateNow().getAxisState(deadzones.get(1));
      float left = this.input.rawStateNow().getAxisState(deadzones.get(2));
      float right = this.input.rawStateNow().getAxisState(deadzones.get(3));
      float currentX = right - left;
      float currentY = down - up;
      graphics.horizontalLine(x, (int)(x + radius * 2.0F), (int)(y + radius), -5592406);
      graphics.verticalLine((int)(x + radius), y, (int)(y + radius * 2.0F), -5592406);
      CircleElementRenderState.outline(graphics, x + radius, y + radius, radius, 1.0F, -1).submit(graphics);
      float deadzone = (Float)this.deadzoneOption.get().pendingValue();
      boolean aboveDeadzone = Math.abs(currentX) > deadzone || Math.abs(currentY) > deadzone;
      CircleElementRenderState.outline(graphics, x + radius, y + radius, deadzone * radius, 1.0F, aboveDeadzone ? -16711681 : -65536).submit(graphics);
      CircleElementRenderState.filled(graphics, x + radius + currentX * radius, y + radius + currentY * radius, 1.0F, -16711936).submit(graphics);
      Font font = Minecraft.getInstance().font;
      DecimalFormat format = new DecimalFormat("0.000");
      graphics.text(font, "X: " + format.format(currentX), (int)(x + radius * 2.0F + 5.0F), y, -1);
      graphics.text(font, "Y: " + format.format(currentY), (int)(x + radius * 2.0F + 5.0F), y + 9 + 1, -1);
      return renderHeight;
   }

   public void close() {
   }
}
