package com.ishland.c2me.rewrites.chunksystem.mixin;

import com.ishland.c2me.base.common.threadstate.ThreadInstrumentation;
import com.ishland.c2me.base.common.threadstate.ThreadState;
import com.ishland.c2me.rewrites.chunksystem.common.ducks.IChunkSystemAccess;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalLongRef;
import java.util.Map.Entry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MixinMinecraftServer {
   @Shadow
   @Final
   private static Logger LOGGER;

   @Shadow
   public abstract Iterable<ServerLevel> getAllLevels();

   @Inject(method = "stopServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;waitUntilNextTick()V"))
   private void onTaskWait(CallbackInfo ci, @Share("c2me:shutdownLastPrint") LocalLongRef lastPrint, @Share("c2me:shutdownFirstPrint") LocalLongRef firstPrint) {
      long now = System.nanoTime();
      if (firstPrint.get() == 0L) {
         firstPrint.set(now);
      }

      if (now - lastPrint.get() > 2000000000L) {
         if (now - firstPrint.get() > 10000000000L) {
            StringBuilder builder = new StringBuilder();
            builder.append('\n');
            boolean haveState = false;

            for (Entry<Thread, ThreadState> entry : ThreadInstrumentation.entrySet()) {
               String msg = ThreadInstrumentation.printState(entry.getKey().getName(), entry.getKey().threadId(), entry.getValue());
               if (msg != null) {
                  builder.append(msg);
                  haveState = true;
               }
            }

            if (haveState) {
               LOGGER.info(builder.toString());
            }
         }

         for (ServerLevel world : this.getAllLevels()) {
            int itemCount = ((IChunkSystemAccess)world.getChunkSource().chunkMap).c2me$getTheChunkSystem().itemCount();
            if (itemCount > 0) {
               LOGGER.info("{}/{}: waiting for {} chunks to unload", new Object[]{world, world.dimension().identifier(), itemCount});
            }
         }

         lastPrint.set(now);
      }
   }
}
