package com.terraformersmc.cinderscapes.data;

import com.terraformersmc.cinderscapes.init.CinderscapesArmorTrimMaterials;
import com.terraformersmc.cinderscapes.init.CinderscapesBiomes;
import com.terraformersmc.cinderscapes.init.CinderscapesConfiguredFeatures;
import com.terraformersmc.cinderscapes.init.CinderscapesPlacedFeatures;
import com.terraformersmc.cinderscapes.villager.CinderscapesVillagerTrades;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider.Entries;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CinderscapesDynamicRegistryProvider extends FabricDynamicRegistryProvider {
   protected CinderscapesDynamicRegistryProvider(FabricPackOutput output, CompletableFuture<Provider> registriesFuture) {
      super(output, registriesFuture);
   }

   public static void buildRegistry(RegistrySetBuilder registryBuilder) {
      registryBuilder.add(Registries.CONFIGURED_FEATURE, CinderscapesConfiguredFeatures::bootstrap);
      registryBuilder.add(Registries.PLACED_FEATURE, CinderscapesPlacedFeatures::bootstrap);
      registryBuilder.add(Registries.BIOME, CinderscapesBiomes::bootstrap);
      registryBuilder.add(Registries.VILLAGER_TRADE, CinderscapesVillagerTrades::bootstrap);
      registryBuilder.add(Registries.TRIM_MATERIAL, CinderscapesArmorTrimMaterials::bootstrap);
   }

   public void configure(Provider registries, Entries entries) {
      this.addAll(entries, registries.lookupOrThrow(Registries.CONFIGURED_FEATURE), "cinderscapes");
      this.addAll(entries, registries.lookupOrThrow(Registries.PLACED_FEATURE), "cinderscapes");
      this.addAll(entries, registries.lookupOrThrow(Registries.BIOME), "cinderscapes");
      this.addAll(entries, registries.lookupOrThrow(Registries.VILLAGER_TRADE), "cinderscapes");
      this.addAll(entries, registries.lookupOrThrow(Registries.TRIM_MATERIAL), "cinderscapes");
   }

   public String getName() {
      return "Cinderscapes Dynamic Registries";
   }

   public <T> List<Holder<T>> addAll(Entries entries, RegistryLookup<T> registry, String modId) {
      return registry.listElementIds()
         .filter(registryKey -> registryKey.identifier().getNamespace().equals(modId))
         .map(key -> entries.add(registry, key))
         .toList();
   }
}
