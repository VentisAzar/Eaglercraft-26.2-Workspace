package net.caffeinemc.mods.sodium.client.render.chunk;

public class ChunkUpdateTypes {
   public static final int SORT = 1;
   public static final int REBUILD = 2;
   public static final int IMPORTANT = 4;
   public static final int INITIAL_BUILD = 8;

   public static int join(int from, int to) {
      return from | to;
   }

   public static boolean isSort(int type) {
      return (type & 1) != 0;
   }

   public static boolean isRebuild(int type) {
      return (type & 2) != 0;
   }

   public static boolean isImportant(int type) {
      return (type & 4) != 0;
   }

   public static boolean isInitialBuild(int type) {
      return (type & 8) != 0;
   }

   public static boolean isRebuildWithSort(int type) {
      return (isRebuild(type) || isInitialBuild(type)) && isSort(type);
   }

   public static DeferMode getDeferMode(int type, DeferMode importantRebuildDeferMode, DeferMode importantSortDeferMode) {
      if (isImportant(type)) {
         return isRebuild(type) ? importantRebuildDeferMode : importantSortDeferMode;
      } else {
         return DeferMode.ALWAYS;
      }
   }

   public static int getPriorityValue(int type) {
      if (isInitialBuild(type)) {
         return 0;
      } else {
         return isRebuild(type) ? 1 : 2;
      }
   }
}
