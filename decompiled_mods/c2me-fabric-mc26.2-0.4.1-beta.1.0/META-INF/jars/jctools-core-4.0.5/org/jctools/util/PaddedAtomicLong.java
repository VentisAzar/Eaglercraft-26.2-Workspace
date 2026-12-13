package org.jctools.util;

import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;

public class PaddedAtomicLong extends PaddedAtomicLongL2Pad {
   public PaddedAtomicLong() {
   }

   public PaddedAtomicLong(long initialValue) {
      this.svVal(initialValue);
   }

   public long get() {
      return this.lvVal();
   }

   public void set(long newValue) {
      this.svVal(newValue);
   }

   public void lazySet(long newValue) {
      this.soVal(newValue);
   }

   public long getAndSet(long newValue) {
      return this.getAndSetVal(newValue);
   }

   public boolean compareAndSet(long expect, long update) {
      return this.casVal(expect, update);
   }

   public boolean weakCompareAndSet(long expect, long update) {
      return this.casVal(expect, update);
   }

   public long getAndIncrement() {
      return this.getAndAddVal(1L);
   }

   public long getAndDecrement() {
      return this.getAndAddVal(-1L);
   }

   public long getAndAdd(long delta) {
      return this.getAndAddVal(delta);
   }

   public long incrementAndGet() {
      return this.getAndAddVal(1L) + 1L;
   }

   public long decrementAndGet() {
      return this.getAndAddVal(-1L) - 1L;
   }

   public long addAndGet(long delta) {
      return this.getAndAddVal(delta) + delta;
   }

   public long getAndUpdate(LongUnaryOperator updateFunction) {
      long prev;
      long next;
      do {
         prev = this.lvVal();
         next = updateFunction.applyAsLong(prev);
      } while (!this.casVal(prev, next));

      return prev;
   }

   public long updateAndGet(LongUnaryOperator updateFunction) {
      long prev;
      long next;
      do {
         prev = this.lvVal();
         next = updateFunction.applyAsLong(prev);
      } while (!this.casVal(prev, next));

      return next;
   }

   public long getAndAccumulate(long v, LongBinaryOperator f) {
      long prev;
      long next;
      do {
         prev = this.lvVal();
         next = f.applyAsLong(prev, v);
      } while (!this.casVal(prev, next));

      return prev;
   }

   public long accumulateAndGet(long x, LongBinaryOperator f) {
      long prev;
      long next;
      do {
         prev = this.lvVal();
         next = f.applyAsLong(prev, x);
      } while (!this.casVal(prev, next));

      return next;
   }

   @Override
   public String toString() {
      return Long.toString(this.lvVal());
   }

   @Override
   public int intValue() {
      return (int)this.lvVal();
   }

   @Override
   public long longValue() {
      return this.lvVal();
   }

   @Override
   public float floatValue() {
      return (float)this.lvVal();
   }

   @Override
   public double doubleValue() {
      return this.lvVal();
   }
}
