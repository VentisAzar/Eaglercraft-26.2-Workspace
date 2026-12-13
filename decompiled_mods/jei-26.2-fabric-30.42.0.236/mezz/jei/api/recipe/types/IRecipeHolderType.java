package mezz.jei.api.recipe.types;

import com.google.common.base.Suppliers;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IRecipeHolderType<T extends Recipe<?>> extends IRecipeType<RecipeHolder<T>> {
   static <R extends Recipe<?>> IRecipeHolderType<R> create(RecipeType<R> vanillaRecipeType) {
      return new IRecipeHolderType.JeiRecipeHolderType<>(vanillaRecipeType);
   }

   static <R extends Recipe<?>> IRecipeHolderType<R> create(Identifier recipeId) {
      return new IRecipeHolderType.JeiRecipeHolderType<>(recipeId);
   }

   static <R extends Recipe<?>> Supplier<IRecipeHolderType<R>> createDeferred(Supplier<RecipeType<R>> vanillaRecipeType) {
      return Suppliers.memoize(() -> create(vanillaRecipeType.get()));
   }

   record JeiRecipeHolderType<T extends Recipe<?>>(Identifier uid) implements IRecipeHolderType<T> {
      JeiRecipeHolderType(RecipeType<T> vanillaRecipeType) {
         this(getUid(vanillaRecipeType));
      }

      private static Identifier getUid(RecipeType<?> recipeType) {
         Identifier uid = BuiltInRegistries.RECIPE_TYPE.getKey(recipeType);
         if (uid == null) {
            throw new IllegalArgumentException("Vanilla Recipe Type must be registered before using it here. %s".formatted(recipeType));
         } else {
            return uid;
         }
      }

      @Override
      public Identifier getUid() {
         return this.uid;
      }

      @Override
      public Class<? extends RecipeHolder<T>> getRecipeClass() {
         return RecipeHolder.class;
      }
   }
}
