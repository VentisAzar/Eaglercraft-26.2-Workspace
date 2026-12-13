package net.caffeinemc.mods.sodium.client.render.chunk.tree;

public abstract class BaseMultiForest<T extends Tree> extends BaseForest<T> {
   protected final T[] trees;
   protected final int forestDim;
   protected T lastTree;

   public BaseMultiForest(int baseOffsetX, int baseOffsetY, int baseOffsetZ, float buildDistance) {
      super(baseOffsetX, baseOffsetY, baseOffsetZ, buildDistance);
      this.forestDim = forestDimFromBuildDistance(buildDistance);
      this.trees = this.makeTrees(this.forestDim * this.forestDim * this.forestDim);
   }

   public static int forestDimFromBuildDistance(float buildDistance) {
      return (int)Math.ceil((buildDistance / 8.0 + 1.0) / 64.0);
   }

   protected int getTreeIndex(int localX, int localY, int localZ) {
      int treeX = localX >> 6;
      int treeY = localY >> 6;
      int treeZ = localZ >> 6;
      return treeX >= 0 && treeX < this.forestDim && treeY >= 0 && treeY < this.forestDim && treeZ >= 0 && treeZ < this.forestDim
         ? treeX + (treeZ * this.forestDim + treeY) * this.forestDim
         : -1;
   }

   @Override
   public boolean add(int x, int y, int z, Forest.TreeAddMethod<T> addMethod) {
      if (this.lastTree != null) {
         int result = addMethod.add(this.lastTree, x, y, z);
         if (result != -1) {
            return result == 0;
         }
      }

      int localX = x - this.baseOffsetX;
      int localY = y - this.baseOffsetY;
      int localZ = z - this.baseOffsetZ;
      int treeIndex = this.getTreeIndex(localX, localY, localZ);
      if (treeIndex == -1) {
         return false;
      }

      T tree = this.trees[treeIndex];
      if (tree == null) {
         int treeOffsetX = this.baseOffsetX + (localX & -64);
         int treeOffsetY = this.baseOffsetY + (localY & -64);
         int treeOffsetZ = this.baseOffsetZ + (localZ & -64);
         tree = this.makeTree(treeOffsetX, treeOffsetY, treeOffsetZ);
         this.trees[treeIndex] = tree;
      }

      int result = addMethod.add(tree, x, y, z);
      this.lastTree = tree;
      return result == 0;
   }

   @Override
   public int getPresence(int x, int y, int z) {
      if (this.lastTree != null) {
         int result = this.lastTree.getPresence(x, y, z);
         if (result != -1) {
            return result;
         }
      }

      int localX = x - this.baseOffsetX;
      int localY = y - this.baseOffsetY;
      int localZ = z - this.baseOffsetZ;
      int treeIndex = this.getTreeIndex(localX, localY, localZ);
      if (treeIndex == -1) {
         return -1;
      } else {
         T tree = this.trees[treeIndex];
         if (tree != null) {
            this.lastTree = tree;
            return tree.getPresence(x, y, z);
         } else {
            return -1;
         }
      }
   }

   protected abstract T[] makeTrees(int var1);
}
