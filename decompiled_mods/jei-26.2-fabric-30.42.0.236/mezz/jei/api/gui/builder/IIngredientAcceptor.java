package mezz.jei.api.gui.builder;

import java.util.List;
import java.util.Optional;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface IIngredientAcceptor<THIS extends IIngredientAcceptor<THIS>> {
   THIS add(SlotDisplay var1);

   <I> THIS add(IIngredientType<I> var1, SlotDisplay var2);

   THIS add(ItemStack var1);

   THIS add(ItemLike var1);

   THIS add(ItemStackTemplate var1);

   THIS add(Fluid var1);

   THIS add(Fluid var1, long var2);

   THIS add(Fluid var1, long var2, DataComponentPatch var4);

   THIS add(Ingredient var1);

   <I> THIS add(IIngredientType<I> var1, Ingredient var2);

   <I> THIS add(ITypedIngredient<I> var1);

   <I> THIS add(IIngredientType<I> var1, I var2);

   <I> THIS addIngredients(IIngredientType<I> var1, List<@Nullable I> var2);

   THIS addIngredientsUnsafe(List<?> var1);

   THIS addTypedIngredients(List<ITypedIngredient<?>> var1);

   THIS addOptionalTypedIngredients(List<Optional<ITypedIngredient<?>>> var1);

   THIS addItemStacks(List<ItemStack> var1);

   ContextMap getContextMap();

   @Deprecated(forRemoval = true, since = "20.0.0")
   default <I> THIS addIngredient(IIngredientType<I> ingredientType, I ingredient) {
      return this.add(ingredientType, ingredient);
   }

   @Deprecated(forRemoval = true, since = "20.0.0")
   default THIS addIngredients(Ingredient ingredient) {
      return this.add(ingredient);
   }

   @Deprecated(forRemoval = true, since = "20.0.0")
   default <I> THIS addTypedIngredient(ITypedIngredient<I> typedIngredient) {
      return this.add(typedIngredient);
   }

   @Deprecated(forRemoval = true, since = "20.0.0")
   default THIS addItemStack(ItemStack itemStack) {
      return this.add(itemStack);
   }

   @Deprecated(forRemoval = true, since = "20.0.0")
   default THIS addItemLike(ItemLike itemLike) {
      return this.add(itemLike);
   }

   @Deprecated(forRemoval = true, since = "20.0.0")
   default THIS addFluidStack(Fluid fluid) {
      return this.add(fluid);
   }

   @Deprecated(forRemoval = true, since = "20.0.0")
   default THIS addFluidStack(Fluid fluid, long amount) {
      return this.add(fluid, amount);
   }

   @Deprecated(forRemoval = true, since = "20.0.0")
   default THIS addFluidStack(Fluid fluid, long amount, DataComponentPatch component) {
      return this.add(fluid, amount, component);
   }
}
