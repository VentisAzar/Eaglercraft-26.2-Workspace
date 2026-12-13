package com.ibm.asyncutil.locks;

import com.ibm.asyncutil.util.StageSupport;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;

public class FairAsyncSemaphore implements AsyncSemaphore {
   private static final long COMPLETED = Long.MIN_VALUE;
   public static final long MIN_PERMITS = -9223372036854775807L;
   public static final long MAX_PERMITS = 9223372036854775806L;
   private static final ThreadLocal<ArrayList<CompletableFuture<Void>>> TRAMPOLINE_FUTURES = ThreadLocal.withInitial(ArrayList::new);
   private static final AtomicReferenceFieldUpdater<FairAsyncSemaphore, FairAsyncSemaphore.Node> HEAD_UPDATER = AtomicReferenceFieldUpdater.newUpdater(
      FairAsyncSemaphore.class, FairAsyncSemaphore.Node.class, "head"
   );
   private static final AtomicReferenceFieldUpdater<FairAsyncSemaphore, FairAsyncSemaphore.Node> TAIL_UPDATER = AtomicReferenceFieldUpdater.newUpdater(
      FairAsyncSemaphore.class, FairAsyncSemaphore.Node.class, "tail"
   );
   private static final FairAsyncSemaphore.Node NULL_PREDECESSOR;
   private volatile FairAsyncSemaphore.Node head;
   private volatile FairAsyncSemaphore.Node tail;

   public FairAsyncSemaphore(long initialPermits) {
      if (initialPermits >= -9223372036854775807L && initialPermits <= 9223372036854775806L) {
         FairAsyncSemaphore.Node h = new FairAsyncSemaphore.Node(NULL_PREDECESSOR, initialPermits);
         if (initialPermits < 0L) {
            FairAsyncSemaphore.Node t = new FairAsyncSemaphore.Node(h);
            h.lazySetNext(t);
            this.tail = t;
         } else {
            this.tail = h;
         }

         this.head = h;
      } else {
         throw new IllegalArgumentException(
            String.format("initial permits must be within [%d, %d], given %d", -9223372036854775807L, 9223372036854775806L, initialPermits)
         );
      }
   }

   private static void checkPermitsBounds(long permits) {
      if (permits < 0L || permits > 9223372036854775806L) {
         throw new IllegalArgumentException(String.format("permits must be within [%d, %d], given %d", 0L, 9223372036854775806L, permits));
      }
   }

   private FairAsyncSemaphore.Node successorSpin(FairAsyncSemaphore.Node n) {
      assert n.getPermits() < 0L : "Only reserved nodes can have successors";

      FairAsyncSemaphore.Node next;
      while ((next = n.getNext()) == null) {
      }

      return next;
   }

   private void updateHead(FairAsyncSemaphore.Node expected, FairAsyncSemaphore.Node update) {
      HEAD_UPDATER.compareAndSet(this, expected, update);
   }

   private void updateTail(FairAsyncSemaphore.Node expected, FairAsyncSemaphore.Node update) {
      TAIL_UPDATER.compareAndSet(this, expected, update);
   }

   @Override
   public final CompletionStage<Void> acquire(long permits) {
      checkPermitsBounds(permits);
      FairAsyncSemaphore.Node t = this.tail;
      FairAsyncSemaphore.Node node = t;

      while (true) {
         long nodePermits = node.getPermits();
         if (nodePermits < 0L) {
            node = this.successorSpin(node);
         } else {
            if (permits == 0L && nodePermits == 0L) {
               FairAsyncSemaphore.Node prev = node.getPrevious();
               return prev == null ? StageSupport.voidStage() : prev.getFuture();
            }

            long diff = nodePermits - permits;
            if (node.casValue(nodePermits, diff)) {
               if (diff < 0L) {
                  FairAsyncSemaphore.Node newNode = new FairAsyncSemaphore.Node(node);
                  node.setNext(newNode);
                  this.updateTail(t, newNode);
                  return node.getFuture();
               }

               return StageSupport.voidStage();
            }
         }
      }
   }

   @Override
   public final void release(long permits) {
      checkPermitsBounds(permits);
      ArrayList<CompletableFuture<Void>> toComplete = null;
      boolean threadLeader = false;
      FairAsyncSemaphore.Node h = this.head;
      FairAsyncSemaphore.Node node = h;

      while (true) {
         long nodePermits = node.getPermits();
         if (nodePermits < 0L) {
            if (nodePermits == Long.MIN_VALUE) {
               node = this.successorSpin(node);
            } else {
               long sum = nodePermits + permits;
               if (sum < 0L) {
                  if (node.casValue(nodePermits, sum)) {
                     break;
                  }
               } else if (node.casValue(nodePermits, Long.MIN_VALUE)) {
                  node.setPrev(null);
                  if (toComplete == null) {
                     assert !threadLeader;
                     toComplete = TRAMPOLINE_FUTURES.get();
                     threadLeader = toComplete.isEmpty();
                  }

                  toComplete.add(node.getFuture());
                  if (sum == 0L) {
                     break;
                  }

                  permits = sum;
                  node = this.successorSpin(node);
               }
            }
         } else {
            if (9223372036854775806L - permits < nodePermits) {
               throw new IllegalStateException(
                  String.format("Exceeded maximum allowed semaphore permits: %d + %d > %d", nodePermits, permits, 9223372036854775806L)
               );
            }

            if (node.casValue(nodePermits, nodePermits + permits)) {
               break;
            }
         }
      }

      if (node != h) {
         this.updateHead(h, node);
      }

      if (threadLeader) {
         if (toComplete == null) {
            throw new AssertionError();
         }

         for (int i = 0; i < toComplete.size(); i++) {
            toComplete.get(i).complete(null);
         }

         TRAMPOLINE_FUTURES.remove();
      }
   }

