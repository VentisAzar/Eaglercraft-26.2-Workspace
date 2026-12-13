package mezz.jei.common.platform;

import java.util.List;
import java.util.Optional;
import mezz.jei.common.util.ImmutableRect2i;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;

public interface IPlatformScreenHelper {
   Optional<Slot> getHoveredSlot(AbstractContainerScreen<?> var1);

   int getLeftPos(AbstractContainerScreen<?> var1);

   int getTopPos(AbstractContainerScreen<?> var1);

   int getImageWidth(AbstractContainerScreen<?> var1);

   int getImageHeight(AbstractContainerScreen<?> var1);

   Identifier getSlotHighlightBackSprite();

   Identifier getSlotHighlightFrontSprite();

   ImmutableRect2i getToastsArea();

   List<RecipeBookTabButton> getTabButtons(RecipeBookComponent<?> var1);

   <T extends RecipeBookMenu> RecipeBookComponent<?> getRecipeBookComponent(AbstractRecipeBookScreen<T> var1);

   ImmutableRect2i getBookArea(RecipeBookComponent<?> var1);

   boolean canLoseFocus(EditBox var1);
}
