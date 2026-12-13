package mezz.jei.api.ingredients;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.stream.Stream;
import mezz.jei.api.constants.Tags;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.DisplayContentsFactory;
import org.jspecify.annotations.Nullable;

public interface IIngredientHelper<V> {
   IIngredientType<V> getIngredientType();

   String getDisplayName(V var1);

   Object getUid(V var1, UidContext var2);

   default Object getUid(ITypedIngredient<V> typedIngredient, UidContext context) {
      return this.getUid(typedIngredient.getIngredient(), context);
   }

   default Object getGroupingUid(V ingredient) {
      return this.getUid(ingredient, UidContext.Ingredient);
   }

   default Object getGroupingUid(ITypedIngredient<V> typedIngredient) {
      return this.getGroupingUid(typedIngredient.getIngredient());
   }

   default boolean hasSubtypes(V ingredient) {
      return this.getIngredientType() instanceof IIngredientTypeWithSubtypes;
   }

   default String getDisplayModId(V ingredient) {
      return this.getIdentifier(ingredient).getNamespace();
   }

   default long getAmount(V ingredient) {
      return -1L;
   }

   default V copyWithAmount(V ingredient, long amount) {
      return this.copyIngredient(ingredient);
   }

   default Iterable<Integer> getColors(V ingredient) {
      return Collections.emptyList();
   }

   Identifier getIdentifier(V var1);

   @Deprecated(since = "27.0.0", forRemoval = true)
   default Identifier getResourceLocation(V ingredient) {
      return this.getIdentifier(ingredient);
   }

   default ItemStack getCheatItemStack(V ingredient) {
      return ItemStack.EMPTY;
   }

   V copyIngredient(V var1);

   default V normalizeIngredient(V ingredient) {
      return ingredient;
   }

   default boolean isValidIngredient(V ingredient) {
      return true;
   }

   default boolean isIngredientOnServer(V ingredient) {
      return true;
   }

   default Stream<Identifier> getTagStream(V ingredient) {
      return Stream.empty();
   }

   default boolean isHiddenFromRecipeViewersByTags(V ingredient) {
      return this.getTagStream(ingredient).anyMatch(Tags.HIDDEN_FROM_RECIPE_VIEWERS::equals);
   }

   default boolean isHiddenFromRecipeViewersByTags(ITypedIngredient<V> ingredient) {
      return this.isHiddenFromRecipeViewersByTags(ingredient.getIngredient());
   }

   String getErrorInfo(@Nullable V var1);

   default Optional<TagKey<?>> getTagKeyEquivalent(Collection<V> ingredients) {
      return Optional.empty();
   }

   default Optional<DisplayContentsFactory<V>> getDisplayContentsFactory() {
      return Optional.empty();
   }
}
