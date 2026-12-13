package mezz.jei.api.runtime;

import java.util.Optional;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface IBookmarkOverlay {
   Optional<ITypedIngredient<?>> getIngredientUnderMouse();

   <T> @Nullable T getIngredientUnderMouse(IIngredientType<T> var1);

   default @Nullable ItemStack getItemStackUnderMouse() {
      return this.getIngredientUnderMouse(VanillaTypes.ITEM_STACK);
   }
}
