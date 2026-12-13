package com.ishland.flowsched.scheduler;

import com.ishland.flowsched.structs.OneTaskAtATimeExecutor;
import com.ishland.flowsched.util.Assertions;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.schedulers.Schedulers;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.objects.Object2ReferenceFunction;
import it.unimi.dsi.fastutil.objects.Object2ReferenceLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMap.Entry;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

public class ItemHolder<K, V, Ctx, UserData> {
   private static final VarHandle FUTURES_HANDLE = MethodHandles.arrayElementVarHandle(CompletableFuture[].class);
   private static final AtomicIntegerFieldUpdater<ItemHolder> SCHEDULED_DIRTY_UPDATER = AtomicIntegerFieldUpdater.newUpdater(ItemHolder.class, "scheduledDirty");
   public static final IllegalStateException UNLOADED_EXCEPTION = new IllegalStateException("Not loaded");
   private static final CompletableFuture<Void> UNLOADED_FUTURE = CompletableFuture.failedFuture(UNLOADED_EXCEPTION);
   private static final CompletableFuture<Void> COMPLETED_VOID_FUTURE = CompletableFuture.completedFuture(null);
   public static final int FLAG_REMOVED = 1;
   public static final int FLAG_BROKEN = 2;
   public static final int FLAG_HAVE_RETRIED = 4;
   private final K key;
   private final ItemStatus<K, V, Ctx> unloadedStatus;
   private final AtomicReference<V> item = new AtomicReference<>();
   private final AtomicReference<UserData> userData = new AtomicReference();
   private final BusyRefCounter busyRefCounter = new BusyRefCounter();
   private volatile Pair<Cancellable, ItemStatus<K, V, Ctx>> runningAction = null;
   private final TicketSet<K, V, Ctx> tickets;
   private volatile ItemStatus<K, V, Ctx> status = null;
   private final KeyStatusPair<K, V, Ctx>[][] requestedDependencies;
   private final CompletableFuture<Void>[] futures;
   private final AtomicInteger flags = new AtomicInteger(0);
   private volatile int scheduledDirty = 0;
   private final OneTaskAtATimeExecutor criticalSectionExecutor;
   private final Scheduler criticalSectionScheduler;
   private final Object2ReferenceLinkedOpenHashMap<K, byte[]> dependencyRefCnts = new Object2ReferenceLinkedOpenHashMap<K, byte[]>() {
      protected void rehash(int newN) {
         if (this.n < newN) {
            super.rehash(newN);
         }
      }
   };
   private boolean dependencyDirty = false;
   private final Object2ReferenceFunction<K, byte[]> depRefCntCreate = k -> {
      byte[] refCnt = new byte[this.status.getAllStatuses().length];
      Arrays.fill(refCnt, (byte)-1);
      return refCnt;
   };

   ItemHolder(ItemStatus<K, V, Ctx> initialStatus, K key, ObjectFactory objectFactory, Executor backgroundExecutor) {
      this.unloadedStatus = Objects.requireNonNull(initialStatus);
      this.status = this.unloadedStatus;
      this.key = Objects.requireNonNull(key);
      this.tickets = new TicketSet<>(this.unloadedStatus, objectFactory);
      ItemStatus<K, V, Ctx>[] allStatuses = initialStatus.getAllStatuses();
      this.futures = new CompletableFuture[allStatuses.length];
      this.requestedDependencies = new KeyStatusPair[allStatuses.length][];
      int i = 0;

      for (int allStatusesLength = allStatuses.length; i < allStatusesLength; i++) {
         this.futures[i] = UNLOADED_FUTURE;
         this.requestedDependencies[i] = null;
      }

      this.criticalSectionExecutor = new OneTaskAtATimeExecutor(new ConcurrentLinkedQueue<>(), backgroundExecutor);
      this.criticalSectionScheduler = Schedulers.from(this.criticalSectionExecutor);
      VarHandle.fullFence();
   }

   private void createFutures() {
      ItemStatus<K, V, Ctx> targetStatus = this.getTargetStatus();

      for (int i = this.unloadedStatus.ordinal() + 1; i <= targetStatus.ordinal(); i++) {
         this.futures[i] = this.futures[i] == UNLOADED_FUTURE ? new CompletableFuture<>() : this.futures[i];
      }
   }

