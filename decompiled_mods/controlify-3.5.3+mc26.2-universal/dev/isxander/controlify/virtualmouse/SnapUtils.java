package dev.isxander.controlify.virtualmouse;

import dev.isxander.controlify.api.vmousesnapping.SnapPoint;
import dev.isxander.controlify.mixins.feature.virtualmouse.snapping.RecipeBookComponentAccessor;
import dev.isxander.controlify.mixins.feature.virtualmouse.snapping.RecipeBookPageAccessor;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.joml.Vector2i;

public final class SnapUtils {
   private SnapUtils() {
   }

   public static void addRecipeSnapPoints(RecipeBookComponent<?> recipeBookComponent, Consumer<SnapPoint> consumer) {
      if (recipeBookComponent.isVisible()) {
         RecipeBookComponentAccessor componentAccessor = (RecipeBookComponentAccessor)recipeBookComponent;
         componentAccessor.controlify$getTabButtons().forEach(button -> {
            int xx = button.getX() + button.getWidth() / 2;
            int yx = button.getY() + button.getHeight() / 2;
            consumer.accept(new SnapPoint(new Vector2i(xx, yx), 20));
         });
         CycleButton<?> filterButton = componentAccessor.controlify$getFilterButton();
         if (filterButton.visible) {
            int x = filterButton.getX() + filterButton.getWidth() / 2;
            int y = filterButton.getY() + filterButton.getHeight() / 2;
            consumer.accept(new SnapPoint(new Vector2i(x, y), 14));
         }

         RecipeBookPageAccessor pageAccessor = (RecipeBookPageAccessor)componentAccessor.controlify$getRecipeBookPage();
         pageAccessor.controlify$getButtons().forEach(button -> {
            int xx = button.getX() + button.getWidth() / 2;
            int yx = button.getY() + button.getHeight() / 2;
            consumer.accept(new SnapPoint(new Vector2i(xx, yx), 21));
         });
         ImageButton forwardButton = pageAccessor.controlify$getForwardButton();
         if (forwardButton.visible) {
            int x = forwardButton.getX() + forwardButton.getWidth() / 2 - 2;
            int y = forwardButton.getY() + forwardButton.getHeight() / 2;
            consumer.accept(new SnapPoint(new Vector2i(x, y), 10));
         }

         ImageButton backButton = pageAccessor.controlify$getBackButton();
         if (backButton.visible) {
            int x = backButton.getX() + backButton.getWidth() / 2 + 2;
            int y = backButton.getY() + backButton.getHeight() / 2;
            consumer.accept(new SnapPoint(new Vector2i(x, y), 10));
         }
      }
   }
}
