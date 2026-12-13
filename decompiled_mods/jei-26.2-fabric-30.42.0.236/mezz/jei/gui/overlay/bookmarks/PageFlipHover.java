package mezz.jei.gui.overlay.bookmarks;

import java.util.function.LongSupplier;
import org.jspecify.annotations.Nullable;

final class PageFlipHover {
   static final long FLIP_DELAY_MS = 500L;
   private final LongSupplier currentTimeMillis;
   private PageFlipHover.@Nullable Direction hoveredDirection;
   private long hoverStartMillis;

   PageFlipHover(LongSupplier currentTimeMillis) {
      this.currentTimeMillis = currentTimeMillis;
   }

   PageFlipHover.@Nullable Direction update(PageFlipHover.@Nullable Direction hoveredDirection) {
      long now = this.currentTimeMillis.getAsLong();
      if (this.hoveredDirection != hoveredDirection) {
         this.hoveredDirection = hoveredDirection;
         this.hoverStartMillis = now;
         return null;
      } else if (hoveredDirection != null && now - this.hoverStartMillis >= 500L) {
         this.hoverStartMillis = now;
         return hoveredDirection;
      } else {
         return null;
      }
   }

   enum Direction {
      NEXT,
      PREVIOUS;
   }
}
