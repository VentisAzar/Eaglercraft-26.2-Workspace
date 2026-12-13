package mezz.jei.library.plugins.vanilla.cooking;

import java.util.List;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.ItemSlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.WithRemainder;

public final class FurnaceRecipeMaker {
   static final ResourceKey<Recipe<?>> SPONGE_RECIPE = ResourceKey.create(Registries.RECIPE, Identifier.withDefaultNamespace("sponge"));
   static final Identifier SPONGE_WITH_BUCKET = Identifier.withDefaultNamespace("sponge_with_bucket");

   private FurnaceRecipeMaker() {
   }

   public static List<RecipeHolder<SmeltingRecipe>> getRecipes(IVanillaRecipeFactory recipeFactory, RecipeMap recipeMap) {
      RecipeHolder<?> recipeHolder = recipeMap.byKey(SPONGE_RECIPE);
      if (recipeHolder != null && recipeHolder.value() instanceof SmeltingRecipe recipe) {
         ItemStack var8 = new ItemStack(Items.WET_SPONGE);
         if (!recipe.input().test(var8)) {
            return List.of();
         }

         ItemStack output = recipe.assemble(new SingleRecipeInput(var8));
         if (output.isEmpty()) {
            return List.of();
         }

         SlotDisplay fuel = new WithRemainder(new ItemSlotDisplay(Items.BUCKET), new ItemSlotDisplay(Items.WATER_BUCKET));
         RecipeHolder<SmeltingRecipe> jeiRecipe = recipeFactory.createSmeltingRecipe(
            Ingredient.of(Items.WET_SPONGE), fuel, output, recipe.cookingTime(), recipe.experience(), SPONGE_WITH_BUCKET
         );
         return List.of(jeiRecipe);
      } else {
         return List.of();
      }
   }
}
