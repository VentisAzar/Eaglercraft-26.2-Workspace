package com.finndog.moogs_structures.modinit.registry;

import java.util.Objects;
import net.minecraft.resources.Identifier;

public class BasicRegistryEntry<T> implements RegistryEntry<T> {
   private final Identifier id;
   private final T value;

   public BasicRegistryEntry(Identifier id, T value) {
      this.id = Objects.requireNonNull(id);
      this.value = Objects.requireNonNull(value);
   }

   @Override
   public T get() {
      return this.value;
   }

   @Override
   public Identifier getId() {
      return this.id;
   }
}
