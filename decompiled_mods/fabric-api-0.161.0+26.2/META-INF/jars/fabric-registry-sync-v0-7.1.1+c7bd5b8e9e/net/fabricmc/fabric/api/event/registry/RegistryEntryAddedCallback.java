package net.fabricmc.fabric.api.event.registry;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.impl.registry.sync.ListenableRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.resources.Identifier;

@FunctionalInterface
public interface RegistryEntryAddedCallback<T> {
   void onEntryAdded(int var1, Identifier var2, T var3);

   static <T> Event<RegistryEntryAddedCallback<T>> event(Registry<T> registry) {
      return ListenableRegistry.<T>get(registry).fabric_getAddObjectEvent();
   }

   static <T> void allEntries(Registry<T> registry, Consumer<Reference<T>> consumer) {
      event(registry).register((RegistryEntryAddedCallback<Object>)(rawId, id, object) -> consumer.accept((T)((Reference)registry.get(id).orElseThrow())));
      registry.listElements().toList().forEach(consumer);
   }
}
