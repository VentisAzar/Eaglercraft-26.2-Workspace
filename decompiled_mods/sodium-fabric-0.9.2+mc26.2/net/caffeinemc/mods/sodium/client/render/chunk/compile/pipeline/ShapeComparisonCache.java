package net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline;

import it.unimi.dsi.fastutil.Hash.Strategy;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenCustomHashMap;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ShapeComparisonCache {
   private static final int CACHE_SIZE = 512;
   private static final int ENTRY_ABSENT = -1;
   private static final int ENTRY_FALSE = 0;
   private static final int ENTRY_TRUE = 1;
   private final Object2IntLinkedOpenCustomHashMap<ShapeComparisonCache.ShapeComparison> comparisonLookupTable;
   private final ShapeComparisonCache.ShapeComparison cachedComparisonObject = new ShapeComparisonCache.ShapeComparison();

   public ShapeComparisonCache() {
      this.comparisonLookupTable = new Object2IntLinkedOpenCustomHashMap(512, 0.5F, ShapeComparisonCache.ShapeComparison.ShapeComparisonStrategy.INSTANCE);
      this.comparisonLookupTable.defaultReturnValue(-1);
   }

   public static boolean isFullShape(VoxelShape selfShape) {
      return selfShape == Shapes.block();
   }

   public static boolean isEmptyShape(VoxelShape voxelShape) {
      return voxelShape == Shapes.empty() || voxelShape.isEmpty();
   }

   public boolean lookup(VoxelShape self, VoxelShape other) {
      return this.lookup(self, other, null);
   }

   public boolean lookup(VoxelShape self, VoxelShape other, VoxelShape constraint) {
      ShapeComparisonCache.ShapeComparison comparison = this.cachedComparisonObject;
      comparison.self = self;
      comparison.other = other;
      comparison.constraint = constraint;

      return switch (this.comparisonLookupTable.getAndMoveToFirst(comparison)) {
         case 0 -> false;
         case 1 -> true;
         default -> this.calculate(comparison);
      };
   }

   private boolean calculate(ShapeComparisonCache.ShapeComparison comparison) {
      VoxelShape self = comparison.self;
      if (comparison.constraint != null && !comparison.constraint.isEmpty()) {
         self = Shapes.join(comparison.self, comparison.constraint, BooleanOp.ONLY_FIRST);
      }

      boolean result = Shapes.joinIsNotEmpty(self, comparison.other, BooleanOp.ONLY_FIRST);

      while (this.comparisonLookupTable.size() >= 512) {
         this.comparisonLookupTable.removeLastInt();
      }

      this.comparisonLookupTable.putAndMoveToFirst(comparison.copy(), result ? 1 : 0);
      return result;
   }

   private static final class ShapeComparison {
      private VoxelShape self;
      private VoxelShape other;
      private VoxelShape constraint;

      private ShapeComparison() {
      }

      private ShapeComparison(VoxelShape self, VoxelShape other, VoxelShape constraint) {
         this.self = self;
         this.other = other;
         this.constraint = constraint;
      }

      public ShapeComparisonCache.ShapeComparison copy() {
         return new ShapeComparisonCache.ShapeComparison(this.self, this.other, this.constraint);
      }

      public static class ShapeComparisonStrategy implements Strategy<ShapeComparisonCache.ShapeComparison> {
         public static final ShapeComparisonCache.ShapeComparison.ShapeComparisonStrategy INSTANCE = new ShapeComparisonCache.ShapeComparison.ShapeComparisonStrategy();

         private ShapeComparisonStrategy() {
         }

         public int hashCode(ShapeComparisonCache.ShapeComparison value) {
            int result = System.identityHashCode(value.self);
            result = 31 * result + System.identityHashCode(value.other);
            return 31 * result + System.identityHashCode(value.constraint);
         }

         public boolean equals(ShapeComparisonCache.ShapeComparison a, ShapeComparisonCache.ShapeComparison b) {
            if (a == b) {
               return true;
            } else {
               return a != null && b != null ? a.self == b.self && a.other == b.other && a.constraint == b.constraint : false;
            }
         }
      }
   }
}
