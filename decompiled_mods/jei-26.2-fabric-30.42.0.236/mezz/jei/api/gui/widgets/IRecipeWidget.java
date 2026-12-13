package mezz.jei.api.gui.widgets;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.jspecify.annotations.Nullable;

public interface IRecipeWidget {
   ScreenPosition getPosition();

   default @Nullable ScreenRectangle getScreenRectangle() {
      return null;
   }

   default void drawWidget(GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
   }

   default void getTooltip(ITooltipBuilder tooltip, double mouseX, double mouseY) {
   }

   default void tick() {
   }
}
