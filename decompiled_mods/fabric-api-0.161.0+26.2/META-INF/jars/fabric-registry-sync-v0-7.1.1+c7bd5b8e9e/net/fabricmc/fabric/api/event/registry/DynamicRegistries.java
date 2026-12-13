package net.fabricmc.fabric.api.event.registry;

import com.mojang.serialization.Codec;
import java.util.List;
import net.fabricmc.fabric.impl.registry.sync.DynamicRegistriesImpl;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryDataLoader.RegistryData;
import org.jetbrains.annotations.Unmodifiable;

public final class DynamicRegistries {
   private DynamicRegistries() {
   }

   public static @Unmodifiable List<RegistryData<?>> getWorldRegistries() {
      return DynamicRegistriesImpl.getWorldRegistries();
   }

   public static @Unmodifiable List<RegistryData<?>> getBootstrappingRegistries() {
      return DynamicRegistriesImpl.getBootstrappingRegistries();
   }

   @Deprecated
   public static @Unmodifiable List<RegistryData<?>> getDynamicRegistries() {
      return DynamicRegistriesImpl.getBootstrappingRegistries();
   }

   public static <T> void register(ResourceKey<? extends Registry<T>> key, Codec<T> codec) {
      DynamicRegistriesImpl.register(key, codec);
   }

   public static <T> void registerSynced(ResourceKey<? extends Registry<T>> key, Codec<T> codec, DynamicRegistries.SyncOption... options) {
      registerSynced(key, codec, codec, options);
   }

   public static <T> void registerSynced(
      ResourceKey<? extends Registry<T>> key, Codec<T> serverCodec, Codec<T> clientCodec, DynamicRegistries.SyncOption... options
   ) {
      DynamicRegistriesImpl.register(key, serverCodec);
      DynamicRegistriesImpl.addSyncedRegistry(key, clientCodec, options);
   }

   public enum SyncOption {
      SKIP_WHEN_EMPTY;
   }
}
