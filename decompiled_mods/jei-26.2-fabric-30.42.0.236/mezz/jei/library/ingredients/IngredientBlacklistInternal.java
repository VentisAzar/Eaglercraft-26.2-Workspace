package mezz.jei.library.ingredients;

import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IIngredientVisibility;

public class IngredientBlacklistInternal implements IIngredientManager.IIngredientListener, IIngredientVisibility.IListener {
   private final IIngredientManager ingredientManager;
   private final Set<Object> removedIngredientUids = new HashSet<>();
   private final Map<UidContext, Set<Object>> hiddenIngredientUids = new EnumMap<>(UidContext.class);
   private WeakReference<IngredientVisibility> ingredientVisibilityRef = new WeakReference<>(null);

   public IngredientBlacklistInternal(IIngredientManager ingredientManager) {
      this.ingredientManager = ingredientManager;
   }

   public <V> boolean isIngredientBlacklistedByApi(ITypedIngredient<V> typedIngredient, IIngredientHelper<V> ingredientHelper, UidContext context) {
      return this.isIngredientRemoved(typedIngredient, ingredientHelper) ? true : this.isIngredientHidden(typedIngredient, ingredientHelper, context);
   }

   private <V> boolean isIngredientRemoved(ITypedIngredient<V> typedIngredient, IIngredientHelper<V> ingredientHelper) {
      Object uid = ingredientHelper.getUid(typedIngredient, UidContext.Ingredient);
      Object groupingUid = ingredientHelper.getGroupingUid(typedIngredient);
      return containsUid(this.removedIngredientUids, uid, groupingUid);
   }

   private <V> boolean isIngredientHidden(ITypedIngredient<V> typedIngredient, IIngredientHelper<V> ingredientHelper, UidContext context) {
      Set<Object> hiddenUids = this.hiddenIngredientUids.get(context);
      if (hiddenUids == null) {
         return false;
      }

      Object uid = ingredientHelper.getUid(typedIngredient, context);
      Object groupingUid = ingredientHelper.getGroupingUid(typedIngredient);
      return containsUid(hiddenUids, uid, groupingUid);
   }

   private static boolean containsUid(Set<Object> uids, Object uid, Object groupingUid) {
      return uid.equals(groupingUid) ? uids.contains(uid) : uids.contains(uid) || uids.contains(groupingUid);
   }

   public void registerListener(IngredientVisibility ingredientVisibility) {
      this.ingredientVisibilityRef = new WeakReference<>(ingredientVisibility);
   }

   @Override
   public <V> void onIngredientsAdded(IIngredientHelper<V> ingredientHelper, Collection<ITypedIngredient<V>> ingredients) {
      for (ITypedIngredient<V> ingredient : ingredients) {
         Object uid = ingredientHelper.getUid(ingredient, UidContext.Ingredient);
         if (this.removedIngredientUids.remove(uid)) {
            Set<UidContext> visibleContexts = EnumSet.allOf(UidContext.class);
            visibleContexts.removeIf(context -> this.isIngredientHidden(ingredient, ingredientHelper, context));
            if (!visibleContexts.isEmpty()) {
               this.notifyListenersOfVisibilityChange(ingredient, visibleContexts, true);
            }
         }
      }
   }

   @Override
   public <V> void onIngredientsRemoved(IIngredientHelper<V> ingredientHelper, Collection<ITypedIngredient<V>> ingredients) {
      for (ITypedIngredient<V> ingredient : ingredients) {
         Object uid = ingredientHelper.getUid(ingredient, UidContext.Ingredient);
         if (this.removedIngredientUids.add(uid)) {
            Set<UidContext> changedContexts = EnumSet.allOf(UidContext.class);
            changedContexts.removeIf(context -> this.isIngredientHidden(ingredient, ingredientHelper, context));
            if (!changedContexts.isEmpty()) {
               this.notifyListenersOfVisibilityChange(ingredient, changedContexts, false);
            }
         }
      }
   }

   @Override
   public <V> void onIngredientVisibilityChanged(ITypedIngredient<V> ingredient, boolean visible) {
      this.onIngredientsVisibilityChanged(Set.of(ingredient), Set.of(UidContext.values()), visible);
   }

   @Override
   public <V> void onIngredientsVisibilityChanged(Collection<ITypedIngredient<V>> ingredients, Collection<UidContext> contexts, boolean visible) {
      for (ITypedIngredient<V> ingredient : ingredients) {
         IIngredientHelper<V> ingredientHelper = this.ingredientManager.getIngredientHelper(ingredient.getType());
         Set<UidContext> changedContexts = this.updateHiddenContexts(ingredient, ingredientHelper, contexts, visible);
         if (!this.isIngredientRemoved(ingredient, ingredientHelper) && !changedContexts.isEmpty()) {
            this.notifyListenersOfVisibilityChange(ingredient, changedContexts, visible);
         }
      }
   }

   private <V> Set<UidContext> updateHiddenContexts(
      ITypedIngredient<V> ingredient, IIngredientHelper<V> ingredientHelper, Collection<UidContext> contexts, boolean visible
   ) {
      Set<UidContext> changedContexts = EnumSet.noneOf(UidContext.class);

      for (UidContext context : contexts) {
         Object uid = ingredientHelper.getUid(ingredient, context);
         Set<Object> hiddenUids = this.hiddenIngredientUids.computeIfAbsent(context, key -> new HashSet<>());
         boolean changed;
         if (visible) {
            changed = hiddenUids.remove(uid);
            if (hiddenUids.isEmpty()) {
               this.hiddenIngredientUids.remove(context);
            }
         } else {
            changed = hiddenUids.add(uid);
         }

         if (changed) {
            changedContexts.add(context);
         }
      }

      return changedContexts;
   }

   private <T> void notifyListenersOfVisibilityChange(ITypedIngredient<T> ingredient, Collection<UidContext> contexts, boolean visible) {
      IngredientVisibility ingredientVisibility = this.ingredientVisibilityRef.get();
      if (ingredientVisibility != null) {
         ingredientVisibility.notifyListeners(Set.of(ingredient), contexts, visible);
      }
   }
}
