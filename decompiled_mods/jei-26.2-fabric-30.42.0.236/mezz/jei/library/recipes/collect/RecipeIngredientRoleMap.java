package mezz.jei.library.recipes.collect;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.library.ingredients.RecipeIngredientSupplier;
import mezz.jei.library.ingredients.SlotDisplayData;
import mezz.jei.library.ingredients.SlotIngredient;
import org.jetbrains.annotations.UnmodifiableView;

public class RecipeIngredientRoleMap {
   private final RecipeIngredientTable recipeTable = new RecipeIngredientTable();
   private final IngredientUidIndex<Set<IRecipeType<?>>> ingredientUidToCategoryMap = new IngredientUidIndex<>();
   private final IngredientUidIndex<Set<IRecipeType<?>>> craftingStationUidToRecipeCategoryMap = new IngredientUidIndex<>();
   private final Comparator<IRecipeType<?>> recipeTypeComparator;
   private final IIngredientManager ingredientManager;
   private final RecipeIngredientRole role;

   public RecipeIngredientRoleMap(Comparator<IRecipeType<?>> recipeTypeComparator, IIngredientManager ingredientManager, RecipeIngredientRole role) {
      this.recipeTypeComparator = recipeTypeComparator;
      this.ingredientManager = ingredientManager;
      this.role = role;
   }

   public <T> Stream<IRecipeType<?>> getRecipeTypes(ITypedIngredient<T> ingredient) {
      IIngredientType<T> ingredientType = ingredient.getType();
      IIngredientHelper<T> ingredientHelper = this.ingredientManager.getIngredientHelper(ingredientType);
      Object exactUid = ingredientHelper.getUid(ingredient, UidContext.Recipe);
      Object groupingUid = ingredientHelper.getGroupingUid(ingredient);
      MatchBuckets<Set<IRecipeType<?>>> recipeTypes = this.ingredientUidToCategoryMap.get(ingredientType, exactUid, groupingUid);
      Set<IRecipeType<?>> catalystRecipeTypes = this.craftingStationUidToRecipeCategoryMap.get(ingredientType, exactUid).exact();
      return Stream.of(recipeTypes.exact(), recipeTypes.grouping(), catalystRecipeTypes)
         .filter(Objects::nonNull)
         .flatMap(Collection::stream)
         .distinct()
         .sorted(this.recipeTypeComparator);
   }

   public <T> void addCraftingStationForCategory(IRecipeType<?> recipeType, ITypedIngredient<T> ingredient) {
      IIngredientType<T> ingredientType = ingredient.getType();
      IIngredientHelper<T> ingredientHelper = this.ingredientManager.getIngredientHelper(ingredientType);
      Object exactUid = ingredientHelper.getUid(ingredient, UidContext.Recipe);
      this.craftingStationUidToRecipeCategoryMap.computeExactIfAbsent(ingredientType, exactUid, ObjectOpenHashSet::new).add(recipeType);
   }

   public <T> @UnmodifiableView List<T> getRecipes(IRecipeType<T> recipeType, ITypedIngredient<?> ingredient) {
      return this.getRecipes(recipeType, ingredient.getType(), ingredient);
   }

   public <T> boolean isCraftingStationForRecipeCategory(IRecipeType<T> recipeType, ITypedIngredient<?> ingredient) {
      return this.isCraftingStationForRecipeCategory(recipeType, ingredient.getType(), ingredient);
   }

   private <T, I> List<T> getRecipes(IRecipeType<T> recipeType, IIngredientType<I> ingredientType, ITypedIngredient<?> ingredient) {
      ITypedIngredient<I> typedIngredient = ingredient.cast(ingredientType);
      if (typedIngredient == null) {
         return List.of();
      }

      IIngredientHelper<I> ingredientHelper = this.ingredientManager.getIngredientHelper(ingredientType);
      Object exactUid = ingredientHelper.getUid(typedIngredient, UidContext.Recipe);
      Object groupingUid = ingredientHelper.getGroupingUid(typedIngredient);
      return this.recipeTable.get(recipeType, ingredientType, exactUid, groupingUid);
   }

   private <T, I> boolean isCraftingStationForRecipeCategory(IRecipeType<T> recipeType, IIngredientType<I> ingredientType, ITypedIngredient<?> ingredient) {
      ITypedIngredient<I> typedIngredient = ingredient.cast(ingredientType);
      if (typedIngredient == null) {
         return false;
      }

      IIngredientHelper<I> ingredientHelper = this.ingredientManager.getIngredientHelper(ingredientType);
      Object exactUid = ingredientHelper.getUid(typedIngredient, UidContext.Recipe);
      Set<IRecipeType<?>> craftingStationTypes = this.craftingStationUidToRecipeCategoryMap.get(ingredientType, exactUid).exact();
      return craftingStationTypes == null ? false : craftingStationTypes.contains(recipeType);
   }

   public <T> void addRecipe(IRecipeType<T> recipeType, T recipe, RecipeIngredientSupplier ingredientSupplier) {
      IngredientUidIndex<Boolean> ingredientUids = new IngredientUidIndex<>();

      for (SlotIngredient<?> ingredient : ingredientSupplier.getSlotIngredients(this.role)) {
         this.addRecipeIngredient(ingredient, ingredientUids);
      }

      ingredientUids.forEach((ingredientType, uid, buckets) -> {
         if (buckets.exact() != null) {
            this.ingredientUidToCategoryMap.computeExactIfAbsent(ingredientType, uid, () -> new ObjectOpenHashSet(2)).add(recipeType);
            this.recipeTable.addExact(recipe, recipeType, ingredientType, uid);
         }

         if (buckets.grouping() != null) {
            this.ingredientUidToCategoryMap.computeGroupingIfAbsent(ingredientType, uid, () -> new ObjectOpenHashSet(2)).add(recipeType);
            this.recipeTable.addGrouping(recipe, recipeType, ingredientType, uid);
         }
      });
   }

   public void compact() {
      this.recipeTable.compact();
   }

   private <T> void addRecipeIngredient(SlotIngredient<T> slotIngredient, IngredientUidIndex<Boolean> ingredientUids) {
      SlotDisplayData<T> slotDisplayData = slotIngredient.slotDisplayData();
      ITypedIngredient<T> typedIngredient = slotIngredient.typedIngredient();
      IIngredientType<T> ingredientType = typedIngredient.getType();
      IIngredientHelper<T> ingredientHelper = this.ingredientManager.getIngredientHelper(ingredientType);
      if (slotDisplayData != null && slotDisplayData.info().matchesAllSubtypes()) {
         Object groupingUid = ingredientHelper.getGroupingUid(typedIngredient);
         ingredientUids.computeGroupingIfAbsent(ingredientType, groupingUid, () -> Boolean.TRUE);
      } else {
         Object exactUid = ingredientHelper.getUid(typedIngredient, UidContext.Recipe);
         ingredientUids.computeExactIfAbsent(ingredientType, exactUid, () -> Boolean.TRUE);
      }
   }
}
