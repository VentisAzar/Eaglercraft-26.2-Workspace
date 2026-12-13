package net.fabricmc.fabric.api.client.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.Minecraft;

public final class ClientLifecycleEvents {
   public static final Event<ClientLifecycleEvents.ClientStarted> CLIENT_STARTED = EventFactory.createArrayBacked(
      ClientLifecycleEvents.ClientStarted.class, callbacks -> client -> {
         for (ClientLifecycleEvents.ClientStarted callback : callbacks) {
            callback.onClientStarted(client);
         }
      }
   );
   public static final Event<ClientLifecycleEvents.ClientStopping> CLIENT_STOPPING = EventFactory.createArrayBacked(
      ClientLifecycleEvents.ClientStopping.class, callbacks -> client -> {
         for (ClientLifecycleEvents.ClientStopping callback : callbacks) {
            callback.onClientStopping(client);
         }
      }
   );

   private ClientLifecycleEvents() {
   }

   @FunctionalInterface
   public interface ClientStarted {
      void onClientStarted(Minecraft var1);
   }

   @FunctionalInterface
   public interface ClientStopping {
      void onClientStopping(Minecraft var1);
   }
}
