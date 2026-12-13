package dev.architectury.event.events.client;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.client.Minecraft;

public interface ClientTickEvent<T> {
   Event<ClientTickEvent.Client> CLIENT_PRE = EventFactory.createLoop();
   Event<ClientTickEvent.Client> CLIENT_POST = EventFactory.createLoop();
   Event<ClientTickEvent.ClientLevel> CLIENT_LEVEL_PRE = EventFactory.createLoop();
   Event<ClientTickEvent.ClientLevel> CLIENT_LEVEL_POST = EventFactory.createLoop();

   void tick(T var1);

   interface Client extends ClientTickEvent<Minecraft> {
   }

   interface ClientLevel extends ClientTickEvent<net.minecraft.client.multiplayer.ClientLevel> {
   }
}
