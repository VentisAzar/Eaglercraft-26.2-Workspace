package net.fabricmc.fabric.api.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class ServerBlockEntityEvents {
   public static final Event<ServerBlockEntityEvents.Load> BLOCK_ENTITY_LOAD = EventFactory.createArrayBacked(
      ServerBlockEntityEvents.Load.class, callbacks -> (blockEntity, level) -> {
         for (ServerBlockEntityEvents.Load callback : callbacks) {
            callback.onLoad(blockEntity, level);
         }
      }
   );
   public static final Event<ServerBlockEntityEvents.Unload> BLOCK_ENTITY_UNLOAD = EventFactory.createArrayBacked(
      ServerBlockEntityEvents.Unload.class, callbacks -> (blockEntity, level) -> {
         for (ServerBlockEntityEvents.Unload callback : callbacks) {
            callback.onUnload(blockEntity, level);
         }
      }
   );

   private ServerBlockEntityEvents() {
   }

   @FunctionalInterface
   public interface Load {
      void onLoad(BlockEntity var1, ServerLevel var2);
   }

   @FunctionalInterface
   public interface Unload {
      void onUnload(BlockEntity var1, ServerLevel var2);
   }
}
