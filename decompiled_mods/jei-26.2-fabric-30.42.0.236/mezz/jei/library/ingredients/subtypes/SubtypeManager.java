package mezz.jei.library.ingredients.subtypes;

import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.ISubtypeManager;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.common.ingredients.TypedIngredientUtil;
import mezz.jei.common.util.ErrorUtil;
import org.jspecify.annotations.Nullable;

public class SubtypeManager implements ISubtypeManager {
   private final SubtypeInterpreters interpreters;

   public SubtypeManager(SubtypeInterpreters interpreters) {
      this.interpreters = interpreters;
   }

   @Override
   public <T> @Nullable Object getSubtypeData(IIngredientTypeWithSubtypes<?, T> ingredientType, T ingredient, UidContext context) {
      ErrorUtil.checkNotNull(ingredientType, "ingredientType");
      ErrorUtil.checkNotNull(ingredient, "ingredient");
      ErrorUtil.checkNotNull(context, "type");
      ISubtypeInterpreter<T> interpreter = this.interpreters.get(ingredientType, ingredient);
      return interpreter == null ? null : interpreter.getSubtypeData(ingredient, context);
   }

   @Override
   public <B, T> @Nullable Object getSubtypeData(IIngredientTypeWithSubtypes<B, T> ingredientType, ITypedIngredient<T> typedIngredient, UidContext context) {
      ErrorUtil.checkNotNull(ingredientType, "ingredientType");
      ErrorUtil.checkNotNull(typedIngredient, "typedIngredient");
      ErrorUtil.checkNotNull(context, "type");
      ITypedIngredient<T> checkedIngredient = TypedIngredientUtil.checkTypedIngredientFromApi(typedIngredient);
      B ingredientBase = checkedIngredient.getBaseIngredient(ingredientType);
      ISubtypeInterpreter<T> interpreter = this.interpreters.getFromBase(ingredientType, ingredientBase);
      if (interpreter == null) {
         return null;
      }

      T ingredient = checkedIngredient.getIngredient();
      return interpreter.getSubtypeData(ingredient, context);
   }

   @Override
   public <T, B> boolean hasSubtypes(IIngredientTypeWithSubtypes<B, T> ingredientType, T ingredient) {
      ErrorUtil.checkNotNull(ingredientType, "ingredientType");
      ErrorUtil.checkNotNull(ingredient, "ingredient");
      return this.interpreters.contains(ingredientType, ingredient);
   }
}
