package com.ishland.c2me.rewrites.chunk_serializer.common.utils;

import com.ishland.c2me.base.mixin.access.IChunkTickScheduler;
import it.unimi.dsi.fastutil.longs.Long2ReferenceAVLTreeMap;
import java.lang.reflect.Field;
import java.util.Collection;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.ScheduledTick;

public class LithiumUtil {
   static final Field chunkTickScheduler$TickQueuesByTimeAndPriority;
   public static final boolean IS_LITHIUM_TICK_QUEUE_ACTIVE;

   public static <T> Collection<Collection<ScheduledTick<T>>> getTickQueueCollection(IChunkTickScheduler<T> accessor) {
      try {
         Long2ReferenceAVLTreeMap<Collection<ScheduledTick<T>>> tickQueuesByTimeAndPriority = (Long2ReferenceAVLTreeMap<Collection<ScheduledTick<T>>>)chunkTickScheduler$TickQueuesByTimeAndPriority.get(
            accessor
         );
         return tickQueuesByTimeAndPriority.values();
      } catch (IllegalAccessException e) {
         throw new RuntimeException(e);
      }
   }

   static {
      Class<?> chunkTickSchedulerClass = LevelChunkTicks.class;
      Field tickQueuesByTimeAndPriority = null;

      try {
         tickQueuesByTimeAndPriority = chunkTickSchedulerClass.getDeclaredField("tickQueuesByTimeAndPriority");
         tickQueuesByTimeAndPriority.setAccessible(true);
      } catch (NoSuchFieldException var3) {
      }

      chunkTickScheduler$TickQueuesByTimeAndPriority = tickQueuesByTimeAndPriority;
      IS_LITHIUM_TICK_QUEUE_ACTIVE = chunkTickScheduler$TickQueuesByTimeAndPriority != null;
   }
}
