package net.fabricmc.fabric.api.recipe.v1.ingredient;

import java.util.stream.Stream;
import net.fabricmc.fabric.impl.recipe.ingredient.CustomIngredientImpl;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.Composite;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

public interface CustomIngredient {
   boolean test(ItemStack var1);

   Stream<Holder<Item>> items();

   boolean requiresTesting();

   CustomIngredientSerializer<?> getSerializer();

   default SlotDisplay display() {
      return new Composite(this.items().map(Ingredient::displayForSingleItem).toList());
   }

   @NonExtendable
   default Ingredient toVanilla() {
      return new CustomIngredientImpl(this);
   }
}
