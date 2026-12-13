package mezz.jei.library.focus;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.ingredients.TypedIngredient;
import mezz.jei.common.ingredients.TypedIngredientUtil;
import mezz.jei.common.util.ErrorUtil;

public final class Focus<V> implements IFocus<V>, IFocusGroup {
   private final RecipeIngredientRole role;
   private final ITypedIngredient<V> value;

   public Focus(RecipeIngredientRole role, ITypedIngredient<V> value) {
      ErrorUtil.checkNotNull(role, "focus role");
      ErrorUtil.checkNotNull(value, "focus value");
      this.role = role;
      this.value = value;
   }

   @Override
   public ITypedIngredient<V> getTypedValue() {
      return this.value;
   }

   @Override
   public RecipeIngredientRole getRole() {
      return this.role;
   }

   @Override
   public <T> Optional<IFocus<T>> checkedCast(IIngredientType<T> ingredientType) {
      if (this.value.getType() == ingredientType) {
         Focus<T> cast = (Focus<T>)this;
         return Optional.of(cast);
      } else {
         return Optional.empty();
      }
   }

   public static <V> Focus<V> checkOne(IFocus<V> focus, IIngredientManager ingredientManager) {
      ErrorUtil.checkNotNull(focus, "focus");
      ITypedIngredient<V> value = focus.getTypedValue();
      ErrorUtil.checkNotNull(value, "focus typed value");
      RecipeIngredientRole role = focus.getRole();
      ErrorUtil.checkNotNull(role, "focus typed value role");
      return createFromApi(ingredientManager, role, value);
   }

   public static <V> Focus<V> createFromApi(IIngredientManager ingredientManager, RecipeIngredientRole role, IIngredientType<V> ingredientType, V value) {
      ITypedIngredient<V> typedIngredient = TypedIngredient.createAndFilterInvalid(ingredientManager, ingredientType, value, false);
      if (typedIngredient == null) {
         throw new IllegalArgumentException("Focus value is invalid: " + ErrorUtil.getIngredientInfo(value, ingredientType, ingredientManager));
      } else {
         return new Focus<>(role, typedIngredient);
      }
   }

   public static <V> Focus<V> createFromApi(IIngredientManager ingredientManager, RecipeIngredientRole role, ITypedIngredient<V> typedIngredient) {
      ITypedIngredient<V> checkedIngredient = TypedIngredientUtil.checkAndValidateTypedIngredientFromApi(ingredientManager, typedIngredient);
      if (checkedIngredient == null) {
         throw new IllegalArgumentException(
            "Focus value is invalid: " + ErrorUtil.getIngredientInfo(typedIngredient.getIngredient(), typedIngredient.getType(), ingredientManager)
         );
      } else {
         return new Focus<>(role, checkedIngredient);
      }
   }

   @Override
   public boolean isEmpty() {
      return false;
   }

   @Override
   public List<IFocus<?>> getAllFocuses() {
      return List.of(this);
   }

   @Override
   public Stream<IFocus<?>> getFocuses(RecipeIngredientRole role) {
      return role == this.role ? Stream.of(this) : Stream.empty();
   }

   @Override
   public <T> Stream<IFocus<T>> getFocuses(IIngredientType<T> ingredientType) {
      return this.checkedCast(ingredientType).stream();
   }

   @Override
   public <T> Stream<IFocus<T>> getFocuses(IIngredientType<T> ingredientType, RecipeIngredientRole role) {
      return role == this.role ? this.getFocuses(ingredientType) : Stream.empty();
   }
}
