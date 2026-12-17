package de.cristelknight.cristellib.config.client.extension;

import de.cristelknight.cristellib.config.client.extension.extensions.SimpleConfigExtension;
import de.cristelknight.cristellib.config.client.extension.extensions.StructureConfigExtension;
import de.cristelknight.cristellib.config.client.simple.ClientConfigRegistry;
import de.cristelknight.cristellib.util.Util;
import java.util.HashMap;
import java.util.Map;

public class ExtensionRegistry {
   private static volatile Map<ExtensionRegistry.ExtensionFactory<?>, ExtensionRegistry.LoadPredicate> extensions = Map.of();

   public static Map<ExtensionRegistry.ExtensionFactory<?>, ExtensionRegistry.LoadPredicate> getExtensions() {
      return extensions;
   }

   public static void registerConfigScreenExtension(ExtensionRegistry.ExtensionFactory<?> extension) {
      registerConfigScreenExtension(extension, modId -> true);
   }

   public static synchronized void registerConfigScreenExtension(ExtensionRegistry.ExtensionFactory<?> factory, ExtensionRegistry.LoadPredicate predicate) {
      HashMap<ExtensionRegistry.ExtensionFactory<?>, ExtensionRegistry.LoadPredicate> updated = new HashMap<>(extensions);
      updated.put(factory, predicate);
      extensions = Map.copyOf(updated);
   }

   static {
      if (Util.isClothConfigLoaded()) {
         registerConfigScreenExtension(StructureConfigExtension::new, StructureConfigExtension.SHOULD_LOAD);
         registerConfigScreenExtension(SimpleConfigExtension::new, ClientConfigRegistry::hasScreens);
      }
   }

   @FunctionalInterface
   public interface ExtensionFactory<T extends ConfigScreenExtension> {
      T create(String var1);
   }

   @FunctionalInterface
   public interface LoadPredicate {
      boolean test(String var1);
   }
}
