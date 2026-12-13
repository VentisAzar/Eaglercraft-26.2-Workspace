package mezz.jei.api.recipe.advanced;

import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.buttons.IIconButtonController;
import org.jspecify.annotations.Nullable;

public interface IRecipeButtonControllerFactory {
   <T> @Nullable IIconButtonController createButtonController(IRecipeLayoutDrawable<T> var1);
}
