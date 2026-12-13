package dev.architectury.registry.registries;

import dev.architectury.utils.OptionalSupplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public interface DeferredSupplier<T> extends OptionalSupplier<T> {
   Identifier getRegistryId();

   default ResourceKey<Registry<T>> getRegistryKey() {
      return ResourceKey.createRegistryKey(this.getRegistryId());
   }

   Identifier getId();

   default ResourceKey<T> getKey() {
      return ResourceKey.create(this.getRegistryKey(), this.getId());
   }
}
