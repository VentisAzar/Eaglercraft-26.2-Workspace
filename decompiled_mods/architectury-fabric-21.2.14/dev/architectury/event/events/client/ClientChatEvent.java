package dev.architectury.event.events.client;

import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ChatType.Bound;
import org.jetbrains.annotations.Nullable;

public interface ClientChatEvent {
   Event<ClientChatEvent.Send> SEND = EventFactory.createEventResult();
   Event<ClientChatEvent.Received> RECEIVED = EventFactory.createCompoundEventResult();

   interface Received {
      CompoundEventResult<Component> process(Bound var1, Component var2);
   }

   interface Send {
      EventResult send(String var1, @Nullable Component var2);
   }
}
