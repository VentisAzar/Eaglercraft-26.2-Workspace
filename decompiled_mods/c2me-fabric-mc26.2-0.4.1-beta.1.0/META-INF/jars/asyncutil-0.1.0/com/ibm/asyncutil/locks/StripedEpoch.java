package com.ibm.asyncutil.locks;

import com.ibm.asyncutil.util.StageSupport;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLongFieldUpdater;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;

final class StripedEpoch implements AsyncEpoch, AsyncEpoch.EpochToken {
   private static final long TERMINATED = 1L;
   private static final int NCPU = Runtime.getRuntime().availableProcessors();
   private static final StripedEpoch.EpochCell[] DEAD_CELLS = new StripedEpoch.EpochCell[0];
   private static final AtomicLongFieldUpdater<StripedEpoch> baseUpdater = AtomicLongFieldUpdater.newUpdater(StripedEpoch.class, "baseEntrants");
   private static final AtomicReferenceFieldUpdater<StripedEpoch, StripedEpoch.EpochCell[]> cellArrayUpdater = AtomicReferenceFieldUpdater.newUpdater(
      StripedEpoch.class, StripedEpoch.EpochCell[].class, "cells"
   );
   private volatile long baseEntrants;
   private volatile StripedEpoch.EpochCell[] cells;
   private final StripedEpoch.CountdownFuture terminateFuture = new StripedEpoch.CountdownFuture();
   private static final AtomicLongFieldUpdater<StripedEpoch.Value> cellUpdater = AtomicLongFieldUpdater.newUpdater(StripedEpoch.Value.class, "entrants");
   private static ThreadLocal<int[]> probe = ThreadLocal.withInitial(() -> {
      int next = ThreadLocalRandom.current().nextInt();
      return new int[]{next == 0 ? 1 : next};
   });

   @Override
   public Optional<AsyncEpoch.EpochToken> enter() {
      StripedEpoch.EpochCell[] localCells = this.cells;
      if (localCells == null) {
         StripedEpoch.UpdateResult er = tryUpdate(baseUpdater, this, 2);
         if (er == StripedEpoch.UpdateResult.SUCCESS) {
            return Optional.of(this);
         }

         if (er == StripedEpoch.UpdateResult.CLOSED) {
            return Optional.empty();
         }

         localCells = this.growCells(null);
      }

      assert localCells != null;
      return this.enterContended(localCells);
   }

   private Optional<AsyncEpoch.EpochToken> enterContended(StripedEpoch.EpochCell[] localCells) {
      int threadIndex = getProbe();

      while (localCells != DEAD_CELLS) {
         StripedEpoch.EpochCell myCell = localCells[threadIndex & localCells.length - 1];
         StripedEpoch.UpdateResult er = tryUpdate(cellUpdater, myCell, 2);
         if (er == StripedEpoch.UpdateResult.SUCCESS) {
            return Optional.of(this);
         }

         if (er == StripedEpoch.UpdateResult.CLOSED) {
            return Optional.empty();
         }

         if (er == StripedEpoch.UpdateResult.CONFLICT) {
            if (localCells.length < NCPU) {
               localCells = this.growCells(localCells);
            } else {
               threadIndex = advanceProbe(threadIndex);
            }
         }
      }

      return Optional.empty();
   }

   @Override
   public void close() {
      StripedEpoch.EpochCell[] localCells = this.cells;
      if (localCells == null) {
         StripedEpoch.UpdateResult er = tryUpdate(baseUpdater, this, -2);
         if (er == StripedEpoch.UpdateResult.SUCCESS) {
            return;
         }

         if (er == StripedEpoch.UpdateResult.CLOSED) {
            this.terminateFuture.countdown();
            return;
         }

         localCells = this.growCells(null);
      }

      assert localCells != null;
      this.departContended(localCells);
   }

   private void departContended(StripedEpoch.EpochCell[] localCells) {
      int threadIndex = getProbe();

      while (localCells != DEAD_CELLS) {
         StripedEpoch.EpochCell myCell = localCells[threadIndex & localCells.length - 1];
         StripedEpoch.UpdateResult er = tryUpdate(cellUpdater, myCell, -2);
         if (er != StripedEpoch.UpdateResult.CONFLICT) {
            if (er == StripedEpoch.UpdateResult.CLOSED) {
               this.terminateFuture.countdown();
            }

            return;
         }

         if (localCells.length < NCPU) {
            localCells = this.growCells(localCells);
         } else {
            threadIndex = advanceProbe(threadIndex);
         }
      }

      this.terminateFuture.countdown();
   }

   private StripedEpoch.EpochCell[] growCells(StripedEpoch.EpochCell[] old) {
      StripedEpoch.EpochCell[] newCells;
      if (old == null) {
         newCells = new StripedEpoch.EpochCell[]{new StripedEpoch.EpochCell(), new StripedEpoch.EpochCell()};
      } else {
         newCells = new StripedEpoch.EpochCell[old.length << 1];
         System.arraycopy(old, 0, newCells, 0, old.length);

         for (int i = old.length; i < newCells.length; i++) {
            newCells[i] = new StripedEpoch.EpochCell();
         }
      }

      return cellArrayUpdater.compareAndSet(this, old, newCells) ? newCells : this.cells;
   }

