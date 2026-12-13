package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data;

import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import java.nio.IntBuffer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.quad.TQuad;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.trigger.GeometryPlanes;
import net.caffeinemc.mods.sodium.client.util.sorting.RadixSort;
import net.minecraft.core.SectionPos;
import org.joml.Vector3dc;
import org.joml.Vector3fc;

public class DynamicTopoData extends DynamicData {
   private static final int MAX_TOPO_SORT_QUADS = 1000;
   private static final int MAX_TOPO_SORT_TIME_NS = 1000000;
   private static final int MAX_FAILING_TOPO_SORT_TIME_NS = 750000;
   private static final int MAX_TOPO_SORT_PATIENT_TIME_NS = 250000;
   private static final int PATIENT_TOPO_ATTEMPTS = 5;
   private static final int REGULAR_TOPO_ATTEMPTS = 2;
   private boolean GFNITrigger;
   private boolean directTrigger;
   private int consecutiveTopoSortFailures = 0;
   private double directTriggerKey = -1.0;
   private boolean pendingTriggerIsDirect;
   private TQuad[] quads;
   private Vector3fc[] centroids;
   private Object2ReferenceMap<Vector3fc, float[]> distancesByNormal;

   private DynamicTopoData(
      SectionPos sectionPos,
      TQuad[] quads,
      GeometryPlanes geometryPlanes,
      Vector3dc initialCameraPos,
      Supplier<Object2ReferenceMap<Vector3fc, float[]>> distancesByNormal
   ) {
      super(sectionPos, quads.length, geometryPlanes, initialCameraPos);
      if (this.getInputQuadCount() > 1000) {
         this.directTrigger = true;
         this.GFNITrigger = false;
         this.computeCentroids(quads);
      } else {
         this.directTrigger = false;
         this.GFNITrigger = true;
         this.quads = quads;
         this.distancesByNormal = distancesByNormal.get();
      }
   }

   private void computeCentroids(TQuad[] quads) {
      this.centroids = new Vector3fc[quads.length];

      for (int i = 0; i < quads.length; i++) {
         this.centroids[i] = quads[i].getCenter();
      }
   }

   @Override
   public DynamicSorter getSorter(boolean initial) {
      return new DynamicTopoData.DynamicTopoSorter(
         this.getInputQuadCount(),
         this.pendingTriggerIsDirect,
         initial,
         this.consecutiveTopoSortFailures,
         this.GFNITrigger,
         this.directTrigger,
         this.quads,
         this.centroids,
         this.distancesByNormal
      );
   }

   public boolean GFNITriggerEnabled() {
      return this.GFNITrigger;
   }

   public boolean directTriggerEnabled() {
      return this.directTrigger;
   }

   public double getDirectTriggerKey() {
      return this.directTriggerKey;
   }

   public void setDirectTriggerKey(double key) {
      this.directTriggerKey = key;
   }

   public boolean checkAndApplyGFNITriggerOff(DynamicTopoData.DynamicTopoSorter sorter) {
      if (this.GFNITrigger && !sorter.GFNITrigger) {
         this.GFNITrigger = false;
         this.computeCentroids(this.quads);
         this.quads = null;
         this.distancesByNormal = null;
         return true;
      } else {
         return false;
      }
   }

   public boolean checkAndApplyDirectTriggerOff(DynamicTopoData.DynamicTopoSorter sorter) {
      if (this.directTrigger && !sorter.directTrigger) {
         this.directTrigger = false;
         return true;
      } else {
         return false;
      }
   }

   public boolean checkAndApplyDirectTriggerOn(DynamicTopoData.DynamicTopoSorter sorter) {
      if (!this.directTrigger && sorter.directTrigger) {
         this.directTrigger = true;
         return true;
      } else {
         return false;
      }
   }

   public void applyTopoSortFailureCounterChange(DynamicTopoData.DynamicTopoSorter sorter) {
      if (sorter.hasSortFailureReset()) {
         this.consecutiveTopoSortFailures = 0;
      } else if (sorter.hasSortFailureIncrement()) {
         this.consecutiveTopoSortFailures++;
      }
   }

   @Override
   public void prepareTrigger(boolean isDirectTrigger) {
      this.pendingTriggerIsDirect = isDirectTrigger;
   }

