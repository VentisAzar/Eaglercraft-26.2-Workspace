package net.caffeinemc.mods.sodium.client.render.chunk;

public class RenderSectionFlags {
   public static final int HAS_BLOCK_GEOMETRY = 0;
   public static final int HAS_BLOCK_ENTITIES = 1;
   public static final int HAS_ANIMATED_SPRITES = 2;
   public static final int IS_BUILT = 3;
   public static final int MASK_HAS_BLOCK_GEOMETRY = 1;
   public static final int MASK_HAS_BLOCK_ENTITIES = 2;
   public static final int MASK_HAS_ANIMATED_SPRITES = 4;
   public static final int MASK_IS_BUILT = 8;
   public static final int MASK_NEEDS_RENDER = 7;
   public static final int NONE = 0;

   public static boolean isInvisible(int flags) {
      return (flags & 7) == 0;
   }

   public static boolean renderingMoreTypesNow(int prevFlags, int newFlags) {
      return (newFlags & 7 & ~(prevFlags & 7)) != 0;
   }
}
