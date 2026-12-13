package mezz.jei.api.recipe.types;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IRecipeType<T> {
   Identifier getUid();

   Class<? extends T> getRecipeClass();

   static <R extends Recipe<?>> IRecipeHolderType<R> create(RecipeType<R> vanillaRecipeType) {
      return IRecipeHolderType.create(vanillaRecipeType);
   }

   static <T> IRecipeType<T> create(Identifier uid, Class<? extends T> recipeClass) {
      return new IRecipeType.JeiRecipeType<>(uid, recipeClass);
   }

   static <T> IRecipeType<T> create(String nameSpace, String path, Class<? extends T> recipeClass) {
      Identifier uid = Identifier.fromNamespaceAndPath(nameSpace, path);
      return create(uid, recipeClass);
   }

   record JeiRecipeType<T>(Identifier uid, Class<? extends T> recipeClass) implements IRecipeType<T> {
      @Override
      public Identifier getUid() {
         return this.uid;
      }

      @Override
      public Class<? extends T> getRecipeClass() {
         return this.recipeClass;
      }
   }
}
