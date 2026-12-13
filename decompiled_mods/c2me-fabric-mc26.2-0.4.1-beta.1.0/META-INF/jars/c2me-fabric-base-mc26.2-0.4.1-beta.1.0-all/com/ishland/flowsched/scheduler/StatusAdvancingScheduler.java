package com.ishland.flowsched.scheduler;

import com.ishland.flowsched.util.Assertions;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.schedulers.Schedulers;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.StampedLock;

public abstract class StatusAdvancingScheduler<K, V, Ctx, UserData> {
   public static final Runnable NO_OP = () -> {};
   private final StampedLock itemsLock = new StampedLock();
   private final Object2ReferenceOpenHashMap<K, ItemHolder<K, V, Ctx, UserData>> items = new Object2ReferenceOpenHashMap<K, ItemHolder<K, V, Ctx, UserData>>() {
      protected void rehash(int newN) {
         if (this.n < newN) {
            super.rehash(newN);
         }
      }
   };
   private final ObjectFactory objectFactory;

   protected StatusAdvancingScheduler() {
      this(new ObjectFactory.DefaultObjectFactory());
   }

   protected StatusAdvancingScheduler(ObjectFactory objectFactory) {
      this.objectFactory = Objects.requireNonNull(objectFactory);
   }

   protected abstract Executor getBackgroundExecutor();

   protected Scheduler getSchedulerBackedByBackgroundExecutor() {
      return Schedulers.from(this.getBackgroundExecutor());
   }

   protected abstract ItemStatus<K, V, Ctx> getUnloadedStatus();

   protected abstract Ctx makeContext(ItemHolder<K, V, Ctx, UserData> var1, ItemStatus<K, V, Ctx> var2, KeyStatusPair<K, V, Ctx>[] var3, boolean var4);

   protected ExceptionHandlingAction handleTransactionException(
      ItemHolder<K, V, Ctx, UserData> holder, ItemStatus<K, V, Ctx> nextStatus, boolean isUpgrade, Throwable throwable
   ) {
      throwable.printStackTrace();
      return ExceptionHandlingAction.MARK_BROKEN;
   }

   protected void handleUnrecoverableException(Throwable throwable) {
   }

   protected void onItemConstruct(ItemHolder<K, V, Ctx, UserData> holder) {
   }

   protected void onItemCreation(ItemHolder<K, V, Ctx, UserData> holder) {
   }

   protected void onItemRemoval(ItemHolder<K, V, Ctx, UserData> holder) {
   }

   protected void onItemUpgrade(ItemHolder<K, V, Ctx, UserData> holder, ItemStatus<K, V, Ctx> statusReached) {
   }

   protected void onItemDowngrade(ItemHolder<K, V, Ctx, UserData> holder, ItemStatus<K, V, Ctx> statusReached) {
   }

