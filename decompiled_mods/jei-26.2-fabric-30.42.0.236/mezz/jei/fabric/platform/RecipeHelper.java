package mezz.jei.fabric.platform;

import java.util.List;
import java.util.Optional;
import mezz.jei.common.platform.IPlatformRecipeHelper;
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.FireworkRocketRecipe;
import net.minecraft.world.item.crafting.FireworkStarFadeRecipe;
import net.minecraft.world.item.crafting.FireworkStarRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShieldDecorationRecipe;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import net.minecraft.world.item.enchantment.Enchantment;

public class RecipeHelper implements IPlatformRecipeHelper {
   @Override
   public Ingredient getBase(SmithingRecipe recipe) {
      if (recipe instanceof SmithingTransformRecipe transformRecipe) {
         return transformRecipe.base;
      } else if (recipe instanceof SmithingTrimRecipe trimRecipe) {
         return trimRecipe.base;
      } else {
         throw new IllegalArgumentException("Unknown recipe type: " + recipe.getClass());
      }
   }

   @Override
   public IPlatformRecipeHelper.FireworkRocketRecipeData getFireworkRocketRecipeData(FireworkRocketRecipe recipe) {
      return new IPlatformRecipeHelper.FireworkRocketRecipeData(recipe.shell, recipe.fuel, recipe.star, recipe.result);
   }

   @Override
   public IPlatformRecipeHelper.FireworkStarRecipeData getFireworkStarRecipeData(FireworkStarRecipe recipe) {
      return new IPlatformRecipeHelper.FireworkStarRecipeData(recipe.shapes, recipe.trail, recipe.twinkle, recipe.fuel, recipe.dye, recipe.result);
   }

   @Override
   public IPlatformRecipeHelper.FireworkStarFadeRecipeData getFireworkStarFadeRecipeData(FireworkStarFadeRecipe recipe) {
      return new IPlatformRecipeHelper.FireworkStarFadeRecipeData(recipe.target, recipe.dye, recipe.result);
   }

   @Override
   public Optional<Ingredient> getAddition(SmithingRecipe recipe) {
      if (recipe instanceof SmithingTransformRecipe transformRecipe) {
         return transformRecipe.addition;
      } else if (recipe instanceof SmithingTrimRecipe trimRecipe) {
         return Optional.of(trimRecipe.addition);
      } else {
         throw new IllegalArgumentException("Unknown recipe type: " + recipe.getClass());
      }
   }

   @Override
   public Optional<Ingredient> getTemplate(SmithingRecipe recipe) {
      if (recipe instanceof SmithingTransformRecipe transformRecipe) {
         return transformRecipe.template;
      } else if (recipe instanceof SmithingTrimRecipe trimRecipe) {
         return Optional.of(trimRecipe.template);
      } else {
         throw new IllegalArgumentException("Unknown recipe type: " + recipe.getClass());
      }
   }

   @Override
   public IPlatformRecipeHelper.ShieldDecorationRecipeData getShieldDecorationRecipeData(ShieldDecorationRecipe recipe) {
      return new IPlatformRecipeHelper.ShieldDecorationRecipeData(recipe.banner, recipe.target, recipe.result);
   }

   @Override
   public ItemStack getGrindstoneResult(GrindstoneMenu grindstoneMenu, ItemStack input1, ItemStack input2) {
      return grindstoneMenu.computeResult(input1, input2);
   }

   @Override
   public String[] shrinkShapedRecipePattern(List<String> pattern) {
      return ShapedRecipePattern.shrink(pattern);
   }

   @Override
   public boolean isItemEnchantable(ItemStack stack, Holder<Enchantment> enchantment) {
      return true;
   }
}
