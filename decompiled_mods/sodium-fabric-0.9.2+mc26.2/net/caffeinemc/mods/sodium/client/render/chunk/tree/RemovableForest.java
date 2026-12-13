package net.caffeinemc.mods.sodium.client.render.chunk.tree;

public interface RemovableForest<T extends RemovableTree> extends TraversableForest<T> {
   void remove(int var1, int var2, int var3);
}
