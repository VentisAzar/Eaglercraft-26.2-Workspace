package mezz.jei.common.gui.elements;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class DrawableIngredientRenderer<T> implements IDrawable {
   private final IIngredientRenderer<T> ingredientRenderer;
   private final T ingredient;

   public DrawableIngredientRenderer(IIngredientRenderer<T> ingredientRenderer, T ingredient) {
      this.ingredientRenderer = ingredientRenderer;
      this.ingredient = ingredient;
   }

   @Override
   public int getWidth() {
      return this.ingredientRenderer.getWidth();
   }

   @Override
   public int getHeight() {
      return this.ingredientRenderer.getHeight();
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics, int xOffset, int yOffset) {
      this.ingredientRenderer.render(guiGraphics, this.ingredient, xOffset, yOffset);
   }
}
