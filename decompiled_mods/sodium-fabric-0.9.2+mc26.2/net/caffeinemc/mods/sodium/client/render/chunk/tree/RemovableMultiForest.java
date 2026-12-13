package net.caffeinemc.mods.sodium.client.render.chunk.tree;

import it.unimi.dsi.fastutil.longs.Long2ReferenceLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.Comparator;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.CoordinateSectionVisitor;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import net.minecraft.core.SectionPos;

public class RemovableMultiForest implements RemovableForest<RemovableTree> {
   private final Long2ReferenceLinkedOpenHashMap<RemovableTree> trees;
   private final ReferenceArrayList<RemovableTree> treeSortList = new ReferenceArrayList();
   private RemovableTree lastTree;
   private boolean treesAreReady = true;

   public RemovableMultiForest(float buildDistance) {
      this.trees = new Long2ReferenceLinkedOpenHashMap(getCapacity(buildDistance));
   }

   private static int getCapacity(float buildDistance) {
      int forestDim = BaseMultiForest.forestDimFromBuildDistance(buildDistance) + 1;
      return forestDim * forestDim * forestDim;
   }

   public void ensureCapacity(float buildDistance) {
      this.trees.ensureCapacity(getCapacity(buildDistance));
   }

   @Override
   public void prepareForTraversal() {
      if (!this.treesAreReady) {
         ObjectIterator<RemovableTree> it = this.trees.values().iterator();

         while (it.hasNext()) {
            RemovableTree tree = (RemovableTree)it.next();
            tree.prepareForTraversal();
            if (tree.isEmpty()) {
               it.remove();
               if (this.lastTree == tree) {
                  this.lastTree = null;
               }
            }
         }

         this.treesAreReady = true;
      }
   }

   @Override
   public void traverse(CoordinateSectionVisitor visitor, Viewport viewport, float distanceLimit) {
      CameraTransform transform = viewport.getTransform();
      int cameraSectionX = transform.intX >> 4;
      int cameraSectionY = transform.intY >> 4;
      int cameraSectionZ = transform.intZ >> 4;
      this.treeSortList.clear();
      this.treeSortList.ensureCapacity(this.trees.size());
      this.treeSortList.addAll(this.trees.values());
      ObjectListIterator var8 = this.treeSortList.iterator();

      while (var8.hasNext()) {
         RemovableTree tree = (RemovableTree)var8.next();
         tree.updateSortKeyFor(cameraSectionX, cameraSectionY, cameraSectionZ);
      }

      this.treeSortList.unstableSort(Comparator.comparingInt(RemovableTree::getSortKey));
      var8 = this.treeSortList.iterator();

      while (var8.hasNext()) {
         RemovableTree tree = (RemovableTree)var8.next();
         tree.traverse(visitor, viewport, 0.0F, 0.0F);
      }
   }

   @Override
   public boolean add(int x, int y, int z, Forest.TreeAddMethod<RemovableTree> addMethod) {
      this.treesAreReady = false;
      if (this.lastTree != null) {
         int result = addMethod.add(this.lastTree, x, y, z);
         if (result != -1) {
            return result == 0;
         }
      }

      int treeX = x >> 6;
      int treeY = y >> 6;
      int treeZ = z >> 6;
      long treeKey = SectionPos.asLong(treeX, treeY, treeZ);
      RemovableTree tree = (RemovableTree)this.trees.get(treeKey);
      if (tree == null) {
         int treeOffsetX = treeX << 6;
         int treeOffsetY = treeY << 6;
         int treeOffsetZ = treeZ << 6;
         tree = new RemovableTree(treeOffsetX, treeOffsetY, treeOffsetZ);
         this.trees.put(treeKey, tree);
      }

      int result = addMethod.add(tree, x, y, z);
      this.lastTree = tree;
      return result == 0;
   }

   @Override
   public void remove(int x, int y, int z) {
      this.treesAreReady = false;
      if (this.lastTree == null || !this.lastTree.remove(x, y, z)) {
         int treeX = x >> 6;
         int treeY = y >> 6;
         int treeZ = z >> 6;
         long treeKey = SectionPos.asLong(treeX, treeY, treeZ);
         RemovableTree tree = (RemovableTree)this.trees.get(treeKey);
         if (tree != null) {
            tree.remove(x, y, z);
            this.lastTree = tree;
         }
      }
   }

   public void remove(RenderSection section) {
      this.remove(section.getChunkX(), section.getChunkY(), section.getChunkZ());
   }

   @Override
   public int getPresence(int x, int y, int z) {
      throw new UnsupportedOperationException("Not implemented");
   }
}
