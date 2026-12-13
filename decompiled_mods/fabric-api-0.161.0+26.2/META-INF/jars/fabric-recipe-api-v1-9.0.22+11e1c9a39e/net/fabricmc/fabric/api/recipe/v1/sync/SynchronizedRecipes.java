package net.fabricmc.fabric.api.recipe.v1.sync;

import java.util.Collection;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface SynchronizedRecipes {
   <I extends RecipeInput, T extends Recipe<I>> Stream<RecipeHolder<T>> getAllMatches(RecipeType<T> var1, I var2, Level var3);

   <I extends RecipeInput, T extends Recipe<I>> Collection<RecipeHolder<T>> getAllOfType(RecipeType<T> var1);

   default <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getFirstMatch(
      RecipeType<T> type, I input, Level level, @Nullable ResourceKey<Recipe<?>> recipe
   ) {
      RecipeHolder<T> recipeHolder = recipe != null ? this.get(type, recipe) : null;
      return this.getFirstMatch(type, input, level, recipeHolder);
   }

   default <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getFirstMatch(
      RecipeType<T> type, I input, Level level, @Nullable RecipeHolder<T> recipe
   ) {
      return recipe != null && recipe.value().matches(input, level) ? Optional.of(recipe) : this.getFirstMatch(type, input, level);
   }

   <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getFirstMatch(RecipeType<T> var1, I var2, Level var3);

   @Nullable RecipeHolder<?> get(ResourceKey<Recipe<?>> var1);

   default <T extends Recipe<?>> @Nullable RecipeHolder<T> get(RecipeType<T> type, ResourceKey<Recipe<?>> key) {
      RecipeHolder<?> recipeHolder = this.get(key);
      return (RecipeHolder<T>)(recipeHolder != null && recipeHolder.value().getType().equals(type) ? recipeHolder : null);
   }

   Collection<RecipeHolder<?>> recipes();
}
