package mezz.jei.gui.ghost;

import java.util.Optional;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.MathUtil;
import mezz.jei.common.util.SafeIngredientUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.phys.Vec2;
import org.joml.Matrix3x2fStack;

public class GhostIngredientReturning<T> {
   private static final long DURATION_PER_SCREEN_WIDTH = 500L;
   private final IIngredientRenderer<T> ingredientRenderer;
   private final ITypedIngredient<T> ingredient;
   private final Vec2 start;
   private final Vec2 end;
   private final long startTime;
   private final long duration;

   public static <T> Optional<GhostIngredientReturning<T>> create(GhostIngredientDrag<T> ghostIngredientDrag, double mouseX, double mouseY) {
      ImmutableRect2i origin = ghostIngredientDrag.getOrigin();
      if (origin.isEmpty()) {
         return Optional.empty();
      }

      IIngredientRenderer<T> ingredientRenderer = ghostIngredientDrag.getIngredientRenderer();
      ITypedIngredient<T> ingredient = ghostIngredientDrag.getIngredient();
      Vec2 end = new Vec2(origin.getX(), origin.getY());
      Vec2 start = new Vec2((float)mouseX - 8.0F, (float)mouseY - 8.0F);
      GhostIngredientReturning<T> returning = new GhostIngredientReturning<>(ingredientRenderer, ingredient, start, end);
      return Optional.of(returning);
   }

   private GhostIngredientReturning(IIngredientRenderer<T> ingredientRenderer, ITypedIngredient<T> ingredient, Vec2 start, Vec2 end) {
      this.ingredientRenderer = ingredientRenderer;
      this.ingredient = ingredient;
      this.start = start;
      this.end = end;
      this.startTime = System.currentTimeMillis();
      Screen currentScreen = Minecraft.getInstance().gui.screen();
      if (currentScreen != null) {
         int width = currentScreen.width;
         float durationPerPixel = 500.0F / width;
         float distance = (float)MathUtil.distance(start, end);
         this.duration = Math.round(durationPerPixel * distance);
      } else {
         this.duration = Math.round(250.0F);
      }
   }

   public void drawItem(GuiGraphicsExtractor guiGraphics) {
      long time = System.currentTimeMillis();
      long elapsed = time - this.startTime;
      double percent = Math.min((double)elapsed / this.duration, 1.0);
      double dx = this.end.x - this.start.x;
      double dy = this.end.y - this.start.y;
      float x = this.start.x + (float)Math.round(dx * percent);
      float y = this.start.y + (float)Math.round(dy * percent);
      Matrix3x2fStack poseStack = guiGraphics.pose();
      poseStack.pushMatrix();
      poseStack.translate(x, y);
      SafeIngredientUtil.render(guiGraphics, this.ingredientRenderer, this.ingredient, 0, 0);
      poseStack.popMatrix();
   }

   public boolean isComplete() {
      long time = System.currentTimeMillis();
      return this.startTime + this.duration < time;
   }
}
