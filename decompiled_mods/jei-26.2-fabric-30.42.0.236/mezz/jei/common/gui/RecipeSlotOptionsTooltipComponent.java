package mezz.jei.common.gui;

import java.util.List;
import mezz.jei.api.runtime.IJeiKeyMapping;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public final class RecipeSlotOptionsTooltipComponent implements ClientTooltipComponent, TooltipComponent {
   private static final int LINE_HEIGHT = 10;
   private final Component text;

   public RecipeSlotOptionsTooltipComponent(IJeiKeyMapping keyMapping) {
      Component boldKeyMapping = keyMapping.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.BOLD);
      this.text = Component.translatable("jei.tooltip.recipe.slot.options", new Object[]{boldKeyMapping})
         .withStyle(ChatFormatting.ITALIC)
         .withStyle(ChatFormatting.GRAY);
   }

   private List<FormattedCharSequence> getLines(Font font) {
      return font.split(this.text, IngredientGridTooltipComponent.getMaximumWidth());
   }

   public int getHeight(Font font) {
      return this.getLines(font).size() * 10;
   }

   public int getWidth(Font font) {
      return this.getLines(font).stream().mapToInt(font::width).max().orElse(0);
   }

   public void extractText(GuiGraphicsExtractor guiGraphics, Font font, int x, int y) {
      List<FormattedCharSequence> lines = this.getLines(font);

      for (int i = 0; i < lines.size(); i++) {
         FormattedCharSequence line = lines.get(i);
         guiGraphics.text(font, line, x, y + i * 10, -1, true);
      }
   }
}
