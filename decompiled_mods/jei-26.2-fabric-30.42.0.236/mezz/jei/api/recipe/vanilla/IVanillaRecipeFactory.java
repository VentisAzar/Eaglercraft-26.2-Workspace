package mezz.jei.api.recipe.vanilla;

import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.AnyFuel;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface IVanillaRecipeFactory {
   IJeiAnvilRecipe createAnvilRecipe(ItemStack var1, List<ItemStack> var2, List<ItemStack> var3, @Nullable Identifier var4);

   IJeiAnvilRecipe createAnvilRecipe(List<ItemStack> var1, List<ItemStack> var2, List<ItemStack> var3, Identifier var4);

   IJeiGrindstoneRecipe createGrindstoneRecipe(List<ItemStack> var1, List<ItemStack> var2, List<ItemStack> var3, int var4, int var5, Identifier var6);

   default RecipeHolder<SmeltingRecipe> createSmeltingRecipe(Ingredient input, ItemStack output, int cookingTime, float experience, Identifier uid) {
      return this.createSmeltingRecipe(input, AnyFuel.INSTANCE, output, cookingTime, experience, uid);
   }

   RecipeHolder<SmeltingRecipe> createSmeltingRecipe(Ingredient var1, SlotDisplay var2, ItemStack var3, int var4, float var5, Identifier var6);

   IJeiBrewingRecipe createBrewingRecipe(List<ItemStack> var1, ItemStack var2, ItemStack var3, Identifier var4);

   IJeiBrewingRecipe createBrewingRecipe(List<ItemStack> var1, List<ItemStack> var2, ItemStack var3, Identifier var4);

   IJeiShapedRecipeBuilder createShapedRecipeBuilder(CraftingBookCategory var1, SlotDisplay var2);
}
