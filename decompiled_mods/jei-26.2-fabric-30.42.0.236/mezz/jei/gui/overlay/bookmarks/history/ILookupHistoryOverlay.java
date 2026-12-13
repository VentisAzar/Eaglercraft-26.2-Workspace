package mezz.jei.gui.overlay.bookmarks.history;

import java.util.Set;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.common.util.ImmutablePoint2i;
import mezz.jei.common.util.ImmutableRect2i;
import org.jspecify.annotations.Nullable;

public interface ILookupHistoryOverlay {
   boolean isDisplayedOnThisSide();

   int getDisplayHeight();

   boolean isBackgroundEnabled();

   void setResizeBounds(ImmutableRect2i var1, VerticalAlignment var2);

   ImmutableRect2i getBackgroundArea();

   void close();

   void updateBounds(ImmutableRect2i var1, Set<ImmutableRect2i> var2, @Nullable ImmutablePoint2i var3);

   void updateLayout();
}
