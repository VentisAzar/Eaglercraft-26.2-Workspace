package mezz.jei.api.ingredients.subtypes;

import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface ISubtypeInterpreter<T> {
   @Nullable Object getSubtypeData(T var1, UidContext var2);
}
