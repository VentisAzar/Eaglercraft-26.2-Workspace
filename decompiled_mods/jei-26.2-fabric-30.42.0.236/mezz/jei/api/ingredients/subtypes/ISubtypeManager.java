package mezz.jei.api.ingredients.subtypes;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface ISubtypeManager {
   default @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
      return this.getSubtypeData(VanillaTypes.ITEM_STACK, ingredient, context);
   }

   <T> @Nullable Object getSubtypeData(IIngredientTypeWithSubtypes<?, T> var1, T var2, UidContext var3);

   <B, T> @Nullable Object getSubtypeData(IIngredientTypeWithSubtypes<B, T> var1, ITypedIngredient<T> var2, UidContext var3);

   default boolean hasSubtypes(ItemStack ingredient) {
      return this.hasSubtypes(VanillaTypes.ITEM_STACK, ingredient);
   }

   <T, B> boolean hasSubtypes(IIngredientTypeWithSubtypes<B, T> var1, T var2);
}
