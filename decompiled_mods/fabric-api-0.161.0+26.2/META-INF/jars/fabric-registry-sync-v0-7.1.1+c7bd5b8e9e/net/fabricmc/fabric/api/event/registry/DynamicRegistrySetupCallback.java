package net.fabricmc.fabric.api.event.registry;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

@FunctionalInterface
public interface DynamicRegistrySetupCallback {
   Event<DynamicRegistrySetupCallback> EVENT = EventFactory.createArrayBacked(DynamicRegistrySetupCallback.class, callbacks -> registryView -> {
      for (DynamicRegistrySetupCallback callback : callbacks) {
         callback.onRegistrySetup(registryView);
      }
   });

   void onRegistrySetup(DynamicRegistryView var1);
}
