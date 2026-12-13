package com.ishland.c2me.threading.lighting.mixin;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkTaskDispatcher;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.thread.ConsecutiveExecutor;
import net.minecraft.util.thread.TaskScheduler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
public class MixinThreadedAnvilChunkStorage {
   @Shadow
   @Final
   private ServerLevel level;
   private ExecutorService lightThread = null;

   @WrapOperation(
      method = "<init>",
      at = @At(value = "NEW", target = "(Ljava/util/concurrent/Executor;Ljava/lang/String;)Lnet/minecraft/util/thread/ConsecutiveExecutor;")
   )
   private ConsecutiveExecutor onLightExecutorInit(Executor executor, String name, Operation<ConsecutiveExecutor> original) {
      if (!name.equals("light")) {
         return (ConsecutiveExecutor)original.call(new Object[]{executor, name});
      }

      this.lightThread = new ThreadPoolExecutor(
         1,
         1,
         0L,
         TimeUnit.SECONDS,
         new LinkedBlockingQueue<>(),
         new ThreadFactoryBuilder()
            .setPriority(4)
            .setDaemon(true)
            .setNameFormat(String.format("%s - Light", this.level.dimension().identifier().toDebugFileName()))
            .build()
      );
      return (ConsecutiveExecutor)original.call(new Object[]{this.lightThread, name});
   }

   @WrapOperation(
      method = "<init>",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/util/thread/TaskScheduler;Ljava/util/concurrent/Executor;)Lnet/minecraft/server/level/ChunkTaskDispatcher;"
      )
   )
   private ChunkTaskDispatcher onLightExecutorInit1(TaskScheduler<?> arg, Executor executor, Operation<ChunkTaskDispatcher> original) {
      if (!arg.name().equals("light")) {
         original.call(new Object[]{arg, executor});
      }

      return (ChunkTaskDispatcher)original.call(new Object[]{arg, this.lightThread});
   }

   @Inject(method = "close", at = @At("TAIL"))
   private void afterClose(CallbackInfo info) {
      this.lightThread.shutdown();
   }
}
