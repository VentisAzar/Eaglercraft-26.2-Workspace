package mezz.jei.library.plugins.vanilla.crafting.replacers;

import java.util.function.Consumer;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

public interface IRecipeReplacer {
   boolean replace(RecipeHolder<CraftingRecipe> var1, Consumer<RecipeHolder<CraftingRecipe>> var2);
}
