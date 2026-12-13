package mezz.jei.gui.search;

import java.util.Collection;
import mezz.jei.common.search.PrefixInfo;
import mezz.jei.gui.ingredients.IListElement;
import mezz.jei.gui.ingredients.IListElementInfo;

public interface ISearchCompletionProvider {
   long getCompletionRevision();

   Collection<PrefixInfo<IListElementInfo<?>, IListElement<?>>> getAllPrefixInfos();

   Collection<IListElementInfo<?>> getAllElementInfos();
}
