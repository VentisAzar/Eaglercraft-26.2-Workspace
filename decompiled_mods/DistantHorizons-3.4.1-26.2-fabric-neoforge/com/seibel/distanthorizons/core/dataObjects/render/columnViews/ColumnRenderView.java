package com.seibel.distanthorizons.core.dataObjects.render.columnViews;

import com.seibel.distanthorizons.core.util.RenderDataPointReducingList;
import com.seibel.distanthorizons.core.util.RenderDataPointUtil;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.LongPredicate;

public final class ColumnRenderView implements AutoCloseable {
   private static final ConcurrentLinkedQueue<ColumnRenderView> COLUMN_VIEW_POOL = new ConcurrentLinkedQueue<>();
   public LongArrayList data;
   public LongArrayList voidData;
   public int size;
   public int maxVerticalSliceCount;
   public int dataOffset;
   public int voidDataOffset;

   private ColumnRenderView() {
   }

   public static ColumnRenderView getPooled() {
      return getPooled(null, null, 0, 0, 0, 0);
   }

   public static ColumnRenderView getPooled(LongArrayList data, LongArrayList voidData, int size, int offset, int voidOffset, int maxVerticalSliceCount) throws IllegalArgumentException {
      ColumnRenderView view = COLUMN_VIEW_POOL.poll();
      if (view == null) {
         view = new ColumnRenderView();
      }

      if (data != null) {
         view.populate(data, voidData, size, offset, voidOffset, maxVerticalSliceCount);
      }

      return view;
   }

   public void populate(LongArrayList data, LongArrayList voidData, int size, int offset, int voidDataOffset, int maxVerticalSliceCount) throws IllegalArgumentException {
      this.data = data;
      this.voidData = voidData;
      this.size = size;
      this.dataOffset = offset;
      this.voidDataOffset = voidDataOffset;
      this.maxVerticalSliceCount = maxVerticalSliceCount;
      if (this.data.size() < this.dataOffset) {
         throw new IllegalArgumentException("data size [" + this.data.size() + "] is shorter than offset [" + this.dataOffset + "].");
      }

      if (this.voidData.size() < this.voidDataOffset) {
         throw new IllegalArgumentException("void data size [" + this.voidData.size() + "] is shorter than offset [" + this.voidDataOffset + "].");
      }
   }

   public void clear() {
      this.data = null;
      this.voidData = null;
      this.size = 0;
      this.dataOffset = 0;
      this.voidDataOffset = 0;
      this.maxVerticalSliceCount = 0;
   }

   public long get(int index) {
      try {
         return this.data.getLong(index + this.dataOffset);
      } catch (IndexOutOfBoundsException e) {
         throw new ConcurrentModificationException(
            "Potential concurrent modification detected. Make sure the parent ColumnRenderSource isn't being closed before the ColumnRenderView processing is complete.",
            e
         );
      }
   }

   public void set(int index, long value) {
      this.data.set(index + this.dataOffset, value);
   }

   public long getVoid() {
      try {
         return this.voidData.getLong(this.voidDataOffset);
      } catch (IndexOutOfBoundsException e) {
         throw new ConcurrentModificationException(
            "Potential concurrent modification detected. Make sure the parent ColumnRenderSource isn't being closed before the ColumnRenderView processing is complete.",
            e
         );
      }
   }

   public void setVoid(long value) {
      this.voidData.set(this.voidDataOffset, value);
   }

   public ColumnRenderView subView(int dataIndexStart, int dataCount) {
      return getPooled(
         this.data,
         this.voidData,
         dataCount * this.maxVerticalSliceCount,
         this.dataOffset + dataIndexStart * this.maxVerticalSliceCount,
         this.voidDataOffset + dataIndexStart,
         this.maxVerticalSliceCount
      );
   }

   public int subViewCount() {
      return this.maxVerticalSliceCount != 0 ? this.size / this.maxVerticalSliceCount : 0;
   }

