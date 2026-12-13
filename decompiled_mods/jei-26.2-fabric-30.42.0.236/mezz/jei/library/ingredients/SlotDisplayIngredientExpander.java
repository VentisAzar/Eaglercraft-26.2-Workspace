package mezz.jei.library.ingredients;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.common.ingredients.TypedIngredient;
import org.jspecify.annotations.Nullable;

public final class SlotDisplayIngredientExpander {
   private SlotDisplayIngredientExpander() {
   }

   public static Stream<@Nullable SlotIngredient<?>> streamForDisplay(
      IIngredientManagerInternal ingredientManager, List<? extends @Nullable SlotIngredient<?>> ingredients
   ) {
      return streamForDisplay(ingredientManager, ingredients, List.of());
   }

   public static Stream<@Nullable SlotIngredient<?>> streamForDisplay(
      IIngredientManagerInternal ingredientManager, List<? extends @Nullable SlotIngredient<?>> ingredients, IFocusGroup focusGroup, RecipeIngredientRole role
   ) {
      List<IFocus<?>> focuses = focusGroup.getFocuses(role).toList();
      return streamForDisplay(ingredientManager, ingredients, focuses);
   }

   private static Stream<@Nullable SlotIngredient<?>> streamForDisplay(
      IIngredientManagerInternal ingredientManager, List<? extends @Nullable SlotIngredient<?>> ingredients, List<IFocus<?>> focuses
   ) {
      Map<SlotDisplayData<?>, Set<SlotDisplayIngredientExpander.ExpansionKey>> expandedGroups = new IdentityHashMap<>();
      return ingredients.stream()
         .flatMap(
            ingredient -> ingredient == null
               ? Stream.of((SlotIngredient<?>)null)
               : streamForDisplay(ingredientManager, (SlotIngredient<?>)ingredient, focuses, expandedGroups)
         );
   }

   private static <T> Stream<SlotIngredient<?>> streamForDisplay(
      IIngredientManagerInternal ingredientManager,
      SlotIngredient<T> ingredient,
      List<IFocus<?>> focuses,
      Map<SlotDisplayData<?>, Set<SlotDisplayIngredientExpander.ExpansionKey>> expandedGroups
   ) {
      SlotDisplayData<T> slotDisplayData = ingredient.slotDisplayData();
      if (slotDisplayData != null && slotDisplayData.info().matchesAllSubtypes()) {
         ITypedIngredient<T> typedIngredient = ingredient.typedIngredient();
         IIngredientType<T> ingredientType = typedIngredient.getType();
         IIngredientHelper<T> ingredientHelper = ingredientManager.getIngredientHelper(ingredientType);
         Object groupingUid = ingredientHelper.getGroupingUid(typedIngredient);
         List<ITypedIngredient<T>> focusedIngredients = getFocusedIngredients(ingredientType, ingredientHelper, groupingUid, focuses);
         List<ITypedIngredient<T>> replacements;
         if (focusedIngredients.isEmpty()) {
            replacements = ingredientManager.getGroupedIngredients(typedIngredient);
         } else {
            replacements = focusedIngredients;
         }

         if (replacements.isEmpty()) {
            return Stream.of(ingredient);
         }

         long amount = ingredientHelper.getAmount(typedIngredient.getIngredient());
         SlotDisplayIngredientExpander.ExpansionKey expansionKey = new SlotDisplayIngredientExpander.ExpansionKey(ingredientType, groupingUid, amount);
         Set<SlotDisplayIngredientExpander.ExpansionKey> displayGroups = expandedGroups.computeIfAbsent(slotDisplayData, key -> new HashSet<>());
         return !displayGroups.add(expansionKey)
            ? Stream.empty()
            : replacements.stream()
               .map(replacement -> copyWithAmount((ITypedIngredient<T>)replacement, ingredientHelper, amount))
               .map(replacement -> new SlotIngredient<>((ITypedIngredient<T>)replacement, slotDisplayData));
      } else {
         return Stream.of(ingredient);
      }
   }

   private static <T> ITypedIngredient<T> copyWithAmount(ITypedIngredient<T> ingredient, IIngredientHelper<T> ingredientHelper, long amount) {
      T value = ingredient.getIngredient();
      if (amount >= 0L && ingredientHelper.getAmount(value) != amount) {
         T copy = ingredientHelper.copyWithAmount(value, amount);
         return TypedIngredient.createUnvalidated(ingredient.getType(), copy);
      } else {
         return ingredient;
      }
   }

   private static <T> List<ITypedIngredient<T>> getFocusedIngredients(
      IIngredientType<T> ingredientType, IIngredientHelper<T> ingredientHelper, Object groupingUid, List<IFocus<?>> focuses
   ) {
      return focuses.isEmpty()
         ? List.of()
         : focuses.stream()
            .map(IFocus::getTypedValue)
            .map(focus -> focus.cast(ingredientType))
            .filter(Objects::nonNull)
            .filter(focus -> groupingUid.equals(ingredientHelper.getGroupingUid((ITypedIngredient<T>)focus)))
            .toList();
   }

   private record ExpansionKey(IIngredientType<?> ingredientType, Object groupingUid, long amount) {
   }
}
