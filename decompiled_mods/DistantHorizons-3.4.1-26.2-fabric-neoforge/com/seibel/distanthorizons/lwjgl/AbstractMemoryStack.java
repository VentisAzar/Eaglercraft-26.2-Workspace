package com.seibel.distanthorizons.lwjgl;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.nio.ShortBuffer;

public abstract class AbstractMemoryStack implements AutoCloseable {
   public static AbstractMemoryStack stackPush() {
      return LWJGLServiceProvider.LWJGL.stackPush();
   }

   @Override
   public abstract void close();

   public abstract long getPointer();

   public abstract void setPointer(long var1);

   public abstract long getAddress();

   public abstract int getSize();

   public abstract ByteBuffer malloc(int var1);

   public abstract ShortBuffer mallocShort(int var1);

   public abstract IntBuffer mallocInt(int var1);

   public abstract LongBuffer mallocLong(int var1);

   public abstract FloatBuffer mallocFloat(int var1);

   public abstract ByteBuffer calloc(int var1);

   public abstract ShortBuffer callocShort(int var1);

   public abstract IntBuffer callocInt(int var1);

   public abstract LongBuffer callocLong(int var1);

   public abstract FloatBuffer callocFloat(int var1);

   public IntBuffer ints(int value) {
      IntBuffer buf = this.mallocInt(1);
      buf.put(0, value);
      return buf;
   }

   public IntBuffer ints(int... values) {
      IntBuffer buf = this.mallocInt(values.length);
      buf.put(values).flip();
      return buf;
   }

   public FloatBuffer floats(float value) {
      FloatBuffer buf = this.mallocFloat(1);
      buf.put(0, value);
      return buf;
   }

   public FloatBuffer floats(float... values) {
      FloatBuffer buf = this.mallocFloat(values.length);
      buf.put(values).flip();
      return buf;
   }

   public abstract long nmalloc(int var1);

   public abstract long nmalloc(int var1, int var2);

   public abstract long ncalloc(int var1, int var2, int var3);
}
