package mezz.jei.library.gui.recipes;

import java.util.List;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import net.minecraft.client.gui.navigation.ScreenPosition;

public final class RecipeWidgetRenderer {
   private RecipeWidgetRenderer() {
   }

   public static void forEachWidget(List<IRecipeWidget> widgets, double mouseX, double mouseY, RecipeWidgetRenderer.WidgetRenderCall renderCall) {
      for (IRecipeWidget widget : widgets) {
         ScreenPosition position = widget.getPosition();
         renderCall.draw(widget, position, mouseX - position.x(), mouseY - position.y());
      }
   }

   @FunctionalInterface
   public interface WidgetRenderCall {
      void draw(IRecipeWidget var1, ScreenPosition var2, double var3, double var5);
   }
}