   public ItemStatus<K, V, Ctx> getTargetStatus() {
      synchronized (this) {
         return this.tickets.getTargetStatus();
      }
   }

   public ItemStatus<K, V, Ctx> getStatus() {
      return this.status;
   }

   public synchronized boolean isBusy() {
      this.assertOpen();
      return this.busyRefCounter.isBusy();
   }

   public ItemStatus<K, V, Ctx> changingStatusTo() {
      this.assertOpen();
      Pair<Cancellable, ItemStatus<K, V, Ctx>> pair = this.runningAction;
      return pair != null ? (ItemStatus)pair.right() : null;
   }

   public void addTicket(ItemStatus<K, V, Ctx> targetStatus, ItemTicket ticket) {
      this.assertOpen();
      Objects.requireNonNull(ticket);
      boolean needConsumption;
      synchronized (this) {
         boolean add = this.tickets.checkAdd(targetStatus, ticket);
         if (!add) {
            throw new IllegalStateException("Ticket already exists");
         }

         this.tickets.addUnchecked(targetStatus);
         this.createFutures();
         ItemStatus<K, V, Ctx> current = this.getStatus();
         ItemStatus<K, V, Ctx> projected = this.changingStatusTo();
         needConsumption = targetStatus.ordinal() <= (projected == null ? current.ordinal() : Math.min(current.ordinal(), projected.ordinal()));
      }

      if (needConsumption) {
         ticket.consumeCallback();
      }

      this.validateRequestedFutures(targetStatus);
   }

   public void removeTicket(ItemStatus<K, V, Ctx> targetStatus, ItemTicket ticket) {
      this.assertOpen();
      synchronized (this) {
         boolean remove = this.tickets.checkRemove(targetStatus, ticket);
         if (!remove) {
            throw new IllegalStateException("Ticket does not exist");
         }

         this.tickets.removeUnchecked(targetStatus);
      }
   }

   public void swapTicket(ItemStatus<K, V, Ctx> origStatus, ItemTicket orig, ItemStatus<K, V, Ctx> targetStatus, ItemTicket ticket) {
      this.assertOpen();
      boolean needConsumption;
      synchronized (this) {
         boolean add = this.tickets.checkAdd(targetStatus, ticket);
         if (!add) {
            throw new IllegalStateException("Ticket already exists");
         }

         boolean remove = this.tickets.checkRemove(origStatus, orig);
         if (!remove) {
            boolean value = this.tickets.checkRemove(targetStatus, ticket);
            Assertions.assertTrue(value);
            throw new IllegalStateException("Ticket does not exist");
         }

         this.tickets.addUnchecked(targetStatus);
         this.tickets.removeUnchecked(origStatus);
         this.createFutures();
         needConsumption = targetStatus.ordinal() <= this.getStatus().ordinal();
      }

      if (needConsumption) {
         ticket.consumeCallback();
      }

      this.validateRequestedFutures(targetStatus);
   }

   public void submitOp(CompletionStage<Void> op) {
      this.assertOpen();
      this.busyRefCounter.incrementRefCount();
      op.whenComplete((unused, throwable) -> this.busyRefCounter.decrementRefCount());
   }

   public void subscribeOp(Completable op) {
      this.assertOpen();
      this.busyRefCounter.incrementRefCount();
      op.onErrorComplete().subscribe(this.busyRefCounter::decrementRefCount);
   }

   BusyRefCounter busyRefCounter() {
      return this.busyRefCounter;
   }

   public void finishAction() {
      this.assertOpen();
      Assertions.assertTrue(this.runningAction != null, "No action is present when trying to finish an action");
      this.runningAction = null;
   }

   public void submitAction(Cancellable cancellation, ItemStatus<K, V, Ctx> status) {
      this.assertOpen();
      Assertions.assertTrue(this.runningAction == null, "Only one action can happen at a time");
      this.runningAction = Pair.of(cancellation, status);
   }

   public void tryCancelAction() {
      this.assertOpen();
      Pair<Cancellable, ItemStatus<K, V, Ctx>> signaller = this.runningAction;
      if (signaller != null) {
         ((Cancellable)signaller.left()).cancel();
      }
   }

