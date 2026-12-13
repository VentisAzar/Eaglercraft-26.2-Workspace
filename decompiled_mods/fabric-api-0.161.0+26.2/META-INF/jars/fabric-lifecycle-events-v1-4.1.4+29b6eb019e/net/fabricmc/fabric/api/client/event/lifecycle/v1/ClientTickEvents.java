package net.fabricmc.fabric.api.client.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public final class ClientTickEvents {
   public static final Event<ClientTickEvents.StartTick> START_CLIENT_TICK = EventFactory.createArrayBacked(
      ClientTickEvents.StartTick.class, callbacks -> client -> {
         for (ClientTickEvents.StartTick event : callbacks) {
            event.onStartTick(client);
         }
      }
   );
   public static final Event<ClientTickEvents.EndTick> END_CLIENT_TICK = EventFactory.createArrayBacked(
      ClientTickEvents.EndTick.class, callbacks -> client -> {
         for (ClientTickEvents.EndTick event : callbacks) {
            event.onEndTick(client);
         }
      }
   );
   public static final Event<ClientTickEvents.StartLevelTick> START_LEVEL_TICK = EventFactory.createArrayBacked(
      ClientTickEvents.StartLevelTick.class, callbacks -> level -> {
         for (ClientTickEvents.StartLevelTick callback : callbacks) {
            callback.onStartTick(level);
         }
      }
   );
   public static final Event<ClientTickEvents.EndLevelTick> END_LEVEL_TICK = EventFactory.createArrayBacked(
      ClientTickEvents.EndLevelTick.class, callbacks -> level -> {
         for (ClientTickEvents.EndLevelTick callback : callbacks) {
            callback.onEndTick(level);
         }
      }
   );

   private ClientTickEvents() {
   }

   @FunctionalInterface
   public interface EndLevelTick {
      void onEndTick(ClientLevel var1);
   }

   @FunctionalInterface
   public interface EndTick {
      void onEndTick(Minecraft var1);
   }

   @FunctionalInterface
   public interface StartLevelTick {
      void onStartTick(ClientLevel var1);
   }

   @FunctionalInterface
   public interface StartTick {
      void onStartTick(Minecraft var1);
   }
}
