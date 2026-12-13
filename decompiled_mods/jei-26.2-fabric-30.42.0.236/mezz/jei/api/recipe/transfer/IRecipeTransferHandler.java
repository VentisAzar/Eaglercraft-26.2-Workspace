package mezz.jei.api.recipe.transfer;

import java.util.Optional;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jspecify.annotations.Nullable;

public interface IRecipeTransferHandler<C extends AbstractContainerMenu, R> {
   Class<? extends C> getContainerClass();

   Optional<MenuType<C>> getMenuType();

   IRecipeType<R> getRecipeType();

   @Deprecated(since = "30.30.0", forRemoval = true)
   @Nullable IRecipeTransferError transferRecipe(C var1, R var2, IRecipeSlotsView var3, Player var4, boolean var5, boolean var6);

   default @Nullable IRecipeTransferError transferRecipe(IRecipeTransferContext<R, C> context, boolean doTransfer) {
      return this.transferRecipe(
         context.getContainer(), context.getRecipe(), context.getRecipeSlots(), context.getPlayer(), context.isMaxTransfer(), doTransfer
      );
   }
}
