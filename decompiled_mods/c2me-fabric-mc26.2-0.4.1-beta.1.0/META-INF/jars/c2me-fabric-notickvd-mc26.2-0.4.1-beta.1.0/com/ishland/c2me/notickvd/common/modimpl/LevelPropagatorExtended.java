package com.ishland.c2me.notickvd.common.modimpl;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.function.LongPredicate;
import net.minecraft.util.Mth;
import net.minecraft.world.level.lighting.LeveledPriorityQueue;

public abstract class LevelPropagatorExtended {
   public static final long MARKER = Long.MAX_VALUE;
   public static final int MAX_LEVEL = 1073741823;
   protected final int levelCount;
   private final LeveledPriorityQueue pendingUpdateQueue;
   private final Long2IntMap pendingUpdates;
   private volatile boolean hasPendingUpdates;

   protected LevelPropagatorExtended(int levelCount, int expectedLevelSize, int expectedTotalSize) {
      if (levelCount >= 1073741822) {
         throw new IllegalArgumentException("Level count must be < %d.".formatted(1073741822));
      }

      this.levelCount = levelCount;
      this.pendingUpdateQueue = new LeveledPriorityQueue(levelCount, expectedLevelSize);
      this.pendingUpdates = new Long2IntOpenHashMap(expectedTotalSize, 0.5F) {
         protected void rehash(int newN) {
            if (newN > expectedTotalSize) {
               super.rehash(newN);
            }
         }
      };
      this.pendingUpdates.defaultReturnValue(-1);
   }

   protected void removePendingUpdate(long id) {
      int i = this.pendingUpdates.remove(id) & 1073741823;
      if (i != 1073741823) {
         int j = this.getLevel(id);
         int k = this.calculateLevel(j, i);
         this.pendingUpdateQueue.dequeue(id, k, this.levelCount);
         this.hasPendingUpdates = !this.pendingUpdateQueue.isEmpty();
      }
   }

   public void removePendingUpdateIf(LongPredicate predicate) {
      LongList longList = new LongArrayList();
      this.pendingUpdates.keySet().forEach(l -> {
         if (predicate.test(l)) {
            longList.add(l);
         }
      });
      longList.forEach(this::removePendingUpdate);
   }

   private int calculateLevel(int a, int b) {
      return Math.min(Math.min(a, b), this.levelCount - 1);
   }

   protected void resetLevel(long id) {
      this.updateLevel(id, id, this.levelCount - 1, false);
   }

   protected void updateLevel(long sourceId, long id, int level, boolean decrease) {
      this.updateLevel(sourceId, id, level, this.getLevel(id), this.pendingUpdates.get(id) & 1073741823, decrease);
      this.hasPendingUpdates = !this.pendingUpdateQueue.isEmpty();
   }

   private void updateLevel(long sourceId, long id, int level, int currentLevel, int i, boolean decrease) {
      if (!this.isMarker(id)) {
         level = Mth.clamp(level, 0, this.levelCount - 1);
         currentLevel = Mth.clamp(currentLevel, 0, this.levelCount - 1);
         boolean bl = i == 1073741823;
         if (bl) {
            i = currentLevel;
         }

         int j;
         if (decrease) {
            j = Math.min(i, level);
         } else {
            j = Mth.clamp(this.recalculateLevel(id, sourceId, level), 0, this.levelCount - 1);
         }

         int k = this.calculateLevel(currentLevel, i);
         if (currentLevel != j) {
            int l = this.calculateLevel(currentLevel, j);
            if (k != l && !bl) {
               this.pendingUpdateQueue.dequeue(id, k, l);
            }

            this.pendingUpdateQueue.enqueue(id, l);
            this.pendingUpdates.put(id, j);
         } else if (!bl) {
            this.pendingUpdateQueue.dequeue(id, k, this.levelCount);
            this.pendingUpdates.remove(id);
         }
      }
   }

   protected final void propagateLevel(long sourceId, long targetId, int level, boolean decrease) {
      int i = this.pendingUpdates.get(targetId) & 1073741823;
      int j = Mth.clamp(this.getPropagatedLevel(sourceId, targetId, level), 0, this.levelCount - 1);
      if (decrease) {
         this.updateLevel(sourceId, targetId, j, this.getLevel(targetId), i, decrease);
      } else {
         boolean bl = i == 1073741823;
         int k;
         if (bl) {
            k = Mth.clamp(this.getLevel(targetId), 0, this.levelCount - 1);
         } else {
            k = i;
         }

         if (j == k) {
            this.updateLevel(sourceId, targetId, this.levelCount - 1, bl ? k : this.getLevel(targetId), i, decrease);
         }
      }
   }

   protected final boolean hasPendingUpdates() {
      return this.hasPendingUpdates;
   }

   protected final int applyPendingUpdates(int maxSteps) {
      if (this.pendingUpdateQueue.isEmpty()) {
         return maxSteps;
      }

      while (!this.pendingUpdateQueue.isEmpty() && maxSteps > 0) {
         maxSteps--;
         long l = this.pendingUpdateQueue.removeFirstLong();
         int i = Mth.clamp(this.getLevel(l), 0, this.levelCount - 1);
         int j = this.pendingUpdates.remove(l) & 1073741823;
         if (j < i) {
            this.setLevel(l, j);
            this.propagateLevel(l, j, true);
         } else if (j > i) {
            this.setLevel(l, this.levelCount - 1);
            if (j != this.levelCount - 1) {
               this.pendingUpdateQueue.enqueue(l, this.calculateLevel(this.levelCount - 1, j));
               this.pendingUpdates.put(l, j);
            }

            this.propagateLevel(l, i, false);
         }
      }

      this.hasPendingUpdates = !this.pendingUpdateQueue.isEmpty();
      return maxSteps;
   }

   public int getPendingUpdateCount() {
      return this.pendingUpdates.size();
   }

   protected boolean isMarker(long id) {
      return id == Long.MAX_VALUE;
   }

   protected abstract int recalculateLevel(long var1, long var3, int var5);

   protected abstract void propagateLevel(long var1, int var3, boolean var4);

   protected abstract int getLevel(long var1);

   protected abstract void setLevel(long var1, int var3);

   protected abstract int getPropagatedLevel(long var1, long var3, int var5);
}
