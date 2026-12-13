package com.terraformersmc.cinderscapes.init;

import com.terraformersmc.cinderscapes.Cinderscapes;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.equipment.trim.TrimMaterial;

public final class CinderscapesRegistryAliases {
   private CinderscapesRegistryAliases() {
   }

   public static void init() {
      registerStatic();
      DynamicRegistrySetupCallback.EVENT
         .register(
            (DynamicRegistrySetupCallback)listener -> listener.getOptional(Registries.TRIM_MATERIAL)
               .ifPresent(CinderscapesRegistryAliases::registerTrimMaterials)
         );
   }

   private static void registerStatic() {
   }

   private static void registerTrimMaterials(Registry<TrimMaterial> trimMaterialRegistry) {
      Map<Identifier, Identifier> TRIMS = Map.ofEntries(
         entry("rose_quartz", "cinderscapes_rose_quartz"),
         entry("smoky_quartz", "cinderscapes_smoky_quartz"),
         entry("sulfur_quartz", "cinderscapes_sulfur_quartz")
      );
      Cinderscapes.LOGGER.warn("Any alias warnings about trim_material which follow this message are harmless.");
      TRIMS.forEach(trimMaterialRegistry::addAlias);
   }

   private static Entry<Identifier, Identifier> entry(String oldName, String newName) {
      return Map.entry(Identifier.fromNamespaceAndPath("cinderscapes", oldName), Identifier.fromNamespaceAndPath("cinderscapes", newName));
   }
}
