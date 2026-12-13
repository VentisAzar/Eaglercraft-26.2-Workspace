package com.ibm.asyncutil.locks;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

public class FairAsyncReadWriteLock implements AsyncReadWriteLock {
   volatile FairAsyncReadWriteLock.Node head;

   public FairAsyncReadWriteLock() {
      FairAsyncReadWriteLock.Node h = new FairAsyncReadWriteLock.Node(0);
      h.readFuture.complete(h);
      this.head = h;
   }

   @Override
   public final CompletionStage<AsyncReadWriteLock.ReadLockToken> acquireReadLock() {
      FairAsyncReadWriteLock.Node h;
      do {
         h = this.head;
      } while (this.head.internalEnter() != AbstractSimpleEpoch.Status.NORMAL);

      return h.readFuture;
   }

   @Override
   public final Optional<AsyncReadWriteLock.ReadLockToken> tryReadLock() {
      FairAsyncReadWriteLock.Node h = this.head;
      return h.tryReadLock() ? Optional.of(h) : Optional.empty();
   }

   @Override
   public final CompletionStage<AsyncReadWriteLock.WriteLockToken> acquireWriteLock() {
      FairAsyncReadWriteLock.Node h;
      do {
         h = this.head;
      } while (this.head.internalTerminate() != AbstractSimpleEpoch.Status.NORMAL);

      this.head = h.next = new FairAsyncReadWriteLock.Node(1, h);
      return h.writeLockToken;
   }

   @Override
   public final Optional<AsyncReadWriteLock.WriteLockToken> tryWriteLock() {
      FairAsyncReadWriteLock.Node h = this.head;
      if (h.tryWriteLock()) {
         this.head = h.next = new FairAsyncReadWriteLock.Node(1, h);
         return Optional.of(h.writeLockToken);
      } else {
         return Optional.empty();
      }
   }

   static class Node extends AbstractSimpleEpoch implements AsyncReadWriteLock.ReadLockToken, AsyncStampedLock.Stamp {
      final CompletableFuture<AsyncReadWriteLock.ReadLockToken> readFuture;
      final FairAsyncReadWriteLock.Node.WriteLockFutureToken writeLockToken;
      FairAsyncReadWriteLock.Node next;
      FairAsyncReadWriteLock.Node prev;
      private Thread releaseThread;

      private Node() {
         this.readFuture = null;
         this.writeLockToken = null;
      }

      Node(int initialEntrants) {
         this(initialEntrants, new FairAsyncReadWriteLock.Node());
         this.prev.next = this;
      }

      Node(int initialEntrants, FairAsyncReadWriteLock.Node predecessor) {
         this.lazySet(initialEntrants);
         this.prev = predecessor;
         this.readFuture = new CompletableFuture<>();
         this.writeLockToken = new FairAsyncReadWriteLock.Node.WriteLockFutureToken();
      }

      @Override
      public final void releaseLock() {
         this.close();
      }

      @Override
      final void onCleared() {
         this.releaseThread = Thread.currentThread();
         if (this.releaseThread.equals(this.prev.releaseThread)) {
            FairAsyncReadWriteLock.Node unlink = this.prev;
            this.prev = unlink.prev;
            unlink.prev.next = this;
            unlink.prev = unlink.next = null;
            unlink.releaseThread = null;
         } else {
            FairAsyncReadWriteLock.Node sentinel = this.prev;

            FairAsyncReadWriteLock.Node toComplete;
            do {
               toComplete = sentinel.next;
               sentinel.next = null;
               toComplete.writeLockToken.complete();
            } while (sentinel.next != null);

            toComplete.releaseThread = null;
            toComplete.prev = null;
         }
      }

      final boolean tryReadLock() {
         return this.readFuture.isDone() && this.internalEnter() == AbstractSimpleEpoch.Status.NORMAL;
      }

      final boolean tryWriteLock() {
         return this.compareAndSet(0, Integer.MIN_VALUE);
      }

      @Override
      public final boolean validate() {
         return !PlatformDependent.loadFence() ? false : !this.isCleared();
      }

      class WriteLockFutureToken extends CompletableFuture<AsyncReadWriteLock.WriteLockToken> implements AsyncReadWriteLock.WriteLockToken {
         @Override
         public void releaseLock() {
            this.downgradeLock().releaseLock();
         }

         @Override
         public AsyncReadWriteLock.ReadLockToken downgradeLock() {
            FairAsyncReadWriteLock.Node n = Node.this.next;
            if (!n.readFuture.complete(n)) {
               throw new IllegalStateException("released or downgraded write lock not in locked state");
            } else {
               return n;
            }
         }

         private void complete() {
            if (!this.complete(this)) {
               throw new AssertionError();
            }
         }
      }
   }
}