   void tickHolder0(ItemHolder<K, V, Ctx, UserData> holder) {
      K key = holder.getKey();
      if (this.getHolder(key) == holder) {
         if (holder.isBusy()) {
            this.tickHandleBusy0(holder);
         } else {
            ItemStatus<K, V, Ctx> current;
            ItemStatus<K, V, Ctx> nextStatus;
            Cancellable cancellable;
            synchronized (holder) {
               if (holder.isBusy()) {
                  holder.executeCriticalSectionAndBusy(() -> this.tickHandleBusy0(holder));
                  return;
               }

               current = holder.getStatus();
               nextStatus = this.getNextStatus(current, holder.getTargetStatus());
               Assertions.assertTrue(holder.getStatus() == current);
               holder.validateCompletedFutures(current);
               if (nextStatus == current) {
                  holder.flushUnloadedStatus(current);
                  holder.validateAllFutures();
                  if (current.equals(this.getUnloadedStatus())) {
                     if (holder.isDependencyDirty()) {
                        holder.scheduleFlushDependencyCache(this);
                        holder.markDirty(this);
                        return;
                     }

                     if (holder.holdsDependency()) {
                        if (holder.isDependencyDirty()) {
                           holder.markDirty(this);
                           return;
                        }

                        System.err.println(String.format("BUG: %s still holds some dependencies when ready for unloading", holder.getKey()));
                     }

                     this.onItemRemoval(holder);
                     holder.release();
                     long lock = this.itemsLock.writeLock();

                     try {
                        this.items.remove(key);
                     } finally {
                        this.itemsLock.unlockWrite(lock);
                     }

                     return;
                  }

                  holder.scheduleFlushDependencyCache(this);
                  return;
               }

               if (current.ordinal() < nextStatus.ordinal() && (holder.getFlags() & 2) != 0) {
                  return;
               }

               cancellable = new Cancellable();
               holder.submitAction(cancellable, nextStatus);
               holder.busyRefCounter().incrementRefCount();
            }

            try {
               Assertions.assertTrue(holder.getStatus() == current);
               if (current.ordinal() < nextStatus.ordinal()) {
                  this.advanceStatus0(holder, nextStatus, key, cancellable);
               } else {
                  this.downgradeStatus0(holder, current, nextStatus, key, cancellable);
               }
            } finally {
               holder.busyRefCounter().decrementRefCount();
            }
         }
      }
   }

   private void tickHandleBusy0(ItemHolder<K, V, Ctx, UserData> holder) {
      ItemStatus<K, V, Ctx> statusTo = holder.changingStatusTo();
      ItemStatus<K, V, Ctx> current = holder.getStatus();
      ItemStatus<K, V, Ctx> nextStatus = this.getNextStatus(current, holder.getTargetStatus());
      ItemStatus<K, V, Ctx> projectedCurrent = statusTo != null ? statusTo : current;
      if (nextStatus != projectedCurrent) {
         holder.tryCancelAction();
      }

      holder.consolidateMarkDirty(this);
   }

   private void downgradeStatus0(
      ItemHolder<K, V, Ctx, UserData> holder, ItemStatus<K, V, Ctx> current, ItemStatus<K, V, Ctx> nextStatus, K key, Cancellable cancellable
   ) {
      KeyStatusPair<K, V, Ctx>[] dependencies = holder.getDependencies(current);
      Assertions.assertTrue(dependencies != null, "No dependencies for downgrade");
      AtomicReference<Ctx> contextRef = new AtomicReference(null);
      AtomicBoolean hasDowngraded = new AtomicBoolean(false);
      Completable completable = Completable.defer(() -> {
         Assertions.assertTrue(holder.isBusy());
         Ctx ctx = this.makeContext(holder, current, dependencies, false);
         Assertions.assertTrue(ctx != null);
         contextRef.setPlain(ctx);
         return current.preDowngradeFromThis(ctx, cancellable);
      }).andThen(Completable.defer(() -> {
         Assertions.assertTrue(holder.isBusy());
         boolean success = holder.setStatus(nextStatus, false);
         Assertions.assertTrue(success, "setStatus on downgrade failed");
         hasDowngraded.setPlain(true);
         Ctx ctx = contextRef.getPlain();
         Objects.requireNonNull(ctx);
         Completable stage = current.downgradeFromThis(ctx, cancellable);
         return stage.cache();
      })).doOnEvent(throwable -> {
         try {
            Assertions.assertTrue(holder.isBusy());
            Throwable actual = throwable;

            while (actual instanceof CompletionException) {
               CompletionException ex = (CompletionException)actual;
               actual = ex.getCause();
            }

            if (cancellable.isCancelled() && actual instanceof CancellationException) {
               if (hasDowngraded.getPlain()) {
                  holder.setStatus(current, true);
                  holder.finishAction();
               } else {
                  holder.finishAndFireTicketsUnsafe(current);
               }

               holder.consolidateMarkDirty(this);
               return;
            }

            holder.finishAction();
            ExceptionHandlingAction action = this.tryHandleTransactionException(holder, nextStatus, false, throwable);
            switch (action) {
               case PROCEED:
                  this.releaseDependencies(holder, current);
                  break;
               case MARK_BROKEN:
                  holder.setFlag(2);
                  this.clearDependencies0(holder, current);
            }

            holder.consolidateMarkDirty(this);
            this.onItemDowngrade(holder, nextStatus);
         } catch (Throwable t) {
            t.printStackTrace();
         }
      });
      holder.subscribeOp(completable);
   }

