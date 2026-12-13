package dev.isxander.controlify.mixins.feature.virtualmouse.snapping;

import java.util.List;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentAccessor {
   @Accessor("recipeBookPage")
   RecipeBookPage controlify$getRecipeBookPage();

   @Accessor("tabButtons")
   List<RecipeBookTabButton> controlify$getTabButtons();

   @Accessor("selectedTab")
   RecipeBookTabButton controlify$getSelectedTab();

   @Accessor("filterButton")
   CycleButton<?> controlify$getFilterButton();
}
