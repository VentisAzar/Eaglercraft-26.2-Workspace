package net.fabricmc.fabric.api.lookup.v1.custom;

import net.fabricmc.fabric.impl.lookup.custom.ApiProviderHashMap;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface ApiProviderMap<K, V> {
   static <K, V> ApiProviderMap<K, V> create() {
      return new ApiProviderHashMap<>();
   }

   @Nullable V get(K var1);

   V putIfAbsent(K var1, V var2);
}
