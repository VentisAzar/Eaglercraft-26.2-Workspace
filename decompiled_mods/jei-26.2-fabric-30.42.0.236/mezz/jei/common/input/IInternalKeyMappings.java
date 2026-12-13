package mezz.jei.common.input;

import java.util.List;
import mezz.jei.api.runtime.IJeiKeyMapping;
import mezz.jei.api.runtime.IJeiKeyMappings;
import mezz.jei.common.input.keys.IJeiKeyMappingInternal;
import mezz.jei.common.input.keys.IJeiKeyMappingWithExtraModifiers;
import net.minecraft.client.KeyMapping;
import org.jetbrains.annotations.Unmodifiable;

public interface IInternalKeyMappings extends IJeiKeyMappings {
   IJeiKeyMapping getToggleOverlay();

   IJeiKeyMapping getFocusSearch();

   IJeiKeyMapping getToggleCheatMode();

   IJeiKeyMapping getToggleEditMode();

   IJeiKeyMapping getToggleCheatModeConfigButton();

   IJeiKeyMapping getRecipeBack();

   IJeiKeyMapping getRecipeForward();

   IJeiKeyMapping getPreviousCategory();

   IJeiKeyMapping getNextCategory();

   IJeiKeyMapping getPreviousRecipePage();

   IJeiKeyMapping getNextRecipePage();

   IJeiKeyMappingInternal getPauseRecipeCycling();

   IJeiKeyMapping getPreviousPage();

   IJeiKeyMapping getNextPage();

   IJeiKeyMapping getCloseRecipeGui();

   IJeiKeyMappingWithExtraModifiers getBookmark();

   IJeiKeyMapping getToggleBookmarkOverlay();

   IJeiKeyMappingWithExtraModifiers getShowRecipe();

   IJeiKeyMappingWithExtraModifiers getShowUses();

   IJeiKeyMapping getTransferRecipeBookmark();

   IJeiKeyMapping getMaxTransferRecipeBookmark();

   IJeiKeyMapping getTransferRecipeGui();

   IJeiKeyMapping getMaxTransferRecipeGui();

   IJeiKeyMapping getQuickMove();

   IJeiKeyMapping getShareToChat();

   IJeiKeyMapping getCheatOneItem();

   IJeiKeyMapping getCheatItemStack();

   IJeiKeyMapping getToggleHideIngredient();

   IJeiKeyMapping getToggleWildcardHideIngredient();

   IJeiKeyMapping getHoveredClearSearchBar();

   IJeiKeyMapping getPreviousSearch();

   IJeiKeyMapping getNextSearch();

   IJeiKeyMapping getCopyRecipeId();

   @Unmodifiable List<KeyMapping> getConfigKeyMappings();

   IJeiKeyMapping getEscapeKey();

   IJeiKeyMapping getLeftClick();

   IJeiKeyMapping getRightClick();

   IJeiKeyMapping getEnterKey();

   IJeiKeyMapping getTabKey();
}
