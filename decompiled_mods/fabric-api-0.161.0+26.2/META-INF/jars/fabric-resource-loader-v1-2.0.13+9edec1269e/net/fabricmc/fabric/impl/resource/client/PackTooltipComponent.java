package net.fabricmc.fabric.impl.resource.client;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record PackTooltipComponent(Optional<Component> name, Optional<List<FormattedCharSequence>> description)
   implements TooltipComponent,
   ClientTooltipComponent {
   public int getHeight(Font font) {
      int height = 0;
      if (this.name.isPresent()) {
         height += 9 + 2;
      }

      if (this.description.isPresent()) {
         height += this.description.get().size() * 9 + 3;
      }

      if (this.name.isPresent() && this.description.isPresent()) {
         height += 9;
      }

      return height;
   }

   public int getWidth(Font font) {
      return Math.max(
         this.name.<Integer>map(font::width).orElse(0),
         this.description.<Integer>map(description -> description.stream().mapToInt(font::width).max().orElse(0)).orElse(0)
      );
   }

   public void extractText(GuiGraphicsExtractor graphics, Font font, int x, int y) {
      if (this.name.isPresent()) {
         graphics.text(font, this.name.get(), x, y, -1, true);
         y += 9 + 1;
         if (this.description.isPresent()) {
            y += 9;
         }
      }

      if (this.description.isPresent()) {
         for (FormattedCharSequence line : this.description.get()) {
            graphics.text(font, line, x, y, -1, true);
            y += 9 + 1;
         }
      }
   }

   public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
      if (this.name.isPresent() && this.description.isPresent()) {
         graphics.fill(x, y + 9 + 4, x + this.getWidth(font), y + 9 + 5, 0xFF000000 | TextColor.GRAY.getValue());
      }
   }
}
