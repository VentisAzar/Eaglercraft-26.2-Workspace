package net.fabricmc.fabric.api.entity.event.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

public final class ServerPlayerEvents {
   public static final Event<ServerPlayerEvents.CopyFrom> COPY_FROM = EventFactory.createArrayBacked(
      ServerPlayerEvents.CopyFrom.class, callbacks -> (oldPlayer, newPlayer, alive) -> {
         for (ServerPlayerEvents.CopyFrom callback : callbacks) {
            callback.copyFromPlayer(oldPlayer, newPlayer, alive);
         }
      }
   );
   public static final Event<ServerPlayerEvents.AfterRespawn> AFTER_RESPAWN = EventFactory.createArrayBacked(
      ServerPlayerEvents.AfterRespawn.class, callbacks -> (oldPlayer, newPlayer, alive) -> {
         for (ServerPlayerEvents.AfterRespawn callback : callbacks) {
            callback.afterRespawn(oldPlayer, newPlayer, alive);
         }
      }
   );
   public static final Event<ServerPlayerEvents.Join> JOIN = EventFactory.createArrayBacked(ServerPlayerEvents.Join.class, callbacks -> player -> {
      for (ServerPlayerEvents.Join callback : callbacks) {
         callback.onJoin(player);
      }
   });
   public static final Event<ServerPlayerEvents.Leave> LEAVE = EventFactory.createArrayBacked(ServerPlayerEvents.Leave.class, callbacks -> player -> {
      for (ServerPlayerEvents.Leave callback : callbacks) {
         callback.onLeave(player);
      }
   });
   @Deprecated
   public static final Event<ServerPlayerEvents.AllowDeath> ALLOW_DEATH = EventFactory.createArrayBacked(
      ServerPlayerEvents.AllowDeath.class, callbacks -> (player, damageSource, damageAmount) -> {
         for (ServerPlayerEvents.AllowDeath callback : callbacks) {
            if (!callback.allowDeath(player, damageSource, damageAmount)) {
               return false;
            }
         }

         return true;
      }
   );

   private ServerPlayerEvents() {
   }

   static {
      ServerLivingEntityEvents.ALLOW_DEATH
         .register(
            (ServerLivingEntityEvents.AllowDeath)(entity, damageSource, damageAmount) -> entity instanceof ServerPlayer player
               ? ((ServerPlayerEvents.AllowDeath)ALLOW_DEATH.invoker()).allowDeath(player, damageSource, damageAmount)
               : true
         );
   }

   @FunctionalInterface
   public interface AfterRespawn {
      void afterRespawn(ServerPlayer var1, ServerPlayer var2, boolean var3);
   }

   @Deprecated
   @FunctionalInterface
   public interface AllowDeath {
      boolean allowDeath(ServerPlayer var1, DamageSource var2, float var3);
   }

   @FunctionalInterface
   public interface CopyFrom {
      void copyFromPlayer(ServerPlayer var1, ServerPlayer var2, boolean var3);
   }

   @FunctionalInterface
   public interface Join {
      void onJoin(ServerPlayer var1);
   }

   @FunctionalInterface
   public interface Leave {
      void onLeave(ServerPlayer var1);
   }
}
