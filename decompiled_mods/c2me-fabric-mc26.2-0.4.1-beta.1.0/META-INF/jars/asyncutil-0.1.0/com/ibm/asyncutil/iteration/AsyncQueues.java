package com.ibm.asyncutil.iteration;

import com.ibm.asyncutil.locks.AsyncSemaphore;
import com.ibm.asyncutil.locks.FairAsyncSemaphore;
import com.ibm.asyncutil.util.Either;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;

public final class AsyncQueues {
   private AsyncQueues() {
   }

   public static <T> AsyncQueue<T> unbounded() {
      return new AsyncQueues.UnboundedQueue<>();
   }

   public static <T> BoundedAsyncQueue<T> bounded() {
      return new AsyncQueues.BufferedQueue<>(1);
   }

   public static <T> BoundedAsyncQueue<T> buffered(int maxBuffer) {
      return new AsyncQueues.BufferedQueue<>(maxBuffer);
   }

   private static class BufferedQueue<T> implements BoundedAsyncQueue<T> {
      final AsyncSemaphore sendThrottle;
      final AsyncQueue<T> backingQueue;

      BufferedQueue(int bufferSize) {
         this.sendThrottle = new FairAsyncSemaphore(bufferSize);
         this.backingQueue = AsyncQueues.unbounded();
      }

      @Override
      public CompletionStage<Either<AsyncIterator.End, T>> nextStage() {
         return this.backingQueue.nextStage().thenApply(res -> {
            res.forEach(ig -> {}, t -> this.sendThrottle.release());
            return res;
         });
      }

      @Override
      public CompletionStage<Boolean> send(T item) {
         return this.sendThrottle.acquire().thenApply(ig -> {
            boolean accepted = this.backingQueue.send(item);
            if (!accepted) {
               this.sendThrottle.release();
            }

            return accepted;
         });
      }

      @Override
      public CompletionStage<Void> terminate() {
         return this.sendThrottle.acquire().thenApply(res -> {
            this.backingQueue.terminate();
            this.sendThrottle.release();
            return (Void)res;
         });
      }

      @Override
      public Optional<T> poll() {
         Optional<T> poll = this.backingQueue.poll();
         poll.ifPresent(ig -> this.sendThrottle.release());
         return poll;
      }
   }

   private static final class UnboundedQueue<T> implements AsyncQueue<T> {
      private static final AtomicReferenceFieldUpdater<AsyncQueues.UnboundedQueue, AsyncQueues.UnboundedQueue.Node> TAIL_UPDATER = AtomicReferenceFieldUpdater.newUpdater(
         AsyncQueues.UnboundedQueue.class, AsyncQueues.UnboundedQueue.Node.class, "tail"
      );
      private static final AsyncQueues.UnboundedQueue.Node<?> STOP = new AsyncQueues.UnboundedQueue.Node(AsyncIterator.End.end());
      private AsyncQueues.UnboundedQueue.Node<T> head;
      private volatile AsyncQueues.UnboundedQueue.Node<T> tail;

      private UnboundedQueue() {
         AsyncQueues.UnboundedQueue.Node<T> headTail = new AsyncQueues.UnboundedQueue.Node<>();
         this.head = headTail;
         this.tail = headTail;
      }

      public CompletableFuture<Either<AsyncIterator.End, T>> nextStage() {
         return this.head.thenApply(res -> {
            this.head = this.head.next;
            return res;
         });
      }

      @Override
      public Optional<T> poll() {
         Either<AsyncIterator.End, T> currentResult = this.head.getNow(null);
         if (currentResult != null) {
            this.head = this.head.next;
            return currentResult.right();
         } else {
            return Optional.empty();
         }
      }

      @Override
      public boolean send(T item) {
         return this.sendImpl(Either.right(item), new AsyncQueues.UnboundedQueue.Node<>());
      }

      @Override
      public void terminate() {
         this.sendImpl(AsyncIterator.End.end(), stopNode());
      }

      private boolean sendImpl(Either<AsyncIterator.End, T> item, AsyncQueues.UnboundedQueue.Node<T> newTail) {
         AsyncQueues.UnboundedQueue.Node<T> oldTail;
         do {
            oldTail = this.tail;
            if (oldTail == STOP) {
               return false;
            }
         } while (!TAIL_UPDATER.compareAndSet(this, oldTail, newTail));

         oldTail.next = newTail;
         oldTail.complete(item);
         return true;
      }

      private static <T> AsyncQueues.UnboundedQueue.Node<T> stopNode() {
         return (AsyncQueues.UnboundedQueue.Node<T>)STOP;
      }

      static {
         STOP.next = stopNode();
      }

      private static class Node<T> extends CompletableFuture<Either<AsyncIterator.End, T>> {
         private AsyncQueues.UnboundedQueue.Node<T> next = null;

         Node() {
         }

         Node(Either<AsyncIterator.End, T> c) {
            super.complete((T)c);
         }
      }
   }
}
