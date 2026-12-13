package mezz.jei.api.gui.ingredient;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.ingredients.IIngredientType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface ICraftingGridHelper {
   List<IRecipeSlotBuilder> createAndSetNamedIngredients(IRecipeLayoutBuilder var1, List<Pair<String, Ingredient>> var2, int var3, int var4);

   void createAndSetIngredients(IRecipeLayoutBuilder var1, List<Ingredient> var2, int var3, int var4);

   void createAndSetIngredientsFromDisplays(IRecipeLayoutBuilder var1, List<SlotDisplay> var2, int var3, int var4);

   default List<IRecipeSlotBuilder> createAndSetNamedInputs(
      IRecipeLayoutBuilder builder, List<@Nullable Pair<String, List<@Nullable ItemStack>>> namedInputs, int width, int height
   ) {
      return this.createAndSetNamedInputs(builder, VanillaTypes.ITEM_STACK, namedInputs, width, height);
   }

   <T> List<IRecipeSlotBuilder> createAndSetNamedInputs(
      IRecipeLayoutBuilder var1, IIngredientType<T> var2, List<@Nullable Pair<String, List<@Nullable T>>> var3, int var4, int var5
   );

   default List<IRecipeSlotBuilder> createAndSetInputs(IRecipeLayoutBuilder builder, List<@Nullable List<@Nullable ItemStack>> inputs, int width, int height) {
      return this.createAndSetInputs(builder, VanillaTypes.ITEM_STACK, inputs, width, height);
   }

   <T> List<IRecipeSlotBuilder> createAndSetInputs(
      IRecipeLayoutBuilder var1, IIngredientType<T> var2, List<@Nullable List<@Nullable T>> var3, int var4, int var5
   );

   <T> void setInputs(List<IRecipeSlotBuilder> var1, IIngredientType<T> var2, List<@Nullable List<@Nullable T>> var3, int var4, int var5);

   int getCraftingIndex(int var1, int var2, int var3);

   default IRecipeSlotBuilder createAndSetOutputs(IRecipeLayoutBuilder builder, @Nullable List<@Nullable ItemStack> outputs) {
      return this.createAndSetOutputs(builder, VanillaTypes.ITEM_STACK, outputs);
   }

   IRecipeSlotBuilder createAndSetOutputs(IRecipeLayoutBuilder var1, SlotDisplay var2);

   <T> IRecipeSlotBuilder createAndSetOutputs(IRecipeLayoutBuilder var1, IIngredientType<T> var2, @Nullable List<@Nullable T> var3);
}
