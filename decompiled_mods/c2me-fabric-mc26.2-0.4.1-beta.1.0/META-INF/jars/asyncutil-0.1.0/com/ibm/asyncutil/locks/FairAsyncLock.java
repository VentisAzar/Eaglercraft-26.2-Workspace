package com.ibm.asyncutil.locks;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;

public class FairAsyncLock implements AsyncLock {
   private static final FairAsyncLock.Node NULL_PREDECESSOR = new FairAsyncLock.Node();
   private static final AtomicReferenceFieldUpdater<FairAsyncLock, FairAsyncLock.Node> UPDATER = AtomicReferenceFieldUpdater.newUpdater(
      FairAsyncLock.class, FairAsyncLock.Node.class, "head"
   );
   private volatile FairAsyncLock.Node head;

   public FairAsyncLock() {
      FairAsyncLock.Node n = new FairAsyncLock.Node();
      n.prev = NULL_PREDECESSOR;
      n.complete(n);
      this.head = n;
   }

   @Override
   public CompletionStage<AsyncLock.LockToken> acquireLock() {
      FairAsyncLock.Node newHead = new FairAsyncLock.Node();
      FairAsyncLock.Node oldHead = UPDATER.getAndSet(this, newHead);
      newHead.prev = oldHead;
      oldHead.next = newHead;
      return oldHead;
   }

   @Override
   public Optional<AsyncLock.LockToken> tryLock() {
      FairAsyncLock.Node oldHead = this.head;
      FairAsyncLock.Node newHead;
      if (oldHead.isDone() && UPDATER.compareAndSet(this, oldHead, newHead = new FairAsyncLock.Node())) {
         newHead.prev = oldHead;
         oldHead.next = newHead;
         return Optional.of(oldHead);
      } else {
         return Optional.empty();
      }
   }

   private static final class Node extends CompletableFuture<AsyncLock.LockToken> implements AsyncLock.LockToken {
      FairAsyncLock.Node next;
      FairAsyncLock.Node prev;
      private Thread releaseThread;

      private Node() {
      }

      @Override
      public void releaseLock() {
         if (this.next == null) {
            throw new IllegalStateException("released lock not in locked state");
         }

         this.releaseThread = Thread.currentThread();
         if (this.releaseThread.equals(this.prev.releaseThread)) {
            this.prev.next = this.next;
            this.next.prev = this.prev;
            this.next = null;
         } else {
            do {
               FairAsyncLock.Node n = this.next;
               this.next = null;
               n.complete(n);
            } while (this.next != null);
         }

         this.releaseThread = null;
         this.prev = null;
      }
   }
}
