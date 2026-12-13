package com.ishland.c2me.fixes.chunkio.threading_issues.common;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.concurrent.ForkJoinPool.ManagedBlocker;
import java.util.concurrent.locks.ReentrantLock;

public class SynchronizedCodec<A> implements Codec<A> {
   private final ReentrantLock lock = new ReentrantLock(false);
   private final Codec<A> delegate;

   public SynchronizedCodec(Codec<A> delegate) {
      this.delegate = delegate;
   }

   public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
      try {
         this.lock.lockInterruptibly();
         return this.delegate.decode(ops, input);
      } catch (InterruptedException e) {
         throw new RuntimeException(e);
      } finally {
         if (this.lock.isHeldByCurrentThread()) {
            this.lock.unlock();
         }
      }
   }

   public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
      try {
         this.lock.lockInterruptibly();
         return this.delegate.encode(input, ops, prefix);
      } catch (InterruptedException e) {
         throw new RuntimeException(e);
      } finally {
         if (this.lock.isHeldByCurrentThread()) {
            this.lock.unlock();
         }
      }
   }

   class ManagedLocker implements ManagedBlocker {
      boolean hasLock = false;

      @Override
      public boolean block() {
         if (!this.hasLock) {
            SynchronizedCodec.this.lock.lock();
         }

         return true;
      }

      @Override
      public boolean isReleasable() {
         return this.hasLock || (this.hasLock = SynchronizedCodec.this.lock.tryLock());
      }
   }
}