   private void advanceStatus0(ItemHolder<K, V, Ctx, UserData> holder, ItemStatus<K, V, Ctx> nextStatus, K key, Cancellable cancellation) {
      KeyStatusPair<K, V, Ctx>[] dependencies = nextStatus.getDependencies(holder);
      Cancellable upgradeCancellable = new Cancellable();
      Cancellable depCancellable = new Cancellable();
      cancellation.setup(() -> {
         upgradeCancellable.cancel();
         depCancellable.cancel();
      });
      AtomicReference<Ctx> contextRef = new AtomicReference(null);
      Completable completable = this.getDependencyFuture0(dependencies, holder, nextStatus, depCancellable).andThen(Completable.defer(() -> {
         Assertions.assertTrue(holder.isBusy());
         Ctx ctx = this.makeContext(holder, nextStatus, dependencies, false);
         Assertions.assertTrue(ctx != null);
         contextRef.setPlain(ctx);
         return nextStatus.upgradeToThis(ctx, upgradeCancellable).cache();
      })).onErrorResumeNext(throwable -> {
         try {
            Assertions.assertTrue(holder.isBusy());
            Throwable actual = throwable;

            while (actual instanceof CompletionException) {
               CompletionException ex = (CompletionException)actual;
               actual = ex.getCause();
            }

            if (upgradeCancellable.isCancelled() && actual instanceof CancellationException) {
               if (holder.getDependencies(nextStatus) != null) {
                  this.releaseDependencies(holder, nextStatus);
               }

               holder.consolidateMarkDirty(this);
               return Completable.error(throwable);
            } else {
               Assertions.assertTrue(holder.getDependencies(nextStatus) != null);
               ExceptionHandlingAction action = this.tryHandleTransactionException(holder, nextStatus, true, throwable);
               switch (action) {
                  case PROCEED:
                     return Completable.complete();
                  case MARK_BROKEN:
                     holder.setFlag(2);
                     this.clearDependencies0(holder, nextStatus);
                     holder.consolidateMarkDirty(this);
                     return Completable.error(throwable);
                  default:
                     throw new IllegalStateException("Unexpected value: " + action);
               }
            }
         } catch (Throwable t) {
            t.printStackTrace();
            if (throwable != null) {
               throwable.addSuppressed(t);
               return Completable.error(throwable);
            } else {
               return Completable.error(t);
            }
         }
      }).doOnEvent(throwable -> {
         try {
            if (throwable == null) {
               holder.setStatus(nextStatus, false);
               this.rerequestDependencies(holder, nextStatus);
               holder.consolidateMarkDirty(this);
               this.onItemUpgrade(holder, nextStatus);
            }
         } catch (Throwable t) {
            try {
               holder.setFlag(2);
               this.clearDependencies0(holder, nextStatus);
               holder.consolidateMarkDirty(this);
            } catch (Throwable t1) {
               t.addSuppressed(t1);
            }

            t.printStackTrace();
         }
      }).doOnEvent(unused -> holder.finishAction()).andThen(Completable.defer(() -> {
         Ctx ctx = contextRef.getPlain();
         Assertions.assertTrue(ctx != null);
         return nextStatus.postUpgradeToThis(ctx).cache();
      }).onErrorResumeNext(throwable -> {
         ExceptionHandlingAction action = this.tryHandleTransactionException(holder, nextStatus, true, throwable);
         switch (action) {
            case PROCEED:
               return Completable.complete();
            case MARK_BROKEN:
               holder.setFlag(2);
               holder.consolidateMarkDirty(this);
               holder.executeCriticalSectionAndBusy(() -> {
                  holder.busyRefCounter().incrementRefCount();
                  Cancellable cancellation1 = new Cancellable();
                  cancellation1.complete();
                  holder.submitAction(cancellation1, nextStatus.getPrev());

                  try {
                     this.downgradeStatus0(holder, nextStatus, nextStatus.getPrev(), key, cancellation1);
                  } finally {
                     holder.busyRefCounter().decrementRefCount();
                  }
               });
               return Completable.error(throwable);
            default:
               throw new IllegalStateException("Unexpected value: " + action);
         }
      })).onErrorComplete().cache();
      holder.subscribeOp(completable);
      Assertions.assertTrue(holder.isBusy() || upgradeCancellable.isCancelled() || holder.getStatus() == nextStatus);
   }

