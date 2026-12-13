package net.fabricmc.fabric.api.event.registry;

import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface DynamicRegistryView {
   RegistryAccess asRegistryAccess();

   Stream<Registry<?>> stream();

   <T> Optional<Registry<T>> getOptional(ResourceKey<? extends Registry<? extends T>> var1);

   <T> void registerEntryAdded(ResourceKey<? extends Registry<? extends T>> var1, RegistryEntryAddedCallback<T> var2);
}
