package net.fabricmc.fabric.api.entity.event.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class ServerEntityLevelChangeEvents {
   public static final Event<ServerEntityLevelChangeEvents.AfterEntityChange> AFTER_ENTITY_CHANGE_LEVEL = EventFactory.createArrayBacked(
      ServerEntityLevelChangeEvents.AfterEntityChange.class, callbacks -> (originalEntity, newEntity, origin, destination) -> {
         for (ServerEntityLevelChangeEvents.AfterEntityChange callback : callbacks) {
            callback.afterChangeLevel(originalEntity, newEntity, origin, destination);
         }
      }
   );
   public static final Event<ServerEntityLevelChangeEvents.AfterPlayerChange> AFTER_PLAYER_CHANGE_LEVEL = EventFactory.createArrayBacked(
      ServerEntityLevelChangeEvents.AfterPlayerChange.class, callbacks -> (player, origin, destination) -> {
         for (ServerEntityLevelChangeEvents.AfterPlayerChange callback : callbacks) {
            callback.afterChangeLevel(player, origin, destination);
         }
      }
   );

   private ServerEntityLevelChangeEvents() {
   }

   @FunctionalInterface
   public interface AfterEntityChange {
      void afterChangeLevel(Entity var1, Entity var2, ServerLevel var3, ServerLevel var4);
   }

   @FunctionalInterface
   public interface AfterPlayerChange {
      void afterChangeLevel(ServerPlayer var1, ServerLevel var2, ServerLevel var3);
   }
}
