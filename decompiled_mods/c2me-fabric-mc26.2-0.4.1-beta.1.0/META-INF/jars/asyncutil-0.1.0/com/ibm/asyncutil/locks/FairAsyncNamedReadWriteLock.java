package com.ibm.asyncutil.locks;

import com.ibm.asyncutil.util.StageSupport;
import java.util.ConcurrentModificationException;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public class FairAsyncNamedReadWriteLock<T> implements AsyncNamedReadWriteLock<T> {
   private final ConcurrentHashMap<T, AtomicReference<FairAsyncNamedReadWriteLock<T>.NamedNode>> map = new ConcurrentHashMap<>();

   @Override
   public CompletionStage<AsyncReadWriteLock.ReadLockToken> acquireReadLock(T name) {
      FairAsyncNamedReadWriteLock.NodeBox<FairAsyncNamedReadWriteLock<T>.NamedNode> created = new FairAsyncNamedReadWriteLock.NodeBox<>();

      label21:
      while (true) {
         created.ref = null;
         AtomicReference<FairAsyncNamedReadWriteLock<T>.NamedNode> headRef = this.computeIfAbsentReader(name, created);
         if (headRef == created.ref) {
            return StageSupport.completedStage(created.node);
         }

         while (true) {
            FairAsyncNamedReadWriteLock<T>.NamedNode head = headRef.get();
            switch (head.internalEnter()) {
               case SPECIAL:
                  Thread.yield();
                  continue label21;
               case TERMINATED:
               default:
                  break;
               case NORMAL:
                  return head.readFuture;
            }
         }
      }
   }

   @Override
   public CompletionStage<AsyncReadWriteLock.WriteLockToken> acquireWriteLock(T name) {
      FairAsyncNamedReadWriteLock.NodeBox<FairAsyncNamedReadWriteLock<T>.NamedNode> created = new FairAsyncNamedReadWriteLock.NodeBox<>();

      label21:
      while (true) {
         created.ref = null;
         AtomicReference<FairAsyncNamedReadWriteLock<T>.NamedNode> headRef = this.computeIfAbsentWriter(name, created);
         if (headRef == created.ref) {
            FairAsyncNamedReadWriteLock<T>.NamedNode head = created.node;
            FairAsyncNamedReadWriteLock<T>.NamedNode pred = new FairAsyncNamedReadWriteLock.NamedNode(name, Integer.MIN_VALUE);
            pred.next = head;
            head.prev = pred;
            return StageSupport.completedStage(pred.writeLockToken);
         }

         while (true) {
            FairAsyncNamedReadWriteLock<T>.NamedNode head = headRef.get();
            switch (head.internalTerminate()) {
               case SPECIAL:
                  Thread.yield();
                  continue label21;
               case TERMINATED:
               default:
                  break;
               case NORMAL:
                  FairAsyncNamedReadWriteLock<T>.NamedNode newHead = new FairAsyncNamedReadWriteLock.NamedNode(name, 1, head);
                  head.next = newHead;
                  headRef.set(newHead);
                  return head.writeLockToken;
            }
         }
      }
   }

   @Override
   public Optional<AsyncReadWriteLock.ReadLockToken> tryReadLock(T name) {
      FairAsyncNamedReadWriteLock.NodeBox<FairAsyncNamedReadWriteLock<T>.NamedNode> created = new FairAsyncNamedReadWriteLock.NodeBox<>();
      AtomicReference<FairAsyncNamedReadWriteLock<T>.NamedNode> headRef = this.computeIfAbsentReader(name, created);
      if (headRef == created.ref) {
         return Optional.of(created.node);
      }

      FairAsyncNamedReadWriteLock<T>.NamedNode h = headRef.get();
      return h.tryReadLock() ? Optional.of(h) : Optional.empty();
   }

   @Override
   public Optional<AsyncReadWriteLock.WriteLockToken> tryWriteLock(T name) {
      FairAsyncNamedReadWriteLock.NodeBox<FairAsyncNamedReadWriteLock<T>.NamedNode> created = new FairAsyncNamedReadWriteLock.NodeBox<>();
      AtomicReference<FairAsyncNamedReadWriteLock<T>.NamedNode> headRef = this.computeIfAbsentWriter(name, created);
      if (headRef == created.ref) {
         FairAsyncNamedReadWriteLock<T>.NamedNode head = created.node;
         FairAsyncNamedReadWriteLock<T>.NamedNode pred = new FairAsyncNamedReadWriteLock.NamedNode(name, Integer.MIN_VALUE);
         pred.next = head;
         head.prev = pred;
         return Optional.of(pred.writeLockToken);
      } else {
         return Optional.empty();
      }
   }

   private AtomicReference<FairAsyncNamedReadWriteLock<T>.NamedNode> computeIfAbsentReader(
      T name, FairAsyncNamedReadWriteLock.NodeBox<FairAsyncNamedReadWriteLock<T>.NamedNode> box
   ) {
      return this.map.computeIfAbsent(name, keyName -> {
         FairAsyncNamedReadWriteLock<T>.NamedNode node = new FairAsyncNamedReadWriteLock.NamedNode((T)keyName, 1);
         node.readFuture.complete(node);
         AtomicReference<FairAsyncNamedReadWriteLock<T>.NamedNode> ref = new AtomicReference<>();
         ref.lazySet(box.node = node);
         box.ref = ref;
         return ref;
      });
   }

   private AtomicReference<FairAsyncNamedReadWriteLock<T>.NamedNode> computeIfAbsentWriter(
      T name, FairAsyncNamedReadWriteLock.NodeBox<FairAsyncNamedReadWriteLock<T>.NamedNode> box
   ) {
      return this.map.computeIfAbsent(name, keyName -> {
         AtomicReference<FairAsyncNamedReadWriteLock<T>.NamedNode> ref = new AtomicReference<>();
         ref.lazySet(box.node = new FairAsyncNamedReadWriteLock.NamedNode((T)keyName, 1, null));
         box.ref = ref;
         return ref;
      });
   }

   boolean isEmpty() {
      return this.map.isEmpty();
   }

   private final class NamedNode extends FairAsyncReadWriteLock.Node {
      private final T name;

      NamedNode(T name, int initState) {
         super(initState);
         this.name = name;
      }

      NamedNode(T name, int initState, FairAsyncNamedReadWriteLock<T>.NamedNode prev) {
         super(initState, prev);
         this.name = name;
      }

      @Override
      void onExit(int state) {
         if (state == 0) {
            AtomicReference<FairAsyncNamedReadWriteLock<T>.NamedNode> removed = FairAsyncNamedReadWriteLock.this.map.remove(this.name);
            if (removed == null) {
               throw new ConcurrentModificationException("lock name's hashCode or equality has changed since time of acquisition:" + this.name);
            }

            assert removed.get() == this;
         }
      }

      @Override
      boolean isSpecialEnterState(int state) {
         return state == 0;
      }

      @Override
      boolean isSpecialTerminateState(int state) {
         return state == 0;
      }
   }

   private static final class NodeBox<E> {
      E node = (E)null;
      AtomicReference<E> ref = null;

      private NodeBox() {
      }
   }
}
