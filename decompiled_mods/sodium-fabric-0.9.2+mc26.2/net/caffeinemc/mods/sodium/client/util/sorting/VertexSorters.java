package net.caffeinemc.mods.sodium.client.util.sorting;

import com.mojang.blaze3d.vertex.CompactVectorArray;
import com.mojang.blaze3d.vertex.VertexSorting.DistanceFunction;
import net.caffeinemc.mods.sodium.client.util.MathUtil;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;

public class VertexSorters {
   public static VertexSortingExtended distance(float x, float y, float z) {
      return x == 0.0F && y == 0.0F && z == 0.0F ? VertexSorters.SortByDistanceToOrigin.INSTANCE : new VertexSorters.SortByDistanceToPoint(x, y, z);
   }

   public static VertexSortingExtended orthographicZ() {
      return VertexSorters.SortByOrthographicZ.INSTANCE;
   }

   public static VertexSortingExtended fallback(DistanceFunction metric) {
      return new VertexSorters.SortByFallback(metric);
   }

   private abstract static class AbstractSorter implements VertexSortingExtended {
      public final int @NonNull [] sort(CompactVectorArray centroids) {
         int length = centroids.size();
         int[] keys = new int[length];
         int[] perm = new int[length];

         for (int index = 0; index < length; perm[index] = index++) {
            keys[index] = ~MathUtil.floatToComparableInt(this.applyMetric(centroids.getX(index), centroids.getY(index), centroids.getZ(index)));
         }

         RadixSort.sortIndirect(perm, keys, true);
         return perm;
      }
   }

   private static class SortByDistanceToOrigin extends VertexSorters.AbstractSorter {
      private static final VertexSorters.SortByDistanceToOrigin INSTANCE = new VertexSorters.SortByDistanceToOrigin();

      @Override
      public float applyMetric(float x, float y, float z) {
         return x * x + y * y + z * z;
      }
   }

   private static class SortByDistanceToPoint extends VertexSorters.AbstractSorter {
      private final float x;
      private final float y;
      private final float z;

      private SortByDistanceToPoint(float x, float y, float z) {
         this.x = x;
         this.y = y;
         this.z = z;
      }

      @Override
      public float applyMetric(float x, float y, float z) {
         float dx = this.x - x;
         float dy = this.y - y;
         float dz = this.z - z;
         return dx * dx + dy * dy + dz * dz;
      }
   }

   private static class SortByFallback extends VertexSorters.AbstractSorter {
      private final DistanceFunction function;
      private final Vector3f scratch = new Vector3f();

      private SortByFallback(DistanceFunction function) {
         this.function = function;
      }

      @Override
      public float applyMetric(float x, float y, float z) {
         return this.function.apply(this.scratch.set(x, y, z));
      }
   }

   private static class SortByOrthographicZ extends VertexSorters.AbstractSorter {
      private static final VertexSorters.SortByOrthographicZ INSTANCE = new VertexSorters.SortByOrthographicZ();

      @Override
      public float applyMetric(float x, float y, float z) {
         return -z;
      }
   }
}
