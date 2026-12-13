package com.lion.nyctophobia.data;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider.Entries;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;

public class NDynamicRegistryProvider extends FabricDynamicRegistryProvider {
   protected NDynamicRegistryProvider(FabricPackOutput output, CompletableFuture<Provider> registriesFuture) {
      super(output, registriesFuture);
   }

   public void configure(Provider registries, Entries entries) {
      entries.addAll(registries.lookupOrThrow(Registries.CONFIGURED_FEATURE));
      entries.addAll(registries.lookupOrThrow(Registries.PLACED_FEATURE));
      entries.addAll(registries.lookupOrThrow(Registries.BIOME));
   }

   public String getName() {
      return "Nyctophobia";
   }
}
