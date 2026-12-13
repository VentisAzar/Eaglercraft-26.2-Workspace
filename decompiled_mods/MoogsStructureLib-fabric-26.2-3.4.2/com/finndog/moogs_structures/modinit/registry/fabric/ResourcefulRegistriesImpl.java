package com.finndog.moogs_structures.modinit.registry.fabric;

import com.finndog.moogs_structures.modinit.registry.CustomRegistryLookup;
import com.finndog.moogs_structures.modinit.registry.IResourcefulRegistriesProvider;
import com.finndog.moogs_structures.modinit.registry.ResourcefulRegistry;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.apache.commons.lang3.tuple.Pair;

public class ResourcefulRegistriesImpl implements IResourcefulRegistriesProvider {
   @Override
   public <T> ResourcefulRegistry<T> create(Registry<T> registry, String id) {
      return new CustomResourcefulRegistry<>(registry, id);
   }

   @Override
   public <T, K extends Registry<T>> Pair<Supplier<CustomRegistryLookup<T>>, ResourcefulRegistry<T>> createCustomRegistryInternal(
      String modId, ResourceKey<K> key, boolean save, boolean sync, boolean allowModification
   ) {
      FabricRegistryBuilder<T, MappedRegistry<T>> registryBuilder = FabricRegistryBuilder.create(key);
      if (sync) {
         registryBuilder.attribute(RegistryAttribute.SYNCED);
      }

      MappedRegistry<T> builtRegistry = (MappedRegistry<T>)registryBuilder.buildAndRegister();
      CustomRegistry<T> customRegistry = new CustomRegistry<>(builtRegistry);
      return Pair.of((Supplier<CustomRegistry<T>>)() -> customRegistry, new CustomResourcefulRegistry(builtRegistry, modId));
   }
}
