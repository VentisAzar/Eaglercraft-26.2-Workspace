package com.ishland.c2me.base.common.scheduler;

import com.ishland.c2me.base.common.GlobalExecutors;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.StampedLock;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.world.level.ChunkPos;

public class SchedulingManager {
   private static final AtomicInteger COUNTER = new AtomicInteger(0);
   public static final int MAX_LEVEL = ChunkLevel.MAX_LEVEL + 1;
   private final ConcurrentMap<Long, SchedulingManager.FreeableTaskList> pos2Tasks = new ConcurrentHashMap<>();
   private final Long2IntOpenHashMap prioritiesFromLevel = new Long2IntOpenHashMap() {
      protected void rehash(int newN) {
         if (this.n < newN) {
            super.rehash(newN);
         }
      }
   };
   private final StampedLock prioritiesLock = new StampedLock();
   private final int id = COUNTER.getAndIncrement();
   private volatile ChunkPos currentSyncLoad = null;
   private boolean consolidatingLevelUpdates = false;
   private Queue<Runnable> consolidatedLevelUpdates = new ArrayDeque<>();
   private final Executor executor;

   public SchedulingManager(Executor executor) {
      this.prioritiesFromLevel.defaultReturnValue(MAX_LEVEL);
      this.executor = executor;
   }

   public void enqueue(AbstractPosAwarePrioritizedTask task) {
      while (true) {
         long pos = task.getPos();
         SchedulingManager.FreeableTaskList locks = this.pos2Tasks.computeIfAbsent(pos, unused -> new SchedulingManager.FreeableTaskList());
         synchronized (locks) {
            if (locks.freed) {
               continue;
            }

            locks.add(task);
         }

         int priority = this.getPriority(pos);
         task.addPostExec(() -> {
            SchedulingManager.FreeableTaskList tasks = this.pos2Tasks.get(task.getPos());
            if (tasks != null) {
               synchronized (tasks) {
                  if (tasks.freed) {
                     return;
                  }

                  tasks.remove(task);
                  if (tasks.isEmpty()) {
                     tasks.freed = true;
                  }
               }

               if (tasks.freed) {
                  this.pos2Tasks.remove(task.getPos());
               }
            }
         });
         GlobalExecutors.prioritizedScheduler.schedule(task, priority);
         return;
      }
   }

   public void enqueue(long pos, Runnable command) {
      this.enqueue(new WrappingTask(pos, command));
   }

   public Executor positionedExecutor(long pos) {
      return command -> this.enqueue(pos, command);
   }

   public void updatePriorityFromLevel(long pos, int level) {
      this.executor.execute(() -> this.updatePriorityFromLevel0(pos, level));
   }

   private void updatePriorityFromLevel0(long pos, int level) {
      if (this.getPriorityFromMap(pos) != level) {
         long stamp = this.prioritiesLock.writeLock();

         try {
            if (level < MAX_LEVEL) {
               this.prioritiesFromLevel.put(pos, level);
            } else {
               this.prioritiesFromLevel.remove(pos);
            }
         } finally {
            this.prioritiesLock.unlockWrite(stamp);
         }

         this.updatePriorityInternal(pos);
      }
   }

   public void updatePriorityFromLevelOnMain(long pos, int level) {
      if (this.consolidatingLevelUpdates) {
         this.consolidatedLevelUpdates.add(() -> this.updatePriorityFromLevel0(pos, level));
      } else {
         this.updatePriorityFromLevel(pos, level);
      }
   }

   public void setConsolidatingLevelUpdates(boolean value) {
      this.consolidatingLevelUpdates = value;
      if (!value && !this.consolidatedLevelUpdates.isEmpty()) {
         Queue<Runnable> runnables = this.consolidatedLevelUpdates;
         this.consolidatedLevelUpdates = new ArrayDeque<>();
         this.executor.execute(() -> {
            for (Runnable runnable : runnables) {
               try {
                  runnable.run();
               } catch (Throwable t) {
                  t.printStackTrace();
               }
            }
         });
      }
   }

   private void updatePriorityInternal(long pos) {
      int priority = this.getPriority(pos);
      SchedulingManager.FreeableTaskList locks = this.pos2Tasks.get(pos);
      if (locks != null) {
         synchronized (locks) {
            if (locks.freed) {
               return;
            }

            ObjectIterator var6 = locks.iterator();

            while (var6.hasNext()) {
               AbstractPosAwarePrioritizedTask lock = (AbstractPosAwarePrioritizedTask)var6.next();
               GlobalExecutors.prioritizedScheduler.changePriority(lock, priority);
            }
         }
      }
   }

   private int getPriority(long pos) {
      int fromLevel = this.getPriorityFromMap(pos);
      ChunkPos currentSyncLoad1 = this.currentSyncLoad;
      int fromSyncLoad;
      if (currentSyncLoad1 != null) {
         int chebyshevDistance = chebyshev(ChunkPos.unpack(pos), currentSyncLoad1);
         if (chebyshevDistance <= 8) {
            fromSyncLoad = chebyshevDistance;
         } else {
            fromSyncLoad = MAX_LEVEL;
         }
      } else {
         fromSyncLoad = MAX_LEVEL;
      }

      return Math.min(fromLevel, fromSyncLoad);
   }

   private int getPriorityFromMap(long pos) {
      int fromLevel = MAX_LEVEL;
      long stamp = this.prioritiesLock.tryOptimisticRead();

      try {
         fromLevel = this.prioritiesFromLevel.get(pos);
      } catch (Throwable var11) {
      }

      if (!this.prioritiesLock.validate(stamp)) {
         stamp = this.prioritiesLock.readLock();

         try {
            fromLevel = this.prioritiesFromLevel.get(pos);
         } finally {
            this.prioritiesLock.unlockRead(stamp);
         }
      }

      return fromLevel;
   }

   public void setCurrentSyncLoad(ChunkPos pos) {
      this.executor.execute(() -> {
         if (this.currentSyncLoad != null) {
            ChunkPos lastSyncLoad = this.currentSyncLoad;
            this.currentSyncLoad = null;
            this.updateSyncLoadInternal(lastSyncLoad);
         }

         if (pos != null) {
            this.currentSyncLoad = pos;
            this.updateSyncLoadInternal(pos);
         }
      });
   }

   public int getId() {
      return this.id;
   }

   private void updateSyncLoadInternal(ChunkPos pos) {
      long startTime = System.nanoTime();

      for (int xOff = -8; xOff <= 8; xOff++) {
         for (int zOff = -8; zOff <= 8; zOff++) {
            this.updatePriorityInternal(ChunkPos.pack(pos.x() + xOff, pos.z() + zOff));
         }
      }

      long endTime = System.nanoTime();
   }

   private static int chebyshev(ChunkPos a, ChunkPos b) {
      return Math.max(Math.abs(a.x() - b.x()), Math.abs(a.z() - b.z()));
   }

   private static int chebyshev(long a, long b) {
      return Math.max(Math.abs(ChunkPos.getX(a) - ChunkPos.getX(b)), Math.abs(ChunkPos.getZ(a) - ChunkPos.getZ(b)));
   }

   private static class FreeableTaskList extends ObjectArraySet<AbstractPosAwarePrioritizedTask> {
      private boolean freed = false;

      public boolean equals(Object o) {
         return this == o;
      }

      public int hashCode() {
         return System.identityHashCode(this);
      }
   }
}
