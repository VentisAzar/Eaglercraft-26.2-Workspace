package com.mr_toad.lib.mtjava.concurrent;

import com.google.common.annotations.GwtIncompatible;
import it.unimi.dsi.fastutil.bytes.ByteBinaryOperator;
import it.unimi.dsi.fastutil.bytes.ByteUnaryOperator;
import java.io.Serializable;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

@GwtIncompatible
public final class AtomicByteArray implements Serializable {
   private static final long serialVersionUID = 2862133569453604235L;
   private static final VarHandle AA = MethodHandles.arrayElementVarHandle(byte[].class);
   private byte[] array;

   public AtomicByteArray(int length) {
      this.array = new byte[length];
   }

   public AtomicByteArray(byte[] array) {
      this.array = (byte[])array.clone();
   }

   public byte get(int i) {
      return (byte)AA.getVolatile((byte[])this.array, (int)i);
   }

   public byte getAndSet(int i, byte newValue) {
      return (byte)AA.getAndSet((byte[])this.array, (int)i, (byte)newValue);
   }

   public void set(int i, byte newValue) {
      AA.setVolatile((byte[])this.array, (int)i, (byte)newValue);
   }

   public void lazySet(int i, byte newValue) {
      AA.setRelease((byte[])this.array, (int)i, (byte)newValue);
   }

   public byte[] get() {
      return this.array;
   }

   public void set(byte[] bytes) {
      this.array = bytes;
   }

   public boolean compareAndSet(int i, byte expectedValue, byte newValue) {
      return AA.compareAndSet((byte[])this.array, (int)i, (byte)expectedValue, (byte)newValue);
   }

   public boolean weakCompareAndSetPlain(int i, byte expectedValue, byte newValue) {
      return AA.weakCompareAndSetPlain((byte[])this.array, (int)i, (byte)expectedValue, (byte)newValue);
   }

   public byte getAndAdd(int i, byte delta) {
      return (byte)AA.getAndAdd((byte[])this.array, (int)i, (byte)delta);
   }

   public byte addAndGet(int i, byte delta) {
      return (byte)((byte)AA.getAndAdd((byte[])this.array, (int)i, (byte)delta) + delta);
   }

   public byte getAndIncrement(int i) {
      return this.getAndAdd(i, (byte)1);
   }

   public byte getAndDecrement(int i) {
      return this.getAndAdd(i, (byte)-1);
   }

   public byte incrementAndGet(int i) {
      return this.addAndGet(i, (byte)1);
   }

   public byte decrementAndGet(int i) {
      return this.addAndGet(i, (byte)-1);
   }

   public int length() {
      return this.array.length;
   }

   public byte getAndUpdate(int i, ByteUnaryOperator updateFunction) {
      byte prev = this.get(i);
      byte next = 0;
      boolean haveNext = false;

      while (true) {
         if (!haveNext) {
            next = updateFunction.apply(prev);
         }

         if (this.weakCompareAndSetVolatile(i, prev, next)) {
            return prev;
         }

         haveNext = prev == (prev = this.get(i));
      }
   }

   public byte updateAndGet(int i, ByteUnaryOperator updateFunction) {
      byte prev = this.get(i);
      byte next = 0;
      boolean haveNext = false;

      while (true) {
         if (!haveNext) {
            next = updateFunction.apply(prev);
         }

         if (this.weakCompareAndSetVolatile(i, prev, next)) {
            return next;
         }

         haveNext = prev == (prev = this.get(i));
      }
   }

   public byte getAndAccumulate(int i, byte x, ByteBinaryOperator accumulatorFunction) {
      byte prev = this.get(i);
      byte next = 0;
      boolean haveNext = false;

      while (true) {
         if (!haveNext) {
            next = accumulatorFunction.apply(prev, x);
         }

         if (this.weakCompareAndSetVolatile(i, prev, next)) {
            return prev;
         }

         haveNext = prev == (prev = this.get(i));
      }
   }

   public byte accumulateAndGet(int i, byte x, ByteBinaryOperator accumulatorFunction) {
      byte prev = this.get(i);
      byte next = 0;
      boolean haveNext = false;

      while (true) {
         if (!haveNext) {
            next = accumulatorFunction.apply(prev, x);
         }

         if (this.weakCompareAndSetVolatile(i, prev, next)) {
            return next;
         }

         haveNext = prev == (prev = this.get(i));
      }
   }

   @Override
   public String toString() {
      int iMax = this.length() - 1;
      if (iMax == -1) {
         return "[]";
      }

      StringBuilder b = new StringBuilder();
      b.append('[');
      int i = 0;

      while (true) {
         b.append(this.get(i));
         if (i == iMax) {
            return b.append(']').toString();
         }

         b.append(',').append(' ');
         i++;
      }
   }

   public byte getPlain(int i) {
      return (byte)AA.get((byte[])this.array, (int)i);
   }

   public void setPlain(int i, byte newValue) {
      AA.set((byte[])this.array, (int)i, (byte)newValue);
   }

   public byte getOpaque(int i) {
      return (byte)AA.getOpaque((byte[])this.array, (int)i);
   }

   public void setOpaque(int i, byte newValue) {
      AA.setOpaque((byte[])this.array, (int)i, (byte)newValue);
   }

   public byte getAcquire(int i) {
      return (byte)AA.getAcquire((byte[])this.array, (int)i);
   }

   public void setRelease(int i, byte newValue) {
      AA.setRelease((byte[])this.array, (int)i, (byte)newValue);
   }

   public byte compareAndExchange(int i, byte expectedValue, byte newValue) {
      return (byte)AA.compareAndExchange((byte[])this.array, (int)i, (byte)expectedValue, (byte)newValue);
   }

   public byte compareAndExchangeAcquire(int i, byte expectedValue, byte newValue) {
      return (byte)AA.compareAndExchangeAcquire((byte[])this.array, (int)i, (byte)expectedValue, (byte)newValue);
   }

   public int compareAndExchangeRelease(int i, byte expectedValue, byte newValue) {
      return (byte)AA.compareAndExchangeRelease((byte[])this.array, (int)i, (byte)expectedValue, (byte)newValue);
   }

   public boolean weakCompareAndSetVolatile(int i, byte expectedValue, byte newValue) {
      return AA.weakCompareAndSet((byte[])this.array, (int)i, (byte)expectedValue, (byte)newValue);
   }

   public boolean weakCompareAndSetAcquire(int i, byte expectedValue, byte newValue) {
      return AA.weakCompareAndSetAcquire((byte[])this.array, (int)i, (byte)expectedValue, (byte)newValue);
   }

   public boolean weakCompareAndSetRelease(int i, byte expectedValue, byte newValue) {
      return AA.weakCompareAndSetRelease((byte[])this.array, (int)i, (byte)expectedValue, (byte)newValue);
   }
}
