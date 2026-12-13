package mezz.jei.library.plugins.vanilla.brewing;

import java.util.List;
import mezz.jei.api.recipe.vanilla.IJeiBrewingRecipe;
import mezz.jei.library.plugins.vanilla.ingredients.subtypes.PotionSubtypeInterpreter;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class JeiBrewingRecipe implements IJeiBrewingRecipe {
   private final List<ItemStack> ingredients;
   private final List<ItemStack> potionInputs;
   private final ItemStack potionOutput;
   private final Identifier uid;
   private final BrewingRecipeUtil brewingRecipeUtil;

   public JeiBrewingRecipe(
      List<ItemStack> ingredients, List<ItemStack> potionInputs, ItemStack potionOutput, Identifier uid, BrewingRecipeUtil brewingRecipeUtil
   ) {
      this.ingredients = List.copyOf(ingredients);
      this.potionInputs = List.copyOf(potionInputs);
      this.potionOutput = potionOutput;
      this.uid = uid;
      this.brewingRecipeUtil = brewingRecipeUtil;
      brewingRecipeUtil.addRecipe(potionInputs, potionOutput);
   }

   @Override
   public List<ItemStack> getPotionInputs() {
      return this.potionInputs;
   }

   @Override
   public List<ItemStack> getIngredients() {
      return this.ingredients;
   }

   @Override
   public ItemStack getPotionOutput() {
      return this.potionOutput;
   }

   @Override
   public Identifier getUid() {
      return this.uid;
   }

   @Override
   public int getBrewingSteps() {
      return this.brewingRecipeUtil.getBrewingSteps(this.potionOutput);
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof JeiBrewingRecipe other ? this.uid.equals(other.uid) : false;
   }

   @Override
   public int hashCode() {
      return this.uid.hashCode();
   }

   @Override
   public String toString() {
      ItemStack input = this.potionInputs.getFirst();
      String inputName = PotionSubtypeInterpreter.INSTANCE.getStringName(input);
      String outputName = PotionSubtypeInterpreter.INSTANCE.getStringName(this.potionOutput);
      return this.ingredients + " + [" + input.getItem() + " " + inputName + "] = [" + this.potionOutput + " " + outputName + "]";
   }
}
