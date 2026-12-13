package mezz.jei.gui.recipes;

import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.gui.bookmarks.RecipeBookmark;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jspecify.annotations.Nullable;

public interface IRecipeLayoutWithButtons<R> {
   void draw(GuiGraphicsExtractor var1, int var2, int var3, float var4);

   void updateBounds(int var1, int var2);

   int totalWidth();

   IInputTarget createUserInputHandler();

   void tick();

   IRecipeLayoutDrawable<R> getRecipeLayout();

   @Nullable RecipeBookmark<?, ?> getRecipeBookmark();

   void drawTooltips(GuiGraphicsExtractor var1, int var2, int var3);

   int getMissingCountHint();
}
