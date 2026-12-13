package dev.isxander.controlify.fabric.platform;

import dev.isxander.controlify.platform.EventHandler;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public class FabricBackedEventHandler<T> implements EventHandler<T> {
   private final Event<EventHandler.Callback<T>> backedEvent = EventFactory.createArrayBacked(EventHandler.Callback.class, callbacks -> event -> {
      for (EventHandler.Callback<T> callback : callbacks) {
         callback.onEvent((T)event);
      }
   });

   @Override
   public void register(EventHandler.Callback<T> event) {
      this.backedEvent.register(event);
   }

   @Override
   public void invoke(T event) {
      ((EventHandler.Callback)this.backedEvent.invoker()).onEvent(event);
   }
}