   @Override
   public CompletionStage<Boolean> terminate() {
      StripedEpoch.EpochCell[] localCells = cellArrayUpdater.getAndSet(this, DEAD_CELLS);
      if (localCells == DEAD_CELLS) {
         return this.terminateFuture.thenApply(ig -> false);
      }

      long entrantCount = terminateCounter(baseUpdater, this);
      if (localCells != null) {
         for (int i = 0; i < localCells.length; i++) {
            entrantCount += terminateCounter(cellUpdater, localCells[i]);
         }
      }

      this.terminateFuture.initialize(entrantCount);
      return this.terminateFuture;
   }

   @Override
   public boolean isTerminated() {
      long localBase = this.baseEntrants;
      if ((localBase & 1L) == 0L) {
         return false;
      }

      StripedEpoch.EpochCell[] localCells = this.cells;
      if (localCells != null) {
         for (StripedEpoch.EpochCell cell : localCells) {
            long entrants = cell.entrants;
            if ((entrants & 1L) == 0L) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public CompletionStage<Void> awaitCompletion() {
      return StageSupport.voided(this.terminateFuture);
   }

   private static <T> StripedEpoch.UpdateResult tryUpdate(AtomicLongFieldUpdater<T> updater, T obj, int delta) {
      assert (delta & 1L) == 0L : "increment/decrement shouldn't set terminate bit";
      long curr = updater.get(obj);
      if ((curr & 1L) != 0L) {
         return StripedEpoch.UpdateResult.CLOSED;
      } else {
         long newVal = curr + delta;
         if ((newVal & 1L) != 0L) {
            throw new IllegalStateException("excessively used epoch");
         } else {
            return updater.compareAndSet(obj, curr, curr + delta) ? StripedEpoch.UpdateResult.SUCCESS : StripedEpoch.UpdateResult.CONFLICT;
         }
      }
   }

   private static <T> long terminateCounter(AtomicLongFieldUpdater<T> updater, T obj) {
      long oldVal = updater.getAndAdd(obj, 1L);
      if ((oldVal & 1L) != 0L) {
         throw new IllegalStateException("counter already terminated (should be impossible)");
      } else {
         return decode(oldVal);
      }
   }

   private static long decode(long count) {
      return count >> 1;
   }

   private static int getProbe() {
      return probe.get()[0];
   }

   private static int advanceProbe(int h) {
      h ^= h << 13;
      h ^= h >>> 17;
      h ^= h << 5;
      probe.get()[0] = h;
      return h;
   }

   private static class CountdownFuture extends CompletableFuture<Boolean> {
      volatile long count;
      static final AtomicLongFieldUpdater<StripedEpoch.CountdownFuture> countUpdater = AtomicLongFieldUpdater.newUpdater(
         StripedEpoch.CountdownFuture.class, "count"
      );

      private CountdownFuture() {
      }

      void initialize(long n) {
         if (n < 0L) {
            throw new IllegalStateException("entrants can't be negative");
         }

         if (this.count > 0L) {
            throw new IllegalStateException("CountdownFuture initialized twice");
         }

         long updated = countUpdater.addAndGet(this, n);
         if (updated < 0L) {
            throw new IllegalStateException("Excessively closed epoch");
         }

         if (updated == 0L) {
            boolean completed = this.complete(true);
            assert completed;
         }
      }

      void countdown() {
         long curr = countUpdater.decrementAndGet(this);
         if (curr == 0L) {
            boolean completed = this.complete(true);
            assert completed;
         }
      }
   }

   private static class EpochCell extends StripedEpoch.RightPad {
      private EpochCell() {
      }
   }

   private static class LeftPad {
      protected volatile long l0;
      protected volatile long l1;
      protected volatile long l2;
      protected volatile long l3;
      protected volatile long l4;
      protected volatile long l5;
      protected volatile long l6;
      protected volatile long l7;
      protected volatile long l8;
      protected volatile long l9;
      protected volatile long l10;
      protected volatile long l11;
      protected volatile long l12;
      protected volatile long l13;
      protected volatile long l14;
      protected volatile long l15;

      private LeftPad() {
      }
   }

   private static class RightPad extends StripedEpoch.Value {
      protected volatile long r0;
      protected volatile long r1;
      protected volatile long r2;
      protected volatile long r3;
      protected volatile long r4;
      protected volatile long r5;
      protected volatile long r6;
      protected volatile long r7;
      protected volatile long r8;
      protected volatile long r9;
      protected volatile long r10;
      protected volatile long r11;
      protected volatile long r12;
      protected volatile long r13;
      protected volatile long r14;
      protected volatile long r15;

      private RightPad() {
      }
   }

   enum UpdateResult {
      SUCCESS,
      CONFLICT,
      CLOSED;
   }

   private static class Value extends StripedEpoch.LeftPad {
      protected volatile long entrants;

      private Value() {
      }
   }
}