   public void changeVerticalSizeFrom(ColumnRenderView source, RenderDataPointReducingList reducingList, LongPredicate isModel) {
      if (this.subViewCount() != source.subViewCount()) {
         throw new IllegalArgumentException("Cannot copy and resize to views with different dataCounts");
      }

      if (this.maxVerticalSliceCount >= source.maxVerticalSliceCount) {
         this.copyFrom(source, 0);
      } else {
         for (int i = 0; i < this.subViewCount(); i++) {
            ColumnRenderView sourceSubView = source.subView(i, 1);

            try {
               ColumnRenderView thisSubView = this.subView(i, 1);

               try {
                  mergeMultiData(sourceSubView, reducingList, isModel, thisSubView);
               } catch (Throwable var11) {
                  if (thisSubView != null) {
                     try {
                        thisSubView.close();
                     } catch (Throwable var10) {
                        var11.addSuppressed(var10);
                     }
                  }

                  throw var11;
               }

               if (thisSubView != null) {
                  thisSubView.close();
               }
            } catch (Throwable var12) {
               if (sourceSubView != null) {
                  try {
                     sourceSubView.close();
                  } catch (Throwable var9) {
                     var12.addSuppressed(var9);
                  }
               }

               throw var12;
            }

            if (sourceSubView != null) {
               sourceSubView.close();
            }
         }
      }

      this.setVoid(source.getVoid());
   }

   private void copyFrom(ColumnRenderView source, int outputDataIndexOffset) {
      if (source.maxVerticalSliceCount > this.maxVerticalSliceCount) {
         throw new IllegalArgumentException("source verticalSize must be <= self's verticalSize to copy");
      }

      if (source.subViewCount() + outputDataIndexOffset > this.subViewCount()) {
         throw new IllegalArgumentException("dataIndexStart + source.dataCount() must be <= self.dataCount() to copy");
      }

      if (source.maxVerticalSliceCount != this.maxVerticalSliceCount) {
         for (int i = 0; i < source.subViewCount(); i++) {
            int outputOffset = this.dataOffset + outputDataIndexOffset * this.maxVerticalSliceCount + i * this.maxVerticalSliceCount;
            ColumnRenderView subView = source.subView(i, 1);

            try {
               subView.copyTo(this.data.elements(), outputOffset, source.maxVerticalSliceCount);
               Arrays.fill(this.data.elements(), outputOffset + source.maxVerticalSliceCount, outputOffset + this.maxVerticalSliceCount, 0L);
            } catch (Throwable var9) {
               if (subView != null) {
                  try {
                     subView.close();
                  } catch (Throwable var8) {
                     var9.addSuppressed(var8);
                  }
               }

               throw var9;
            }

            if (subView != null) {
               subView.close();
            }
         }
      } else {
         source.copyTo(this.data.elements(), this.dataOffset + outputDataIndexOffset * this.maxVerticalSliceCount, source.size);
      }
   }

   private void copyTo(long[] target, int offset, int size) {
      System.arraycopy(this.data.elements(), this.dataOffset, target, offset, size);
   }

   private static void mergeMultiData(ColumnRenderView sourceData, RenderDataPointReducingList reducingList, LongPredicate isModel, ColumnRenderView output) {
      int target = output.maxVerticalSliceCount;
      if (target <= 0) {
         output.fill(0L);
      } else if (target == 1) {
         output.set(0, RenderDataPointReducingList.reduceToOne(sourceData, isModel));
         int index = 1;

         for (int size = output.size; index < size; index++) {
            output.set(index, 0L);
         }
      } else {
         reducingList.populate(sourceData, isModel);
         reducingList.reduce(output.maxVerticalSliceCount);
         reducingList.copyTo(output);
      }
   }

   private void fill(long value) {
      Arrays.fill(this.data.elements(), this.dataOffset, this.dataOffset + this.size, value);
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder();
      sb.append("S:").append(this.size);
      sb.append(" V:").append(this.maxVerticalSliceCount);
      sb.append(" O:").append(this.dataOffset);
      sb.append(" A:").append(this.voidDataOffset);
      sb.append(" = ").append(this.getVoid());
      sb.append(" [");

      for (int i = 0; i < this.size; i++) {
         sb.append(RenderDataPointUtil.toString(this.data.getLong(this.dataOffset + i)));
         if (i < this.size - 1) {
            sb.append(",\n");
         }
      }

      sb.append("]");
      return sb.toString();
   }

   @Override
   public void close() {
      COLUMN_VIEW_POOL.add(this);
   }
}
