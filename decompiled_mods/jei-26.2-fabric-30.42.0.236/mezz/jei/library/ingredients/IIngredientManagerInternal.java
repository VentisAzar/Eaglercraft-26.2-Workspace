package mezz.jei.library.ingredients;

import java.util.List;
import java.util.stream.Stream;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.ingredients.ITypedIngredientFactory;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.SlotDisplay;

public interface IIngredientManagerInternal extends IIngredientManager, ITypedIngredientFactory {
   Stream<SlotIngredient<?>> resolveSlotDisplay(ContextMap var1, RecipeIngredientRole var2, SlotDisplay var3);

   <T> Stream<SlotIngredient<T>> resolveSlotDisplay(IIngredientType<T> var1, ContextMap var2, RecipeIngredientRole var3, SlotDisplay var4);

   <T> List<ITypedIngredient<T>> getGroupedIngredients(ITypedIngredient<T> var1);
}
