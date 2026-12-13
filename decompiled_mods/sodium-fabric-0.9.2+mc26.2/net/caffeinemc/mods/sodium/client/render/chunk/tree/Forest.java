package net.caffeinemc.mods.sodium.client.render.chunk.tree;

import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;

public interface Forest<T extends Tree> {
   default void add(int x, int y, int z) {
      this.add(x, y, z, Tree::add);
   }

   boolean add(int var1, int var2, int var3, Forest.TreeAddMethod<T> var4);

   default void add(RenderSection section) {
      this.add(section.getChunkX(), section.getChunkY(), section.getChunkZ());
   }

   int getPresence(int var1, int var2, int var3);

   default boolean isSectionPresent(int x, int y, int z) {
      return this.getPresence(x, y, z) == 1;
   }

   @FunctionalInterface
   interface TreeAddMethod<T extends Tree> {
      int add(T var1, int var2, int var3, int var4);
   }
}
