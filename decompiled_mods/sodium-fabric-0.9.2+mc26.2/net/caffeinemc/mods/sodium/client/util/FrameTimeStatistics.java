package net.caffeinemc.mods.sodium.client.util;

import it.unimi.dsi.fastutil.longs.LongComparator;
import it.unimi.dsi.fastutil.longs.LongComparators;
import it.unimi.dsi.fastutil.longs.LongHeaps;
import it.unimi.dsi.fastutil.objects.Reference2LongArrayMap;
import java.util.Arrays;
import java.util.Comparator;

public final class FrameTimeStatistics {
   private static final int SAMPLE_COUNT = 1000;
   private static final FrameTimeStatistics.Percentile[] PERCENTILES = new FrameTimeStatistics.Percentile[]{
      new FrameTimeStatistics.Percentile("p50", 200, 0.5F),
      new FrameTimeStatistics.Percentile("p98", Integer.MAX_VALUE, 0.98F),
      new FrameTimeStatistics.Percentile("p99.5", Integer.MAX_VALUE, 0.995F)
   };
   private static final FrameTimeStatistics.Percentile[] CALCULATION_ORDER = computeCalculationOrder();
   public static final FrameTimeStatistics INSTANCE = new FrameTimeStatistics();
   private static final LongComparator HEAP_COMPARATOR = LongComparators.OPPOSITE_COMPARATOR;
   private final long[] samples = new long[1000];
   private int writeIndex = 0;
   private int sampleSize = 0;
   private long[] heap;
   private volatile Reference2LongArrayMap<FrameTimeStatistics.Percentile> cached;

   private FrameTimeStatistics() {
   }

   public Reference2LongArrayMap<FrameTimeStatistics.Percentile> get() {
      if (this.cached == null) {
         this.cached = this.compute();
      }

      return this.cached;
   }

   public void logSample(long frameDuration) {
      this.samples[this.writeIndex] = frameDuration;
      this.writeIndex = (this.writeIndex + 1) % 1000;
      if (this.sampleSize < 1000) {
         this.sampleSize++;
      }
   }

   public void invalidate() {
      this.cached = null;
   }

   private Reference2LongArrayMap<FrameTimeStatistics.Percentile> compute() {
      int n = this.sampleSize;
      if (n <= 0) {
         return null;
      }

      if (this.heap == null) {
         this.heap = new long[1000];
      }

      long[] heap = this.heap;
      Reference2LongArrayMap<FrameTimeStatistics.Percentile> results = new Reference2LongArrayMap(PERCENTILES.length);

      for (FrameTimeStatistics.Percentile percentile : PERCENTILES) {
         results.put(percentile, -1L);
      }

      int currentWindow = 0;
      int heapSize = 0;

      for (FrameTimeStatistics.Percentile percentile : CALCULATION_ORDER) {
         int window = Math.min(percentile.window(), n);
         if (window > currentWindow) {
            this.copyMostRecentSamples(heap, currentWindow, window - currentWindow);
            LongHeaps.makeHeap(heap, window, HEAP_COMPARATOR);
            currentWindow = window;
            heapSize = window;
         }

         heapSize = popDownTo(heap, heapSize, window - rankFromTop(percentile.p(), window));
         results.put(percentile, heap[0]);
      }

      return results;
   }

   private void copyMostRecentSamples(long[] dest, int destOffset, int count) {
      if (count > 0) {
         int srcStart = Math.floorMod(this.writeIndex - destOffset - count, 1000);
         int firstChunk = Math.min(count, 1000 - srcStart);
         System.arraycopy(this.samples, srcStart, dest, destOffset, firstChunk);
         if (firstChunk < count) {
            System.arraycopy(this.samples, 0, dest, destOffset + firstChunk, count - firstChunk);
         }
      }
   }

   private static FrameTimeStatistics.Percentile[] computeCalculationOrder() {
      FrameTimeStatistics.Percentile[] order = Arrays.copyOf(PERCENTILES, PERCENTILES.length);
      Comparator<FrameTimeStatistics.Percentile> byWindowThenPDesc = Comparator.comparingInt(FrameTimeStatistics.Percentile::window)
         .thenComparing(FrameTimeStatistics.Percentile::p, Comparator.reverseOrder());
      Arrays.sort(order, byWindowThenPDesc);
      return order;
   }

   private static int rankFromTop(double p, int n) {
      int rank = (int)Math.floor((1.0 - p) * n);
      if (rank < 0) {
         return 0;
      } else {
         return rank >= n ? n - 1 : rank;
      }
   }

   private static int popDownTo(long[] heap, int heapSize, int targetSize) {
      while (heapSize > targetSize) {
         heap[0] = heap[--heapSize];
         if (heapSize > 0) {
            LongHeaps.downHeap(heap, heapSize, 0, HEAP_COMPARATOR);
         }
      }

      return heapSize;
   }

   public record Percentile(String name, int window, float p) {
   }
}
