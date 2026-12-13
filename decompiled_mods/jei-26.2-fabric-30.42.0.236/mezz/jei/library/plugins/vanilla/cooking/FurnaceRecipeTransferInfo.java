package mezz.jei.library.plugins.vanilla.cooking;

import java.util.List;
import java.util.Optional;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.AnyFuel;

public class FurnaceRecipeTransferInfo implements IRecipeTransferInfo<FurnaceMenu, Object> {
   @Override
   public Class<? extends FurnaceMenu> getContainerClass() {
      return FurnaceMenu.class;
   }

   @Override
   public Optional<MenuType<FurnaceMenu>> getMenuType() {
      return Optional.of(MenuType.FURNACE);
   }

   @Override
   public IRecipeType<Object> getRecipeType() {
      return RecipeTypes.SMELTING;
   }

   public boolean canHandle(FurnaceMenu container, Object recipe) {
      return true;
   }

   public List<Slot> getRecipeSlots(FurnaceMenu container, Object recipe) {
      return hasSpecificFuel(recipe) ? List.of(container.getSlot(0), container.getSlot(1)) : List.of(container.getSlot(0));
   }

   public List<Slot> getInventorySlots(FurnaceMenu container, Object recipe) {
      return container.slots.subList(3, 39);
   }

   private static boolean hasSpecificFuel(Object recipe) {
      if (recipe instanceof RecipeHolder<?> recipeHolder && recipeHolder.value() instanceof SmeltingRecipe smeltingRecipe) {
         RecipeDisplay display = (RecipeDisplay)smeltingRecipe.display().getFirst();
         return display instanceof FurnaceRecipeDisplay furnaceRecipeDisplay && !(furnaceRecipeDisplay.fuel() instanceof AnyFuel);
      } else {
         return false;
      }
   }
}