   public CompletableFuture<Void> getOpFuture() {
      this.assertOpen();
      if (!this.busyRefCounter.isBusy()) {
         return COMPLETED_VOID_FUTURE;
      }

      CompletableFuture<Void> future = new CompletableFuture<>();
      this.busyRefCounter.addListener(() -> future.complete(null));
      return future;
   }

   public void submitOpListener(Runnable runnable) {
      this.assertOpen();
      this.busyRefCounter.addListener(runnable);
   }

   public void consolidateMarkDirty(StatusAdvancingScheduler<K, V, Ctx, UserData> scheduler) {
      this.assertOpen();
      this.busyRefCounter.addListenerOnce(() -> this.markDirty(scheduler));
   }

   public Executor getCriticalSectionExecutor() {
      this.assertOpen();
      return this.criticalSectionExecutor;
   }

   public Scheduler getCriticalSectionScheduler() {
      this.assertOpen();
      return this.criticalSectionScheduler;
   }

   public void executeCriticalSectionAndBusy(Runnable command) {
      this.assertOpen();
      this.busyRefCounter().incrementRefCount();
      this.getCriticalSectionExecutor().execute(() -> {
         try {
            command.run();
         } finally {
            this.busyRefCounter().decrementRefCount();
         }
      });
   }

   public void markDirty(StatusAdvancingScheduler<K, V, Ctx, UserData> scheduler) {
      this.assertOpen();
      this.markDirty0(scheduler);
   }

   public boolean tryMarkDirty(StatusAdvancingScheduler<K, V, Ctx, UserData> scheduler) {
      if (!this.isOpen()) {
         return false;
      }

      this.markDirty0(scheduler);
      return true;
   }

   private void markDirty0(StatusAdvancingScheduler<K, V, Ctx, UserData> scheduler) {
      if (SCHEDULED_DIRTY_UPDATER.compareAndSet(this, 0, 1)) {
         this.criticalSectionExecutor.execute(() -> {
            SCHEDULED_DIRTY_UPDATER.set(this, 0);
            scheduler.tickHolder0(this);
         });
      }
   }

   public boolean setStatus(ItemStatus<K, V, Ctx> status, boolean isCancellation) {
      this.assertOpen();
      ItemTicket[] ticketsToFire = null;
      CompletableFuture<Void> futureToFire = null;
      synchronized (this) {
         ItemStatus<K, V, Ctx> prevStatus = this.getStatus();
         Assertions.assertTrue(status != prevStatus, "duplicate setStatus call");
         int compare = Integer.compare(status.ordinal(), prevStatus.ordinal());
         if (compare < 0) {
            Assertions.assertTrue(prevStatus.getPrev() == status, "Invalid status downgrade");
            this.status = status;
            ItemStatus<K, V, Ctx> targetStatus = this.getTargetStatus();

            for (int i = prevStatus.ordinal(); i < this.futures.length; i++) {
               if (i > targetStatus.ordinal()) {
                  this.futures[i].completeExceptionally(UNLOADED_EXCEPTION);
                  this.futures[i] = UNLOADED_FUTURE;
               } else {
                  this.futures[i] = this.futures[i].isDone() ? new CompletableFuture<>() : this.futures[i];
               }
            }
         } else if (compare > 0) {
            Assertions.assertTrue(prevStatus.getNext() == status, "Invalid status upgrade");
            this.status = status;
            CompletableFuture<Void> future = this.futures[status.ordinal()];
            if (!isCancellation) {
               Assertions.assertTrue(future != UNLOADED_FUTURE);
               Assertions.assertTrue(!future.isDone());
            }

            futureToFire = future;
            ticketsToFire = this.tickets.getTicketsForStatusArrayCopy(status);
         }
      }

      if (ticketsToFire != null) {
         for (ItemTicket ticket : ticketsToFire) {
            ticket.consumeCallback();
         }
      }

      if (futureToFire != null) {
         futureToFire.complete(null);
      }

      return true;
   }

   void finishAndFireTicketsUnsafe(ItemStatus<K, V, Ctx> status) {
      ItemTicket[] ticketsToFire;
      synchronized (this) {
         this.finishAction();
         ticketsToFire = this.tickets.getTicketsForStatusArrayCopy(status);
      }

      if (ticketsToFire != null) {
         for (ItemTicket ticket : ticketsToFire) {
            ticket.consumeCallback();
         }
      }
   }

