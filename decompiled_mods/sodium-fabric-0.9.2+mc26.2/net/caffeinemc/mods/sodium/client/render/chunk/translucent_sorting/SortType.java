package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting;

public enum SortType {
   EMPTY_SECTION(false, true),
   NO_TRANSLUCENT(false, true),
   NONE(false, true),
   STATIC_NORMAL_RELATIVE(false, false),
   STATIC_TOPO(true, false),
   DYNAMIC(true, false);

   public final boolean needsDirectionMixing;
   public final boolean allowSliceReordering;

   SortType(boolean needsDirectionMixing, boolean allowSliceReordering) {
      this.needsDirectionMixing = needsDirectionMixing;
      this.allowSliceReordering = allowSliceReordering;
      if (needsDirectionMixing && allowSliceReordering) {
         throw new IllegalArgumentException("Invalid sort type");
      }
   }
}
