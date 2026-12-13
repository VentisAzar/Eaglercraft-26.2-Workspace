package net.fabricmc.fabric.api.client.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class ClientBlockEntityEvents {
   public static final Event<ClientBlockEntityEvents.Load> BLOCK_ENTITY_LOAD = EventFactory.createArrayBacked(
      ClientBlockEntityEvents.Load.class, callbacks -> (blockEntity, level) -> {
         for (ClientBlockEntityEvents.Load callback : callbacks) {
            callback.onLoad(blockEntity, level);
         }
      }
   );
   public static final Event<ClientBlockEntityEvents.Unload> BLOCK_ENTITY_UNLOAD = EventFactory.createArrayBacked(
      ClientBlockEntityEvents.Unload.class, callbacks -> (blockEntity, level) -> {
         for (ClientBlockEntityEvents.Unload callback : callbacks) {
            callback.onUnload(blockEntity, level);
         }
      }
   );

   private ClientBlockEntityEvents() {
   }

   @FunctionalInterface
   public interface Load {
      void onLoad(BlockEntity var1, ClientLevel var2);
   }

   @FunctionalInterface
   public interface Unload {
      void onUnload(BlockEntity var1, ClientLevel var2);
   }
}