   private void rerequestDependencies(ItemHolder<K, V, Ctx, UserData> holder, ItemStatus<K, V, Ctx> status) {
      KeyStatusPair<K, V, Ctx>[] curDep = holder.getDependencies(status);
      KeyStatusPair<K, V, Ctx>[] newDep = status.getDependencies(holder);
      KeyStatusPair<K, V, Ctx>[] toAdd = status.getDependenciesToAdd(holder);
      KeyStatusPair<K, V, Ctx>[] toRemove = status.getDependenciesToRemove(holder);
      holder.setDependencies(status, null);
      holder.setDependencies(status, newDep);
      if (toAdd.length > 0) {
         ItemTicket ticket = new ItemTicket(ItemTicket.TicketType.DEPENDENCY, holder.getKey(), null, toAdd.length);

         for (KeyStatusPair<K, V, Ctx> pair : toAdd) {
            holder.addDependencyTicket(this, pair.key(), pair.status(), ticket);
         }
      }

      for (KeyStatusPair<K, V, Ctx> pair : toRemove) {
         holder.removeDependencyTicket(pair.key(), pair.status());
      }
   }

   public ItemHolder<K, V, Ctx, UserData> getHolder(K key) {
      long stamp = this.itemsLock.tryOptimisticRead();
      if (stamp != 0L) {
         try {
            ItemHolder<K, V, Ctx, UserData> holder = (ItemHolder<K, V, Ctx, UserData>)this.items.get(key);
            if (this.itemsLock.validate(stamp)) {
               return holder;
            }
         } catch (Throwable var9) {
         }
      }

      stamp = this.itemsLock.readLock();

      try {
         return (ItemHolder<K, V, Ctx, UserData>)this.items.get(key);
      } finally {
         this.itemsLock.unlockRead(stamp);
      }
   }

   private ItemHolder<K, V, Ctx, UserData> getOrCreateHolder(K key) {
      long stamp = this.itemsLock.tryOptimisticRead();
      boolean tryReadAgain = true;
      if (stamp != 0L) {
         try {
            ItemHolder<K, V, Ctx, UserData> holder = (ItemHolder<K, V, Ctx, UserData>)this.items.get(key);
            if (this.itemsLock.validate(stamp)) {
               tryReadAgain = false;
               if (holder != null) {
                  return holder;
               }
            }
         } catch (Throwable var15) {
         }
      }

      long writeStamp;
      ItemHolder<K, V, Ctx, UserData> holder;
      if (tryReadAgain) {
         stamp = this.itemsLock.readLock();

         try {
            holder = (ItemHolder<K, V, Ctx, UserData>)this.items.get(key);
         } catch (Throwable t) {
            t.printStackTrace();
            this.itemsLock.unlockRead(stamp);
            throw t;
         }

         if (holder != null) {
            this.itemsLock.unlockRead(stamp);
            return holder;
         }

         holder = this.createHolder0(key);
         writeStamp = this.itemsLock.tryConvertToWriteLock(stamp);
         if (writeStamp == 0L) {
            this.itemsLock.unlockRead(stamp);
            writeStamp = this.itemsLock.writeLock();
         }
      } else {
         holder = this.createHolder0(key);
         writeStamp = this.itemsLock.writeLock();
      }

      try {
         ItemHolder<K, V, Ctx, UserData> inMap = (ItemHolder<K, V, Ctx, UserData>)this.items.putIfAbsent(key, holder);
         if (inMap == null) {
            this.onItemCreation(holder);
         } else {
            holder = inMap;
         }
      } finally {
         this.itemsLock.unlockWrite(writeStamp);
      }

      return holder;
   }

