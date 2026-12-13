package mezz.jei.gui.recipes;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.common.Internal;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.common.gui.textures.Textures;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.util.ImmutableRect2i;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public abstract class RecipeGuiTab implements IInputTarget {
   public static final int TAB_HEIGHT = 24;
   public static final int TAB_WIDTH = 24;
   protected final ImmutableRect2i area;

   public RecipeGuiTab(int x, int y) {
      this.area = new ImmutableRect2i(x, y, 24, 24);
   }

   public boolean isMouseOver(double mouseX, double mouseY) {
      return this.area.contains(mouseX, mouseY);
   }

   public abstract boolean isSelected(IRecipeCategory<?> var1);

   public void draw(boolean selected, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      Textures textures = Internal.getTextures();
      IDrawable tab = textures.getTabUnselected();
      if (selected) {
         tab = textures.getTabSelected();
      }

      tab.draw(guiGraphics, this.area.x(), this.area.y());
   }

   public abstract JeiTooltip getTooltip();
}
