package mezz.jei.common.platform;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.FireworkExplosion.Shape;
import net.minecraft.world.item.crafting.FireworkRocketRecipe;
import net.minecraft.world.item.crafting.FireworkStarFadeRecipe;
import net.minecraft.world.item.crafting.FireworkStarRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShieldDecorationRecipe;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.enchantment.Enchantment;

public interface IPlatformRecipeHelper {
   Ingredient getBase(SmithingRecipe var1);

   Optional<Ingredient> getAddition(SmithingRecipe var1);

   Optional<Ingredient> getTemplate(SmithingRecipe var1);

   IPlatformRecipeHelper.FireworkRocketRecipeData getFireworkRocketRecipeData(FireworkRocketRecipe var1);

   IPlatformRecipeHelper.FireworkStarRecipeData getFireworkStarRecipeData(FireworkStarRecipe var1);

   IPlatformRecipeHelper.FireworkStarFadeRecipeData getFireworkStarFadeRecipeData(FireworkStarFadeRecipe var1);

   IPlatformRecipeHelper.ShieldDecorationRecipeData getShieldDecorationRecipeData(ShieldDecorationRecipe var1);

   ItemStack getGrindstoneResult(GrindstoneMenu var1, ItemStack var2, ItemStack var3);

   String[] shrinkShapedRecipePattern(List<String> var1);

   boolean isItemEnchantable(ItemStack var1, Holder<Enchantment> var2);

   record FireworkRocketRecipeData(Ingredient shell, Ingredient fuel, Ingredient star, ItemStackTemplate result) {
   }

   record FireworkStarFadeRecipeData(Ingredient target, Ingredient dye, ItemStackTemplate result) {
   }

   record FireworkStarRecipeData(Map<Shape, Ingredient> shapes, Ingredient trail, Ingredient twinkle, Ingredient fuel, Ingredient dye, ItemStackTemplate result) {
   }

   record ShieldDecorationRecipeData(Ingredient banner, Ingredient target, ItemStackTemplate result) {
   }
}
