package com.ishland.c2me.opts.scheduling.mixin.mid_tick_chunk_tasks;

import com.ishland.c2me.base.mixin.access.IServerChunkManager;
import com.ishland.c2me.base.mixin.access.IThreadExecutor;
import com.ishland.c2me.opts.scheduling.common.Config;
import com.ishland.c2me.opts.scheduling.common.ServerMidTickTask;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MinecraftServer.class)
public abstract class MixinMinecraftServer implements ServerMidTickTask {
   @Shadow
   @Final
   private Thread serverThread;
   @Unique
   private long midTickChunkTasksLastRun = System.nanoTime();

   @Shadow
   public abstract Iterable<ServerLevel> getAllLevels();

   @Override
   public void executeTasksMidTick(ServerLevel world) {
      if (this.serverThread == Thread.currentThread()) {
         if (System.nanoTime() - this.midTickChunkTasksLastRun >= Config.midTickChunkTasksInterval) {
            ((IThreadExecutor)((IServerChunkManager)world.getChunkSource()).getMainThreadExecutor()).invokeRunTask();
            this.midTickChunkTasksLastRun = System.nanoTime();
         }
      }
   }
}
