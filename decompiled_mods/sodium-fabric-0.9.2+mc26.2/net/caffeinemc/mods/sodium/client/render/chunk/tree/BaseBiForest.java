package net.caffeinemc.mods.sodium.client.render.chunk.tree;

import net.minecraft.world.level.Level;

public abstract class BaseBiForest<T extends Tree> extends BaseForest<T> {
   private static final int SECONDARY_TREE_OFFSET_XZ = 4;
   private static final int MAX_BUILD_DISTANCE = 520;
   protected final T mainTree = this.makeTree(this.baseOffsetX, this.baseOffsetY, this.baseOffsetZ);
   protected T secondaryTree;

   public BaseBiForest(int baseOffsetX, int baseOffsetY, int baseOffsetZ, float buildDistance) {
      super(baseOffsetX, baseOffsetY, baseOffsetZ, buildDistance);
   }

   protected T makeSecondaryTree() {
      return this.makeTree(this.baseOffsetX + 4, this.baseOffsetY, this.baseOffsetZ + 4);
   }

   @Override
   public boolean add(int x, int y, int z, Forest.TreeAddMethod<T> addMethod) {
      int result = addMethod.add(this.mainTree, x, y, z);
      if (result != -1) {
         return result == 0;
      }

      if (this.secondaryTree == null) {
         this.secondaryTree = this.makeSecondaryTree();
      }

      return addMethod.add(this.secondaryTree, x, y, z) == 0;
   }

   @Override
   public int getPresence(int x, int y, int z) {
      int result = this.mainTree.getPresence(x, y, z);
      if (result != -1) {
         return result;
      } else {
         return this.secondaryTree != null ? this.secondaryTree.getPresence(x, y, z) : -1;
      }
   }

   public static boolean checkApplicable(float buildDistance, Level level) {
      int buildDistanceInt = (int)Math.ceil(buildDistance);
      return buildDistanceInt > 520 ? false : level.getHeight() >> 4 <= 64;
   }
}