   @Override
   public final boolean tryAcquire(long permits) {
      checkPermitsBounds(permits);
      FairAsyncSemaphore.Node h = this.head;
      FairAsyncSemaphore.Node node = h;

      while (true) {
         long nodePermits = node.getPermits();
         if (nodePermits != Long.MIN_VALUE) {
            long diff;
            if (nodePermits < 0L || (diff = nodePermits - permits) < 0L) {
               return false;
            }

            if (node.casValue(nodePermits, diff)) {
               if (h != node) {
                  this.updateHead(h, node);
               }

               if (permits != 0L) {
                  return true;
               }

               FairAsyncSemaphore.Node prev = node.getPrevious();
               return prev == null || prev.getPermits() == Long.MIN_VALUE;
            }
         } else {
            node = this.successorSpin(node);
         }
      }
   }

   @Override
   public final long drainPermits() {
      FairAsyncSemaphore.Node h = this.head;

      long nodePermits;
      do {
         nodePermits = h.getPermits();
         if (nodePermits <= 0L) {
            return 0L;
         }
      } while (!h.casValue(nodePermits, 0L));

      return nodePermits;
   }

   @Override
   public final long getAvailablePermits() {
      long sum = 0L;

      for (FairAsyncSemaphore.Node n = this.head; n != null; n = n.getNext()) {
         long permits = n.getPermits();
         if (permits != Long.MIN_VALUE) {
            sum = Math.addExact(sum, permits);
         }
      }

      return sum;
   }

   @Override
   public final int getQueueLength() {
      int count = 0;

      for (FairAsyncSemaphore.Node n = this.head; n != null; n = n.getNext()) {
         long permits = n.getPermits();
         if (permits < 0L && permits != Long.MIN_VALUE) {
            count++;
         }
      }

      return count;
   }

   @Override
   public String toString() {
      FairAsyncSemaphore.Node h = this.head;
      FairAsyncSemaphore.Node t = this.tail;
      int count = 0;
      long sum = 0L;

      for (FairAsyncSemaphore.Node n = h; n != null; n = n.getNext()) {
         long permits = n.getPermits();
         if (permits != Long.MIN_VALUE) {
            sum = Math.addExact(sum, permits);
         }

         count++;
      }

      return "FairAsyncSemaphore [permits=" + sum + ", nodes=" + count + ", head=" + h + ", tail=" + t + "]";
   }

   static {
      FairAsyncSemaphore.Node n = new FairAsyncSemaphore.Node(null, Long.MIN_VALUE);
      n.getFuture().complete(null);
      NULL_PREDECESSOR = n;
   }

   private static final class Node extends AtomicLong {
      private static final AtomicReferenceFieldUpdater<FairAsyncSemaphore.Node, FairAsyncSemaphore.Node> NEXT_UPDATER = AtomicReferenceFieldUpdater.newUpdater(
         FairAsyncSemaphore.Node.class, FairAsyncSemaphore.Node.class, "next"
      );
      private final CompletableFuture<Void> future = new CompletableFuture<>();
      private volatile FairAsyncSemaphore.Node next;
      private FairAsyncSemaphore.Node prev;

      Node(FairAsyncSemaphore.Node prev) {
         this.prev = prev;
      }

      Node(FairAsyncSemaphore.Node prev, long initialValue) {
         this.prev = prev;
         this.lazySet(initialValue);
      }

      long getPermits() {
         return this.get();
      }

      boolean casValue(long expected, long update) {
         return this.compareAndSet(expected, update);
      }

      CompletableFuture<Void> getFuture() {
         return this.future;
      }

      void lazySetNext(FairAsyncSemaphore.Node n) {
         NEXT_UPDATER.lazySet(this, n);
      }

      void setNext(FairAsyncSemaphore.Node n) {
         this.next = n;
      }

      FairAsyncSemaphore.Node getNext() {
         return this.next;
      }

      void setPrev(FairAsyncSemaphore.Node n) {
         this.prev = n;
      }

      FairAsyncSemaphore.Node getPrevious() {
         return this.prev;
      }

      @Override
      public String toString() {
         return "Node [" + this.getPermits() + "]";
      }
   }
}
