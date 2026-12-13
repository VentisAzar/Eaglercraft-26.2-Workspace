package net.caffeinemc.mods.sodium.client.render.chunk;

import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice.MappedView;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.caffeinemc.mods.sodium.client.util.NativeBuffer;

public class SharedQuadIndexBuffer {
   private static final int ELEMENTS_PER_PRIMITIVE = 6;
   private static final int VERTICES_PER_PRIMITIVE = 4;
   private GpuBuffer buffer;
   private final SharedQuadIndexBuffer.IndexFormat indexFormat;
   private int maxPrimitives;

   public SharedQuadIndexBuffer(SharedQuadIndexBuffer.IndexFormat indexFormat) {
      this.indexFormat = indexFormat;
      this.ensureCapacity(1);
   }

   public void ensureCapacity(int elementCount) {
      if (elementCount > this.indexFormat.getMaxElementCount()) {
         throw new IllegalArgumentException("Tried to reserve storage for more vertices in this buffer than it can hold");
      }

      int primitiveCount = elementCount / 6;
      if (primitiveCount > this.maxPrimitives) {
         this.grow(this.getNextSize(primitiveCount));
      }
   }

   private int getNextSize(int primitiveCount) {
      return Math.min(Math.max(this.maxPrimitives * 2, primitiveCount + 16384), this.indexFormat.getMaxPrimitiveCount());
   }

   private void grow(int primitiveCount) {
      if (this.buffer != null) {
         this.buffer.close();
      }

      int bufferSize = primitiveCount * this.indexFormat.getBytesPerElement() * 6;
      this.buffer = RenderSystem.getDevice().createBuffer(() -> "Shared index buffer", 74, bufferSize);
      MappedView mapped = this.buffer.map(false, true);
      this.indexFormat.createIndexBuffer(mapped.data(), primitiveCount);
      mapped.close();
      this.maxPrimitives = primitiveCount;
   }

   public static NativeBuffer createIndexBuffer(SharedQuadIndexBuffer.IndexFormat indexFormat, int primitiveCount) {
      int bufferSize = primitiveCount * indexFormat.getBytesPerElement() * 6;
      NativeBuffer buffer = new NativeBuffer(bufferSize);
      indexFormat.createIndexBuffer(buffer.getDirectBuffer(), primitiveCount);
      return buffer;
   }

   public GpuBuffer getBufferObject() {
      return this.buffer;
   }

   public void delete() {
      if (this.buffer != null) {
         this.buffer.close();
      }
   }

   public enum IndexFormat {
      INTEGER(IndexType.INT, Integer.MAX_VALUE) {
         @Override
         public void createIndexBuffer(ByteBuffer byteBuffer, int primitiveCount) {
            IntBuffer intBuffer = byteBuffer.asIntBuffer();

            for (int primitiveIndex = 0; primitiveIndex < primitiveCount; primitiveIndex++) {
               int indexOffset = primitiveIndex * 6;
               int vertexOffset = primitiveIndex * 4;
               intBuffer.put(indexOffset + 0, vertexOffset + 0);
               intBuffer.put(indexOffset + 1, vertexOffset + 1);
               intBuffer.put(indexOffset + 2, vertexOffset + 2);
               intBuffer.put(indexOffset + 3, vertexOffset + 2);
               intBuffer.put(indexOffset + 4, vertexOffset + 3);
               intBuffer.put(indexOffset + 5, vertexOffset + 0);
            }
         }
      };

      private final IndexType format;
      private final int maxElementCount;

      IndexFormat(IndexType format, int maxElementCount) {
         this.format = format;
         this.maxElementCount = maxElementCount;
      }

      public abstract void createIndexBuffer(ByteBuffer var1, int var2);

      public int getBytesPerElement() {
         return this.format.bytes;
      }

      public IndexType getFormat() {
         return this.format;
      }

      public int getMaxPrimitiveCount() {
         return this.maxElementCount / 4;
      }

      public int getMaxElementCount() {
         return this.maxElementCount;
      }
   }
}
