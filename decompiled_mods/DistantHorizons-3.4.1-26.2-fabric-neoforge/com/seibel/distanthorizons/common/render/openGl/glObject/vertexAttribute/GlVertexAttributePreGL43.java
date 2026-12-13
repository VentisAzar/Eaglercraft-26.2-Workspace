package com.seibel.distanthorizons.common.render.openGl.glObject.vertexAttribute;

import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.TreeMap;
import java.util.TreeSet;

public final class GlVertexAttributePreGL43 extends GlAbstractVertexAttribute {
   private static final DhLogger LOGGER = new DhLoggerBuilder()
      .fileLevelConfig(Config.Common.Logging.logRendererGLEventToFile)
      .chatLevelConfig(Config.Common.Logging.logRendererGLEventToChat)
      .build();
   int strideSize = 0;
   int[][] bindingPointsToIndex;
   GlVertexPointer[] pointers;
   int[] pointersOffset;
   TreeMap<Integer, TreeSet<Integer>> bindingPointsToIndexBuilder = new TreeMap<>();
   ArrayList<GlVertexPointer> pointersBuilder = new ArrayList<>();

   @Override
   public void bindBufferToAllBindingPoints(int buffer) {
      LWJGLServiceProvider.LWJGL.glBindBuffer(34962, buffer);

      for (int i = 0; i < this.pointers.length; i++) {
         LWJGLServiceProvider.LWJGL.glEnableVertexAttribArray(i);
      }

      for (int i = 0; i < this.pointers.length; i++) {
         GlVertexPointer pointer = this.pointers[i];
         if (pointer != null) {
            if (pointer.useInteger) {
               LWJGLServiceProvider.LWJGL.glVertexAttribIPointer(i, pointer.elementCount, pointer.glType, this.strideSize, this.pointersOffset[i]);
            } else {
               LWJGLServiceProvider.LWJGL
                  .glVertexAttribPointer(i, pointer.elementCount, pointer.glType, pointer.normalized, this.strideSize, this.pointersOffset[i]);
            }
         }
      }
   }

   @Override
   public void bindBufferToBindingPoint(int buffer, int bindingPoint) {
      LWJGLServiceProvider.LWJGL.glBindBuffer(34962, buffer);
      int[] bindingPointIndexes = this.bindingPointsToIndex[bindingPoint];

      for (int bindingPointIndex : bindingPointIndexes) {
         LWJGLServiceProvider.LWJGL.glEnableVertexAttribArray(bindingPointIndex);
      }

      for (int bindingPointIndex : bindingPointIndexes) {
         GlVertexPointer pointer = this.pointers[bindingPointIndex];
         if (pointer != null) {
            if (pointer.useInteger) {
               LWJGLServiceProvider.LWJGL
                  .glVertexAttribIPointer(bindingPointIndex, pointer.elementCount, pointer.glType, this.strideSize, this.pointersOffset[bindingPointIndex]);
            } else {
               LWJGLServiceProvider.LWJGL
                  .glVertexAttribPointer(
                     bindingPointIndex, pointer.elementCount, pointer.glType, pointer.normalized, this.strideSize, this.pointersOffset[bindingPointIndex]
                  );
            }
         }
      }
   }

   @Override
   public void unbindBuffersFromAllBindingPoint() {
      for (int i = 0; i < this.pointers.length; i++) {
         LWJGLServiceProvider.LWJGL.glDisableVertexAttribArray(i);
      }
   }

   @Override
   public void unbindBuffersFromBindingPoint(int bindingPoint) {
      int[] bindingPointIndexes = this.bindingPointsToIndex[bindingPoint];

      for (int bindingPointIndex : bindingPointIndexes) {
         LWJGLServiceProvider.LWJGL.glDisableVertexAttribArray(bindingPointIndex);
      }
   }

   @Override
   public void setVertexAttribute(int bindingPoint, int attributeIndex, GlVertexPointer attribute) {
      TreeSet<Integer> intArray = this.bindingPointsToIndexBuilder.computeIfAbsent(bindingPoint, k -> new TreeSet<>());
      intArray.add(attributeIndex);

      while (this.pointersBuilder.size() <= attributeIndex) {
         this.pointersBuilder.add(null);
      }

      this.pointersBuilder.set(attributeIndex, attribute);
   }

   @Override
   public void completeAndCheck(int expectedStrideSize) {
      int maxBindPointNumber = this.bindingPointsToIndexBuilder.lastKey();
      this.bindingPointsToIndex = new int[maxBindPointNumber + 1][];
      this.bindingPointsToIndexBuilder.forEach((ix, set) -> {
         this.bindingPointsToIndex[ix] = new int[set.size()];
         Iterator<Integer> iter = set.iterator();

         for (int j = 0; j < set.size(); j++) {
            this.bindingPointsToIndex[ix][j] = iter.next();
         }
      });
      this.pointers = this.pointersBuilder.toArray(new GlVertexPointer[this.pointersBuilder.size()]);
      this.pointersOffset = new int[this.pointers.length];
      this.pointersBuilder = null;
      this.bindingPointsToIndexBuilder = null;
      int currentOffset = 0;

      for (int i = 0; i < this.pointers.length; i++) {
         GlVertexPointer pointer = this.pointers[i];
         if (pointer == null) {
            LOGGER.warn("Vertex Attribute index " + i + " is not set! No index should be skipped normally!");
         } else {
            this.pointersOffset[i] = currentOffset;
            currentOffset += pointer.byteSize;
         }
      }

      if (currentOffset != expectedStrideSize) {
         LOGGER.error(
            "Vertex Attribute calculated stride size " + currentOffset + " does not match the provided expected stride size " + expectedStrideSize + "!"
         );
         throw new IllegalArgumentException("Vertex Attribute Incorrect Format");
      }

      this.strideSize = currentOffset;
      LOGGER.info("Vertex Attribute (pre GL43) completed.");
      LOGGER.debug("AttributeIndex: ElementCount, glType, normalized, strideSize, offset");

      for (int i = 0; i < this.pointers.length; i++) {
         GlVertexPointer pointer = this.pointers[i];
         if (pointer == null) {
            LOGGER.debug(i + ": Null!!!!");
         } else {
            LOGGER.debug(
               i + ": " + pointer.elementCount + ", " + pointer.glType + ", " + pointer.normalized + ", " + this.strideSize + ", " + this.pointersOffset[i]
            );
         }
      }
   }
}
