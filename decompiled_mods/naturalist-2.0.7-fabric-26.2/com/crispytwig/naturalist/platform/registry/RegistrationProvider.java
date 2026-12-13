package com.crispytwig.naturalist.platform.registry;

import com.crispytwig.naturalist.platform.Services;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface RegistrationProvider<T> {
   <I extends T> DeferredHolder<T, I> register(String var1, Supplier<I> var2);

   static <T> RegistrationProvider<T> get(ResourceKey<? extends Registry<T>> registryKey, String modId) {
      return RegistrationProvider.Factory.INSTANCE.create(registryKey, modId);
   }

   interface Factory {
      RegistrationProvider.Factory INSTANCE = Services.load(RegistrationProvider.Factory.class);

      <T> RegistrationProvider<T> create(ResourceKey<? extends Registry<T>> var1, String var2);
   }
}