   public int itemCount() {
      this.itemsLock.tryOptimisticRead();
      return this.items.size();
   }

   protected void wakeUp() {
   }

   private Completable getDependencyFuture0(
      KeyStatusPair<K, V, Ctx>[] dependencies, ItemHolder<K, V, Ctx, UserData> holder, ItemStatus<K, V, Ctx> nextStatus, Cancellable cancellable
   ) {
      int size = dependencies.length;
      if (size == 0) {
         cancellable.setup(NO_OP);
         cancellable.complete();
         holder.setDependencies(nextStatus, dependencies);
         return Completable.complete();
      } else {
         return Completable.create(emitter -> {
            AtomicBoolean finished = new AtomicBoolean(false);
            holder.setDependencies(nextStatus, dependencies);
            cancellable.setup(() -> {
               if (finished.compareAndSet(false, true)) {
                  this.releaseDependencies(holder, nextStatus);
                  holder.scheduleFlushDependencyCache(this);
                  emitter.onError(new CancellationException());
               }
            });

            try {
               Runnable callback = () -> {
                  if (finished.compareAndSet(false, true)) {
                     cancellable.complete();
                     holder.getCriticalSectionExecutor().execute(emitter::onComplete);
                  }
               };
               ItemTicket ticket = new ItemTicket(ItemTicket.TicketType.DEPENDENCY, holder.getKey(), callback, dependencies.length);

               for (KeyStatusPair<K, V, Ctx> dependency : dependencies) {
                  Assertions.assertTrue(!dependency.key().equals(holder.getKey()));
                  holder.addDependencyTicket(this, dependency.key(), dependency.status(), ticket);
               }
            } catch (Throwable t) {
               t.printStackTrace();
               if (finished.compareAndSet(false, true)) {
                  this.releaseDependencies(holder, nextStatus);
                  holder.scheduleFlushDependencyCache(this);
                  emitter.onError(t);
               }
            }
         });
      }
   }

   public ItemHolder<K, V, Ctx, UserData> addTicket(K key, ItemStatus<K, V, Ctx> targetStatus, Runnable callback) {
      return this.addTicket(key, key, targetStatus, callback);
   }

   public ItemHolder<K, V, Ctx, UserData> addTicket(K key, Object source, ItemStatus<K, V, Ctx> targetStatus, Runnable callback) {
      return this.addTicket(key, ItemTicket.TicketType.EXTERNAL, source, targetStatus, callback);
   }

   public ItemHolder<K, V, Ctx, UserData> addTicket(K key, ItemTicket.TicketType type, Object source, ItemStatus<K, V, Ctx> targetStatus, Runnable callback) {
      return this.addTicket0(key, targetStatus, new ItemTicket(type, source, callback));
   }

   public ItemHolder<K, V, Ctx, UserData> addTicket0(K key, ItemStatus<K, V, Ctx> targetStatus, ItemTicket ticket) {
      Objects.requireNonNull(targetStatus);
      Objects.requireNonNull(ticket);
      if (this.getUnloadedStatus().equals(targetStatus)) {
         throw new IllegalArgumentException("Cannot add ticket to unloaded status");
      }

      try {
         ItemHolder<K, V, Ctx, UserData> holder;
         while (true) {
            holder = this.getOrCreateHolder(key);
            synchronized (holder) {
               if (holder.isOpen()) {
                  holder.busyRefCounter().incrementRefCount();
                  break;
               }
            }
         }

         try {
            holder.addTicket(targetStatus, ticket);
            holder.consolidateMarkDirty(this);
         } finally {
            holder.busyRefCounter().decrementRefCount();
         }

         return holder;
      } catch (Throwable t) {
         t.printStackTrace();
         throw new RuntimeException(t);
      }
   }