   void flushUnloadedStatus(ItemStatus<K, V, Ctx> currentStatus) {
      ArrayList<CompletableFuture<Void>> futuresToFire = null;
      if (currentStatus.getNext() != null) {
         synchronized (this) {
            ItemStatus<K, V, Ctx> targetStatus = this.getTargetStatus();
            if (targetStatus.getNext() == null) {
               return;
            }

            for (int i = Math.max(currentStatus.ordinal(), targetStatus.ordinal()) + 1; i < this.futures.length; i++) {
               if (futuresToFire == null) {
                  futuresToFire = new ArrayList<>();
               }

               CompletableFuture<Void> oldFuture = this.futures[i];
               futuresToFire.add(oldFuture);
               this.futures[i] = UNLOADED_FUTURE;
            }
         }

         if (futuresToFire != null) {
            int i = 0;

            for (int finalFuturesToFireSize = futuresToFire.size(); i < finalFuturesToFireSize; i++) {
               CompletableFuture<Void> future = futuresToFire.get(i);
               future.completeExceptionally(UNLOADED_EXCEPTION);
            }
         }
      }
   }

   void validateCompletedFutures(ItemStatus<K, V, Ctx> current) {
      synchronized (this) {
         for (int i = this.unloadedStatus.ordinal() + 1; i <= current.ordinal(); i++) {
            CompletableFuture<Void> future = this.futures[i];
            Assertions.assertTrue(future != UNLOADED_FUTURE, "Future for loaded status cannot be UNLOADED_FUTURE");
            Assertions.assertTrue(future.isDone(), "Future for loaded status must be completed");
         }
      }
   }

   void validateAllFutures() {
      synchronized (this) {
         for (int i = this.unloadedStatus.ordinal() + 1; i < this.futures.length; i++) {
            CompletableFuture<Void> future = this.futures[i];
            if (i <= this.getStatus().ordinal()) {
               Assertions.assertTrue(future.isDone(), "Future for loaded status must be completed");
            }

            if (i <= this.getTargetStatus().ordinal()) {
               Assertions.assertTrue(future != UNLOADED_FUTURE, "Future for requested status cannot be UNLOADED_FUTURE");
            } else {
               Assertions.assertTrue(future == UNLOADED_FUTURE, "Future for non-requested status must be UNLOADED_FUTURE");
            }
         }
      }
   }

   void validateRequestedFutures(ItemStatus<K, V, Ctx> current) {
      synchronized (this) {
         for (int i = this.unloadedStatus.ordinal() + 1; i <= current.ordinal(); i++) {
            CompletableFuture<Void> future = this.futures[i];
            Assertions.assertTrue(future != UNLOADED_FUTURE, "Future for requested status cannot be UNLOADED_FUTURE");
         }
      }
   }

   public synchronized void setDependencies(ItemStatus<K, V, Ctx> status, KeyStatusPair<K, V, Ctx>[] dependencies) {
      this.assertOpen();
      int ordinal = status.ordinal();
      if (dependencies != null) {
         Assertions.assertTrue(this.requestedDependencies[ordinal] == null, "Duplicate setDependencies call");
         this.requestedDependencies[ordinal] = dependencies;
      } else {
         Assertions.assertTrue(this.requestedDependencies[ordinal] != null, "Duplicate setDependencies call");
         this.requestedDependencies[ordinal] = null;
      }
   }

   public synchronized KeyStatusPair<K, V, Ctx>[] getDependencies(ItemStatus<K, V, Ctx> status) {
      this.assertOpen();
      return this.requestedDependencies[status.ordinal()];
   }

   public K getKey() {
      return this.key;
   }

   public CompletableFuture<Void> getFutureForStatus(ItemStatus<K, V, Ctx> status) {
      synchronized (this) {
         return this.futures[status.ordinal()].thenApply(Function.identity());
      }
   }

   public CompletableFuture<Void> getFutureForStatus0(ItemStatus<K, V, Ctx> status) {
      synchronized (this) {
         return this.futures[status.ordinal()];
      }
   }

   public AtomicReference<V> getItem() {
      return this.item;
   }

   public AtomicReference<UserData> getUserData() {
      return this.userData;
   }

