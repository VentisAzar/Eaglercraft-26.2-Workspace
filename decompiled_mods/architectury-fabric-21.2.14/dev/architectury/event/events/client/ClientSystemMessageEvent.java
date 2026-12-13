package dev.architectury.event.events.client;

import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.network.chat.Component;

public interface ClientSystemMessageEvent {
   Event<ClientSystemMessageEvent.Received> RECEIVED = EventFactory.createCompoundEventResult();

   interface Received {
      CompoundEventResult<Component> process(Component var1);
   }
}
