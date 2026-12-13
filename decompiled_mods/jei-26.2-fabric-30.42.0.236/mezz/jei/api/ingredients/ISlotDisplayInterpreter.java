package mezz.jei.api.ingredients;

import java.util.List;
import java.util.stream.Stream;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@FunctionalInterface
public interface ISlotDisplayInterpreter<D extends SlotDisplay, T> {
   void interpret(D var1, ISlotDisplayInterpreter.IContext<T> var2, ISlotDisplayInterpretationBuilder<T> var3);

   @NonExtendable
   interface IContext<T> {
      @Unmodifiable List<ITypedIngredient<T>> getIngredients();

      IIngredientManager getIngredientManager();

      IIngredientHelper<T> getIngredientHelper();

      ContextMap getContextMap();

      RecipeIngredientRole getRole();

      Stream<T> resolve(SlotDisplay var1);
   }
}
