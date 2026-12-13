package mezz.jei.library.ingredients;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

final class RegisteredIngredientIndex<T> {
   private static final Logger LOGGER = LogManager.getLogger();
   private final IIngredientHelper<T> ingredientHelper;
   private final Map<Object, ITypedIngredient<T>> ingredientsByUid = new LinkedHashMap<>();
   private final Map<Object, List<ITypedIngredient<T>>> ingredientsByGroupingUid = new HashMap<>();

   RegisteredIngredientIndex(IIngredientHelper<T> ingredientHelper) {
      this.ingredientHelper = ingredientHelper;
   }

   public void addAll(Collection<ITypedIngredient<T>> ingredients) {
      ingredients.forEach(this::add);
   }

   public void add(ITypedIngredient<T> ingredient) {
      Object uid = this.getUid(ingredient);
      if (uid != null) {
         Object groupingUid = this.getGroupingUid(ingredient);
         ITypedIngredient<T> previous = this.ingredientsByUid.put(uid, ingredient);
         if (previous == null) {
            this.addToGroup(groupingUid, ingredient);
         } else {
            Object previousGroupingUid = this.getGroupingUid(previous);
            if (Objects.equals(previousGroupingUid, groupingUid)) {
               this.replaceInGroup(groupingUid, previous, ingredient);
            } else {
               this.removeFromGroup(previousGroupingUid, previous);
               this.addToGroup(groupingUid, ingredient);
            }
         }
      }
   }

   public void removeAll(Collection<ITypedIngredient<T>> ingredients) {
      ingredients.forEach(this::remove);
   }

   public void remove(ITypedIngredient<T> ingredient) {
      Object uid = this.getUid(ingredient);
      if (uid != null) {
         ITypedIngredient<T> removed = this.getIngredientByUid(uid);
         if (removed != null) {
            this.ingredientsByUid.remove(uid);
            Object groupingUid = this.getGroupingUid(removed);
            this.removeFromGroup(groupingUid, removed);
         }
      }
   }

   public @Nullable ITypedIngredient<T> getIngredientByUid(Object uid) {
      return this.ingredientsByUid.get(uid);
   }

   public @Unmodifiable List<ITypedIngredient<T>> getIngredientsByGroupingUid(Object groupingUid) {
      List<ITypedIngredient<T>> ingredients = this.ingredientsByGroupingUid.get(groupingUid);
      return ingredients == null ? List.of() : Collections.unmodifiableList(ingredients);
   }

   public @Unmodifiable Collection<ITypedIngredient<T>> getAllIngredients() {
      return Collections.unmodifiableCollection(this.ingredientsByUid.values());
   }

   private void addToGroup(@Nullable Object groupingUid, ITypedIngredient<T> ingredient) {
      if (groupingUid != null) {
         this.ingredientsByGroupingUid.computeIfAbsent(groupingUid, key -> new ArrayList<>()).add(ingredient);
      }
   }

   private void replaceInGroup(@Nullable Object groupingUid, ITypedIngredient<T> previous, ITypedIngredient<T> replacement) {
      if (groupingUid != null) {
         List<ITypedIngredient<T>> group = this.ingredientsByGroupingUid.get(groupingUid);
         if (group == null) {
            this.addToGroup(groupingUid, replacement);
         } else {
            for (int i = 0; i < group.size(); i++) {
               if (group.get(i) == previous) {
                  group.set(i, replacement);
                  return;
               }
            }

            group.add(replacement);
         }
      }
   }

   private void removeFromGroup(@Nullable Object groupingUid, ITypedIngredient<T> ingredient) {
      if (groupingUid != null) {
         List<ITypedIngredient<T>> group = this.ingredientsByGroupingUid.get(groupingUid);
         if (group != null) {
            for (int i = 0; i < group.size(); i++) {
               if (group.get(i) == ingredient) {
                  group.remove(i);
                  if (group.isEmpty()) {
                     this.ingredientsByGroupingUid.remove(groupingUid);
                  }

                  return;
               }
            }
         }
      }
   }

   private @Nullable Object getUid(ITypedIngredient<T> ingredient) {
      try {
         return this.ingredientHelper.getUid(ingredient, UidContext.Ingredient);
      } catch (RuntimeException e) {
         this.logBrokenIngredient(ingredient, e);
         return null;
      }
   }

   private @Nullable Object getGroupingUid(ITypedIngredient<T> ingredient) {
      try {
         return this.ingredientHelper.getGroupingUid(ingredient);
      } catch (RuntimeException e) {
         this.logBrokenIngredient(ingredient, e);
         return null;
      }
   }

   private void logBrokenIngredient(ITypedIngredient<T> ingredient, RuntimeException e) {
      try {
         String ingredientInfo = this.ingredientHelper.getErrorInfo(ingredient.getIngredient());
         LOGGER.warn("Found a broken ingredient {}", ingredientInfo, e);
      } catch (RuntimeException e2) {
         LOGGER.warn("Found a broken ingredient.", e2);
      }
   }
}
