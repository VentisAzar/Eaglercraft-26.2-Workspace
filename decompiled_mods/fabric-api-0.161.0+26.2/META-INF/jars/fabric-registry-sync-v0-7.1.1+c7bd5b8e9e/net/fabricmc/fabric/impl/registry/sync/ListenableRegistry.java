package net.fabricmc.fabric.impl.registry.sync;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.event.registry.RegistryIdRemapCallback;
import net.minecraft.core.Registry;

public interface ListenableRegistry<T> {
   Event<RegistryEntryAddedCallback<T>> fabric_getAddObjectEvent();

   Event<RegistryIdRemapCallback<T>> fabric_getRemapEvent();

   static <T> ListenableRegistry<T> get(Registry<T> registry) {
      if (!(registry instanceof ListenableRegistry)) {
         throw new IllegalArgumentException("Unsupported registry: " + registry.key().identifier());
      } else {
         return (ListenableRegistry<T>)registry;
      }
   }
}