   private ItemHolder<K, V, Ctx, UserData> createHolder0(K k) {
      ItemHolder<K, V, Ctx, UserData> holder = new ItemHolder<>(this.getUnloadedStatus(), k, this.objectFactory, this.getBackgroundExecutor());
      this.onItemConstruct(holder);
      return holder;
   }

   public void removeTicket(K key, ItemStatus<K, V, Ctx> targetStatus) {
      this.removeTicket(key, ItemTicket.TicketType.EXTERNAL, key, targetStatus);
   }

   public void removeTicket(K key, ItemTicket.TicketType type, Object source, ItemStatus<K, V, Ctx> targetStatus) {
      this.removeTicket0(key, targetStatus, new ItemTicket(type, source, null));
   }

   public void removeTicket0(K key, ItemStatus<K, V, Ctx> targetStatus, ItemTicket ticket) {
      Objects.requireNonNull(targetStatus);
      Objects.requireNonNull(ticket);
      ItemHolder<K, V, Ctx, UserData> holder = this.getHolder(key);
      if (holder == null) {
         throw new IllegalStateException("No such item");
      }

      holder.removeTicket(targetStatus, ticket);
      holder.tryMarkDirty(this);
   }

   public void swapTicket(K key, ItemStatus<K, V, Ctx> origStatus, ItemTicket orig, ItemStatus<K, V, Ctx> targetStatus, ItemTicket ticket) {
      Objects.requireNonNull(origStatus);
      Objects.requireNonNull(orig);
      Objects.requireNonNull(targetStatus);
      Objects.requireNonNull(ticket);
      ItemHolder<K, V, Ctx, UserData> holder = this.getHolder(key);
      if (holder == null) {
         throw new IllegalStateException("No such item");
      }

      holder.swapTicket(origStatus, orig, targetStatus, ticket);
      holder.markDirty(this);
   }

   private ItemStatus<K, V, Ctx> getNextStatus(ItemStatus<K, V, Ctx> current, ItemStatus<K, V, Ctx> target) {
      Assertions.assertTrue(target != null);
      int compare = Integer.compare(current.ordinal(), target.ordinal());
      if (compare < 0) {
         return current.getNext();
      } else {
         return compare == 0 ? current : current.getPrev();
      }
   }

   private ExceptionHandlingAction tryHandleTransactionException(
      ItemHolder<K, V, Ctx, UserData> holder, ItemStatus<K, V, Ctx> nextStatus, boolean isUpgrade, Throwable throwable
   ) {
      if (throwable == null) {
         return ExceptionHandlingAction.PROCEED;
      }

      try {
         return this.handleTransactionException(holder, nextStatus, isUpgrade, throwable);
      } catch (Throwable t) {
         t.printStackTrace();
         return ExceptionHandlingAction.MARK_BROKEN;
      }
   }

   private void clearDependencies0(ItemHolder<K, V, Ctx, UserData> holder, ItemStatus<K, V, Ctx> fromStatus) {
      for (int i = fromStatus.ordinal(); i > 0; i--) {
         ItemStatus<K, V, Ctx> status = this.getUnloadedStatus().getAllStatuses()[i];
         this.releaseDependencies(holder, status);
         holder.setDependencies(status, new KeyStatusPair[0]);
      }
   }

   private void releaseDependencies(ItemHolder<K, V, Ctx, UserData> holder, ItemStatus<K, V, Ctx> status) {
      KeyStatusPair<K, V, Ctx>[] dependencies = holder.getDependencies(status);

      for (KeyStatusPair<K, V, Ctx> dependency : dependencies) {
         holder.removeDependencyTicket(dependency.key(), dependency.status());
      }

      holder.setDependencies(status, null);
   }
}
