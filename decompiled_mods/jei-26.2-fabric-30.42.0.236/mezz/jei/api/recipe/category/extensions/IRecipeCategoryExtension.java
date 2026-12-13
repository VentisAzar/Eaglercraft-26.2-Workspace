package mezz.jei.api.recipe.category.extensions;

import java.util.List;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public interface IRecipeCategoryExtension<T> {
   default void drawInfo(T recipe, int recipeWidth, int recipeHeight, GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
   }

   default void getTooltip(ITooltipBuilder tooltip, T recipe, double mouseX, double mouseY) {
   }

   default void createRecipeExtras(T recipe, IRecipeExtrasBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
   }

   default boolean isHandled(T recipe) {
      return true;
   }

   default @Nullable List<Identifier> getSourceRecipeIds(T recipe) {
      return null;
   }
}
