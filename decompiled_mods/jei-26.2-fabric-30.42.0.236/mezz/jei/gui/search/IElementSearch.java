package mezz.jei.gui.search;

import java.util.Collection;
import java.util.Set;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.gui.ingredients.IListElement;
import mezz.jei.gui.ingredients.IListElementInfo;
import org.jspecify.annotations.Nullable;

public interface IElementSearch {
   <T> void add(IListElementInfo<T> var1, IIngredientManager var2);

   Collection<IListElement<?>> getAllIngredients();

   void rebuildSearchIndexes(Set<ElementSearchIndex> var1, Collection<IListElementInfo<?>> var2);

   Set<IListElement<?>> getSearchResults(ElementPrefixParser.TokenInfo var1);

   <T> @Nullable IListElement<T> findElement(ITypedIngredient<T> var1, IIngredientHelper<T> var2);

   void logStatistics();
}