   public int getFlags() {
      return this.flags.get();
   }

   public void setFlag(int flag) {
      this.assertOpen();
      this.flags.getAndUpdate(operand -> operand | flag);
   }

   public void clearFlag(int flag) {
      this.assertOpen();
      Assertions.assertTrue((flag & 1) == 0, "Cannot clear FLAG_REMOVED");
      this.flags.getAndUpdate(operand -> operand & ~flag);
   }

   void release() {
      this.assertOpen();
      synchronized (this) {
         this.tickets.assertEmpty();
      }

      this.setFlag(1);
   }

   public void addDependencyTicket(StatusAdvancingScheduler<K, V, Ctx, ?> scheduler, K key, ItemStatus<K, V, Ctx> status, ItemTicket ticket) {
      synchronized (this.dependencyRefCnts) {
         byte[] refCnt = (byte[])this.dependencyRefCnts.computeIfAbsent(key, this.depRefCntCreate);
         int ordinal = status.ordinal();
         if (refCnt[ordinal] == -1) {
            refCnt[ordinal] = 0;
            scheduler.addTicket0(key, status, ticket);
         } else {
            ticket.consumeCallback();
         }

         refCnt[ordinal]++;
      }
   }

   public void removeDependencyTicket(K key, ItemStatus<K, V, Ctx> status) {
      synchronized (this.dependencyRefCnts) {
         byte[] refCnt = (byte[])this.dependencyRefCnts.get(key);
         Assertions.assertTrue(refCnt != null);
         assert refCnt != null;
         int var10001 = status.ordinal();
         refCnt[var10001]--;
         byte old = refCnt[var10001];
         Assertions.assertTrue(old > 0);
         if (old == 1) {
            this.dependencyDirty = true;
         }
      }
   }

   public boolean isDependencyDirty() {
      synchronized (this.dependencyRefCnts) {
         return this.dependencyDirty;
      }
   }

   public boolean holdsDependency() {
      synchronized (this.dependencyRefCnts) {
         ObjectBidirectionalIterator<Entry<K, byte[]>> iterator = this.dependencyRefCnts.object2ReferenceEntrySet().fastIterator();

         while (iterator.hasNext()) {
            Entry<K, byte[]> entry = (Entry<K, byte[]>)iterator.next();
            byte[] refCnt = (byte[])entry.getValue();

            for (byte i : refCnt) {
               if (i != -1) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public void scheduleFlushDependencyCache(StatusAdvancingScheduler<K, V, Ctx, ?> scheduler) {
      this.executeCriticalSectionAndBusy(() -> this.flushDependencyCache0(scheduler));
   }

   public void flushDependencyCache0(StatusAdvancingScheduler<K, V, Ctx, ?> scheduler) {
      synchronized (this.dependencyRefCnts) {
         if (this.dependencyDirty) {
            ObjectBidirectionalIterator<Entry<K, byte[]>> iterator = this.dependencyRefCnts.object2ReferenceEntrySet().fastIterator();

            while (iterator.hasNext()) {
               Entry<K, byte[]> entry = (Entry<K, byte[]>)iterator.next();
               K key = (K)entry.getKey();
               byte[] refCnt = (byte[])entry.getValue();
               boolean isEmpty = true;
               int ordinal = 0;

               for (int refCntLength = refCnt.length; ordinal < refCntLength; ordinal++) {
                  if (refCnt[ordinal] == 0) {
                     scheduler.removeTicket(key, ItemTicket.TicketType.DEPENDENCY, this.getKey(), this.unloadedStatus.getAllStatuses()[ordinal]);
                     refCnt[ordinal] = -1;
                  }

                  if (refCnt[ordinal] != -1) {
                     isEmpty = false;
                  }
               }

               if (isEmpty) {
                  iterator.remove();
               }
            }

            this.dependencyDirty = false;
         }
      }
   }

   private void assertOpen() {
      Assertions.assertTrue(this.isOpen());
   }

   public boolean isOpen() {
      return (this.getFlags() & 1) == 0;
   }

   private static class DependencyInfo {
      private final int[] refCnt;

      private DependencyInfo(int statuses) {
         this.refCnt = new int[statuses];
         Arrays.fill(this.refCnt, -1);
      }
   }
}
