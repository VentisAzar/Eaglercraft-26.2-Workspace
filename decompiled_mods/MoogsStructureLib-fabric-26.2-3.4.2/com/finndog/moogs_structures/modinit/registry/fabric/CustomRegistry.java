package com.finndog.moogs_structures.modinit.registry.fabric;

import com.finndog.moogs_structures.modinit.registry.CustomRegistryLookup;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CustomRegistry<T> implements CustomRegistryLookup<T> {
   private final Registry<T> registry;

   public CustomRegistry(Registry<T> registry) {
      this.registry = registry;
   }

   @Override
   public boolean containsKey(Identifier id) {
      return this.registry.containsKey(id);
   }

   @Override
   public boolean containsValue(T value) {
      return this.registry.getKey(value) != null;
   }

   @Nullable
   @Override
   public T get(Identifier id) {
      return (T)((Reference)this.registry.get(id).get()).value();
   }

   @Nullable
   @Override
   public Identifier getKey(T value) {
      return this.registry.getKey(value);
   }

   @Override
   public Collection<T> getValues() {
      return this.registry.stream().toList();
   }

   @Override
   public Collection<Identifier> getKeys() {
      return this.registry.keySet();
   }

   @NotNull
   @Override
   public Iterator<T> iterator() {
      return this.registry.iterator();
   }
}
