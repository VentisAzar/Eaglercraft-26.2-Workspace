package com.mr_toad.lib.mtjava.concurrent;

import com.google.common.annotations.GwtIncompatible;
import it.unimi.dsi.fastutil.bytes.ByteBinaryOperator;
import it.unimi.dsi.fastutil.bytes.ByteUnaryOperator;
import java.io.Serializable;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

@GwtIncompatible
public final class AtomicByte extends Number implements Serializable {
   private static final VarHandle VH;
   private volatile byte value;

   public AtomicByte(byte initial) {
      this.value = initial;
   }

   public AtomicByte() {
   }

   @Override
   public int intValue() {
      return this.value;
   }

   @Override
   public long longValue() {
      return this.value;
   }

   @Override
   public float floatValue() {
      return this.value;
   }

   @Override
   public double doubleValue() {
      return this.value;
   }

   public byte get() {
      return this.value;
   }

   public void set(byte v) {
      this.value = v;
   }

   public byte getVolatile() {
      return (byte)VH.getVolatile((AtomicByte)this);
   }

   public void lazySet(byte v) {
      VH.setRelease((AtomicByte)this, (byte)v);
   }

   public byte getAndSet(byte newValue) {
      return (byte)VH.getAndSet((AtomicByte)this, (byte)newValue);
   }

   public boolean compareAndSet(byte expected, byte newValue) {
      return VH.compareAndSet((AtomicByte)this, (byte)expected, (byte)newValue);
   }

   public byte compareAndExchange(byte expected, byte newValue) {
      return (byte)VH.compareAndExchange((AtomicByte)this, (byte)expected, (byte)newValue);
   }

   public byte getAndAdd(byte delta) {
      return (byte)VH.getAndAdd((AtomicByte)this, (byte)delta);
   }

   public byte addAndGet(byte delta) {
      return (byte)((byte)VH.getAndAdd((AtomicByte)this, (byte)delta) + delta);
   }

   public byte getAndIncrement() {
      return this.getAndAdd((byte)1);
   }

   public byte getAndDecrement() {
      return this.getAndAdd((byte)-1);
   }

   public byte incrementAndGet() {
      return this.addAndGet((byte)1);
   }

   public byte decrementAndGet() {
      return this.addAndGet((byte)-1);
   }

   public byte getAndUpdate(ByteUnaryOperator updateFunction) {
      byte prev;
      byte next;
      do {
         prev = this.get();
         next = updateFunction.apply(prev);
      } while (!this.compareAndSet(prev, next));

      return prev;
   }

   public byte updateAndGet(ByteUnaryOperator updateFunction) {
      byte prev;
      byte next;
      do {
         prev = this.get();
         next = updateFunction.apply(prev);
      } while (!this.compareAndSet(prev, next));

      return next;
   }

   public byte getAndAccumulate(byte v, ByteBinaryOperator accumulatorFunction) {
      byte prev;
      byte next;
      do {
         prev = this.get();
         next = accumulatorFunction.apply(prev, v);
      } while (!this.compareAndSet(prev, next));

      return prev;
   }

   public byte accumulateAndGet(byte v, ByteBinaryOperator accumulatorFunction) {
      byte prev;
      byte next;
      do {
         prev = this.get();
         next = accumulatorFunction.apply(prev, v);
      } while (!this.compareAndSet(prev, next));

      return next;
   }

   static {
      try {
         VH = MethodHandles.lookup().findVarHandle(AtomicByte.class, "value", byte.class);
      } catch (ReflectiveOperationException e) {
         throw new ExceptionInInitializerError(e);
      }
   }
}
