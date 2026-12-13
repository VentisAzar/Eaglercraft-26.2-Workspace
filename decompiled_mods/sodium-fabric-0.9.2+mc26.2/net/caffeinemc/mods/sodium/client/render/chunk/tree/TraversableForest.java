package net.caffeinemc.mods.sodium.client.render.chunk.tree;

import net.caffeinemc.mods.sodium.client.render.chunk.lists.CoordinateSectionVisitor;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import net.minecraft.world.level.Level;

public interface TraversableForest<T extends TraversableTree> extends Forest<T> {
   void prepareForTraversal();

   void traverse(CoordinateSectionVisitor var1, Viewport var2, float var3);

   default boolean addPatch(int x, int y, int z) {
      return this.add(x, y, z, TraversableTree::addPatch);
   }

   static TraversableForest<TraversableTree> createTraversableForest(int baseOffsetX, int baseOffsetY, int baseOffsetZ, float buildDistance, Level level) {
      return BaseBiForest.checkApplicable(buildDistance, level)
         ? new TraversableBiForest(baseOffsetX, baseOffsetY, baseOffsetZ, buildDistance)
         : new TraversableMultiForest(baseOffsetX, baseOffsetY, baseOffsetZ, buildDistance);
   }
}
