package com.finndog.moogs_structures.modinit.registry.fabric;

import com.finndog.moogs_structures.modinit.registry.BasicRegistryEntry;
import com.finndog.moogs_structures.modinit.registry.RegistryEntries;
import com.finndog.moogs_structures.modinit.registry.RegistryEntry;
import com.finndog.moogs_structures.modinit.registry.ResourcefulRegistry;
import java.util.Collection;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public class CustomResourcefulRegistry<T> implements ResourcefulRegistry<T> {
   private final RegistryEntries<T> entries = new RegistryEntries<>();
   private final Registry<T> registry;
   private final String id;

   public CustomResourcefulRegistry(Registry<T> registry, String id) {
      this.registry = registry;
      this.id = id;
   }

   @Override
   public <I extends T> RegistryEntry<I> register(String id, Supplier<I> supplier) {
      I value = (I)Registry.register(this.registry, Identifier.fromNamespaceAndPath(this.id, id), supplier.get());
      return this.entries.add(new BasicRegistryEntry<>(Identifier.fromNamespaceAndPath(this.id, id), value));
   }

   @Override
   public Collection<RegistryEntry<T>> getEntries() {
      return this.entries.getEntries();
   }

   @Override
   public void init() {
   }
}
