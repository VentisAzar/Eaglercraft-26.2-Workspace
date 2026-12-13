package mezz.jei.api.runtime;

import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.transfer.IRecipeTransferManager;
import mezz.jei.api.runtime.config.IJeiConfigManager;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IJeiRuntime {
   IRecipeManager getRecipeManager();

   IRecipesGui getRecipesGui();

   IIngredientFilter getIngredientFilter();

   IIngredientListOverlay getIngredientListOverlay();

   IBookmarkOverlay getBookmarkOverlay();

   IBookmarkManager getBookmarkManager();

   IJeiHelpers getJeiHelpers();

   IIngredientManager getIngredientManager();

   IJeiKeyMappings getKeyMappings();

   IScreenHelper getScreenHelper();

   IRecipeTransferManager getRecipeTransferManager();

   IEditModeConfig getEditModeConfig();

   @Deprecated(since = "30.33.0", forRemoval = true)
   IJeiConfigManager getConfigManager();
}
