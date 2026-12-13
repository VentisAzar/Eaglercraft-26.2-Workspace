package com.ishland.c2me.threading.lighting.mixin.scalablelux;

import com.ishland.c2me.base.common.GlobalExecutors;
import com.ishland.c2me.base.common.scheduler.LockTokenImpl;
import com.ishland.c2me.base.common.scheduler.SimplePrioritizedTask;
import com.ishland.c2me.base.common.scheduler.LockTokenImpl.Usage;
import com.ishland.flowsched.executor.LockToken;
import java.util.ArrayList;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "ca/spottedleaf/starlight/common/thread/SchedulingUtil")
public class MixinSchedulingUtil {
   @Overwrite(remap = false)
   public static void scheduleTask(int ownerTag, Runnable task, int x, int z, int radius) {
      ArrayList<LockToken> lockTokens = new ArrayList<>((radius * 2 + 1) * (radius * 2 + 1));

      for (int i = -radius; i <= radius; i++) {
         for (int j = -radius; j <= radius; j++) {
            lockTokens.add(new LockTokenImpl(ownerTag, ChunkPos.pack(x + i, z + j), Usage.LIGHTING));
         }
      }

      SimplePrioritizedTask simpleTask = new SimplePrioritizedTask(task, lockTokens.toArray(LockToken[]::new));
      GlobalExecutors.prioritizedScheduler.schedule(simpleTask, 17);
   }

   @Overwrite(remap = false)
   public static boolean isExternallyManaged() {
      return true;
   }
}
