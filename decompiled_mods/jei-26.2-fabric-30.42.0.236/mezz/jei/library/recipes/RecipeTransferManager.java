package mezz.jei.library.recipes;

import com.google.common.collect.ImmutableTable;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferListener;
import mezz.jei.api.recipe.transfer.IRecipeTransferManager;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.common.Constants;
import mezz.jei.common.util.ErrorUtil;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jspecify.annotations.Nullable;

public class RecipeTransferManager implements IRecipeTransferManager {
   private final ImmutableTable<Class<? extends AbstractContainerMenu>, IRecipeType<?>, IRecipeTransferHandler<?, ?>> recipeTransferHandlers;
   private final List<IRecipeTransferListener> recipeTransferListeners;
   private final Set<AbstractContainerMenu> unsupportedContainers = new HashSet<>();

   public RecipeTransferManager(
      ImmutableTable<Class<? extends AbstractContainerMenu>, IRecipeType<?>, IRecipeTransferHandler<?, ?>> recipeTransferHandlers,
      List<IRecipeTransferListener> recipeTransferListeners
   ) {
      this.recipeTransferHandlers = recipeTransferHandlers;
      this.recipeTransferListeners = List.copyOf(recipeTransferListeners);
   }

   @Override
   public <C extends AbstractContainerMenu, R> Optional<IRecipeTransferHandler<C, R>> getRecipeTransferHandler(C container, IRecipeCategory<R> recipeCategory) {
      ErrorUtil.checkNotNull(container, "container");
      ErrorUtil.checkNotNull(recipeCategory, "recipeCategory");
      MenuType<C> menuType = this.getMenuType(container);
      IRecipeType<R> recipeType = recipeCategory.getRecipeType();
      Class<? extends C> containerClass = (Class<? extends C>)container.getClass();
      Optional<IRecipeTransferHandler<C, R>> handler = this.getHandler(containerClass, menuType, recipeType);
      return handler.isPresent() ? handler : this.getHandler(containerClass, menuType, Constants.UNIVERSAL_RECIPE_TRANSFER_TYPE);
   }

   @Override
   public List<IRecipeTransferListener> getRecipeTransferListeners() {
      return this.recipeTransferListeners;
   }

   private <C extends AbstractContainerMenu> @Nullable MenuType<C> getMenuType(C container) {
      if (this.unsupportedContainers.contains(container)) {
         return null;
      }

      try {
         return container.getType();
      } catch (UnsupportedOperationException ignored) {
         this.unsupportedContainers.add(container);
         return null;
      }
   }

   private <C extends AbstractContainerMenu, R> Optional<IRecipeTransferHandler<C, R>> getHandler(
      Class<? extends C> containerClass, @Nullable MenuType<C> menuType, IRecipeType<?> recipeType
   ) {
      IRecipeTransferHandler<?, ?> handler = (IRecipeTransferHandler<?, ?>)this.recipeTransferHandlers.get(containerClass, recipeType);
      if (handler == null) {
         return Optional.empty();
      }

      Optional<? extends MenuType<?>> handlerMenuType = handler.getMenuType();
      if (!handlerMenuType.isEmpty() && !handlerMenuType.get().equals(menuType)) {
         return Optional.empty();
      }

      IRecipeTransferHandler<C, R> cast = (IRecipeTransferHandler<C, R>)handler;
      return Optional.of(cast);
   }
}
