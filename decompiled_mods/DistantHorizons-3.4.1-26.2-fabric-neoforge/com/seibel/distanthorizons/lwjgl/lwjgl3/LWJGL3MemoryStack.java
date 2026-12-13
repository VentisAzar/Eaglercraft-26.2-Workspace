package com.seibel.distanthorizons.lwjgl.lwjgl3;

import com.seibel.distanthorizons.lwjgl.AbstractMemoryStack;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.nio.ShortBuffer;
import org.lwjgl.system.MemoryStack;

public class LWJGL3MemoryStack extends AbstractMemoryStack {
   private final MemoryStack delegate;

   public LWJGL3MemoryStack(MemoryStack delegate) {
      this.delegate = delegate;
   }

   @Override
   public void close() {
      this.delegate.close();
   }

   @Override
   public long getPointer() {
      return this.delegate.getPointer();
   }

   @Override
   public void setPointer(long pointer) {
      this.delegate.setPointer((int)pointer);
   }

   @Override
   public long getAddress() {
      return this.delegate.getAddress();
   }

   @Override
   public int getSize() {
      return this.delegate.getSize();
   }

   @Override
   public ByteBuffer malloc(int size) {
      return this.delegate.malloc(size);
   }

   @Override
   public ShortBuffer mallocShort(int count) {
      return this.delegate.mallocShort(count);
   }

   @Override
   public IntBuffer mallocInt(int count) {
      return this.delegate.mallocInt(count);
   }

   @Override
   public LongBuffer mallocLong(int count) {
      return this.delegate.mallocLong(count);
   }

   @Override
   public FloatBuffer mallocFloat(int count) {
      return this.delegate.mallocFloat(count);
   }

   @Override
   public ByteBuffer calloc(int size) {
      return this.delegate.calloc(size);
   }

   @Override
   public ShortBuffer callocShort(int count) {
      return this.delegate.callocShort(count);
   }

   @Override
   public IntBuffer callocInt(int count) {
      return this.delegate.callocInt(count);
   }

   @Override
   public LongBuffer callocLong(int count) {
      return this.delegate.callocLong(count);
   }

   @Override
   public FloatBuffer callocFloat(int count) {
      return this.delegate.callocFloat(count);
   }

   @Override
   public long nmalloc(int size) {
      return this.delegate.nmalloc(size);
   }

   @Override
   public long nmalloc(int alignment, int size) {
      return this.delegate.nmalloc(alignment, size);
   }

   @Override
   public long ncalloc(int alignment, int count, int size) {
      return this.delegate.ncalloc(alignment, count, size);
   }
}
