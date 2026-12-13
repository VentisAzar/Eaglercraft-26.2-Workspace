package net.fabricmc.fabric.api.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public final class ServerTickEvents {
   public static final Event<ServerTickEvents.StartTick> START_SERVER_TICK = EventFactory.createArrayBacked(
      ServerTickEvents.StartTick.class, callbacks -> server -> {
         for (ServerTickEvents.StartTick event : callbacks) {
            event.onStartTick(server);
         }
      }
   );
   public static final Event<ServerTickEvents.EndTick> END_SERVER_TICK = EventFactory.createArrayBacked(
      ServerTickEvents.EndTick.class, callbacks -> server -> {
         for (ServerTickEvents.EndTick event : callbacks) {
            event.onEndTick(server);
         }
      }
   );
   public static final Event<ServerTickEvents.StartLevelTick> START_LEVEL_TICK = EventFactory.createArrayBacked(
      ServerTickEvents.StartLevelTick.class, callbacks -> level -> {
         for (ServerTickEvents.StartLevelTick callback : callbacks) {
            callback.onStartTick(level);
         }
      }
   );
   public static final Event<ServerTickEvents.EndLevelTick> END_LEVEL_TICK = EventFactory.createArrayBacked(
      ServerTickEvents.EndLevelTick.class, callbacks -> level -> {
         for (ServerTickEvents.EndLevelTick callback : callbacks) {
            callback.onEndTick(level);
         }
      }
   );

   private ServerTickEvents() {
   }

   @FunctionalInterface
   public interface EndLevelTick {
      void onEndTick(ServerLevel var1);
   }

   @FunctionalInterface
   public interface EndTick {
      void onEndTick(MinecraftServer var1);
   }

   @FunctionalInterface
   public interface StartLevelTick {
      void onStartTick(ServerLevel var1);
   }

   @FunctionalInterface
   public interface StartTick {
      void onStartTick(MinecraftServer var1);
   }
}