   static void distanceSortDirect(IntBuffer indexBuffer, Vector3fc[] centroids, TQuad[] quads, Vector3fc cameraPos) {
      int count;
      if (centroids != null) {
         count = centroids.length;
      } else {
         count = quads.length;
      }

      if (count <= 1) {
         TranslucentData.writeQuadVertexIndexes(indexBuffer, 0);
      } else {
         int[] keys = new int[count];
         int[] perm = new int[count];

         for (int idx = 0; idx < count; perm[idx] = idx++) {
            Vector3fc centroid;
            if (centroids != null) {
               centroid = centroids[idx];
            } else {
               centroid = quads[idx].getCenter();
            }

            keys[idx] = ~Float.floatToRawIntBits(centroid.distanceSquared(cameraPos));
         }

         RadixSort.sortIndirect(perm, keys, false);

         for (int idx = 0; idx < count; idx++) {
            TranslucentData.writeQuadVertexIndexes(indexBuffer, perm[idx]);
         }
      }
   }

   public static DynamicTopoData fromMesh(CombinedCameraPos cameraPos, TQuad[] quads, SectionPos sectionPos, GeometryPlanes geometryPlanes) {
      return new DynamicTopoData(sectionPos, quads, geometryPlanes, cameraPos.getAbsoluteCameraPos(), geometryPlanes::prepareAndGetDistances);
   }

   public class DynamicTopoSorter extends DynamicSorter implements IntConsumer {
      private final boolean isDirectTrigger;
      private final boolean initial;
      private final int consecutiveTopoSortFailures;
      private boolean directTrigger;
      private boolean GFNITrigger;
      private int consecutiveTopoSortFailuresNew;
      private IntBuffer intBuffer;
      private final TQuad[] quads;
      private final Vector3fc[] centroids;
      private final Object2ReferenceMap<Vector3fc, float[]> distancesByNormal;

      private DynamicTopoSorter(
         int quadCount,
         boolean isDirectTrigger,
         boolean initial,
         int consecutiveTopoSortFailures,
         boolean GFNITrigger,
         boolean directTrigger,
         TQuad[] quads,
         Vector3fc[] centroids,
         Object2ReferenceMap<Vector3fc, float[]> distancesByNormal
      ) {
         super(quadCount, DynamicTopoData.this, DynamicTopoData.this.geometryPlanes);
         this.isDirectTrigger = isDirectTrigger;
         this.initial = initial;
         this.consecutiveTopoSortFailures = consecutiveTopoSortFailures;
         this.consecutiveTopoSortFailuresNew = consecutiveTopoSortFailures;
         this.GFNITrigger = GFNITrigger;
         this.directTrigger = directTrigger;
         this.quads = quads;
         this.centroids = centroids;
         this.distancesByNormal = distancesByNormal;
      }

      private static int getAttemptsForTime(long ns) {
         return ns <= 250000L ? 5 : 2;
      }

      private boolean hasSortFailureReset() {
         return this.consecutiveTopoSortFailuresNew < this.consecutiveTopoSortFailures;
      }

      private boolean hasSortFailureIncrement() {
         return this.consecutiveTopoSortFailuresNew > this.consecutiveTopoSortFailures;
      }

      @Override
      public void accept(int value) {
         TranslucentData.writeQuadVertexIndexes(this.intBuffer, value);
      }

      @Override
      void writeSort(CombinedCameraPos cameraPos) {
         IntBuffer indexBuffer = this.getIntBuffer();
         if (this.GFNITrigger && !this.isDirectTrigger) {
            this.intBuffer = indexBuffer;
            long sortStart = this.initial ? 0L : System.nanoTime();
            boolean result = TopoGraphSorting.topoGraphSort(this, this.quads, this.distancesByNormal, cameraPos.getRelativeCameraPos(), false);
            this.intBuffer = null;
            long sortTime = this.initial ? 0L : System.nanoTime() - sortStart;
            if (!this.initial && sortTime > (this.consecutiveTopoSortFailuresNew > 0 ? 750000 : 1000000)) {
               this.directTrigger = true;
               this.GFNITrigger = false;
            } else if (result) {
               this.directTrigger = false;
               this.consecutiveTopoSortFailuresNew = 0;
            } else {
               this.consecutiveTopoSortFailuresNew++;
               this.directTrigger = true;
               if (this.consecutiveTopoSortFailuresNew >= getAttemptsForTime(sortTime)) {
                  this.GFNITrigger = false;
               }
            }
         }

         if (this.directTrigger) {
            indexBuffer.rewind();
            DynamicTopoData.distanceSortDirect(indexBuffer, this.centroids, this.quads, cameraPos.getRelativeCameraPos());
         }
      }
   }
}
