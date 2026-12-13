package com.ishland.c2me.rewrites.chunksystem.common.compat.lithium;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LithiumChunkStatusTrackerInvoker {
   private static final Logger LOGGER = LoggerFactory.getLogger(LithiumChunkStatusTrackerInvoker.class);
   private static final MethodHandle MH_onChunkInaccessible;

   public static void invokeOnChunkInaccessible(ServerLevel world, ChunkPos pos) {
      if (MH_onChunkInaccessible != null) {
         try {
            MH_onChunkInaccessible.invokeExact((ServerLevel)world, (ChunkPos)pos);
         } catch (Throwable e) {
            LOGGER.error("net.caffeinemc.mods.lithium.common.world.chunk.ChunkStatusTracker#onChunkInaccessible(ServerWorld, ChunkPos) failed", e);
         }
      }
   }

   static {
      MethodHandle mh_onChunkInaccessible = null;

      Class<?> clazzChunkStatusTracker;
      try {
         clazzChunkStatusTracker = Class.forName("net.caffeinemc.mods.lithium.common.world.chunk.ChunkStatusTracker");
      } catch (ClassNotFoundException e) {
         if (FabricLoader.getInstance().isModLoaded("lithium")) {
            LOGGER.warn("Couldn't find net.caffeinemc.mods.lithium.common.world.chunk.ChunkStatusTracker, yet fabric claims lithium is there. Curious");
         }

         clazzChunkStatusTracker = null;
      }

      if (clazzChunkStatusTracker != null) {
         Method methodOnChunkInaccessible;
         try {
            methodOnChunkInaccessible = clazzChunkStatusTracker.getMethod("onChunkInaccessible", ServerLevel.class, ChunkPos.class);
         } catch (NoSuchMethodException e) {
            LOGGER.warn(
               "Couldn't find net.caffeinemc.mods.lithium.common.world.chunk.ChunkStatusTracker#onChunkInaccessible(ServerWorld, ChunkPos), yet fabric claims lithium is there. Curious"
            );
            methodOnChunkInaccessible = null;
         }

         if (methodOnChunkInaccessible != null) {
            try {
               mh_onChunkInaccessible = MethodHandles.lookup().unreflect(methodOnChunkInaccessible);
            } catch (IllegalAccessException e) {
               LOGGER.warn(
                  "Couldn't access net.caffeinemc.mods.lithium.common.world.chunk.ChunkStatusTracker#onChunkInaccessible(ServerWorld, ChunkPos), yet fabric claims lithium is there. Curious",
                  e
               );
            }
         }
      }

      MH_onChunkInaccessible = mh_onChunkInaccessible;
   }
}
