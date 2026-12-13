package net.fabricmc.fabric.impl.advancement;

import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.advancement.v1.AdvancementSource;
import net.fabricmc.fabric.impl.resource.pack.BuiltinModPackSource;
import net.fabricmc.fabric.impl.resource.pack.ModResourcePackCreator;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.Resource;

public final class AdvancementSourceTracker {
   private static final Map<Map<?, ?>, Map<Identifier, AdvancementSource>> SOURCES = Collections.synchronizedMap(new IdentityHashMap<>());

   private AdvancementSourceTracker() {
   }

   public static void put(Map<?, ?> preparations, Identifier id, AdvancementSource source) {
      SOURCES.computeIfAbsent(preparations, key -> Collections.synchronizedMap(new HashMap<>())).put(id, source);
   }

   public static Map<Identifier, AdvancementSource> remove(Map<?, ?> preparations) {
      Map<Identifier, AdvancementSource> sources = SOURCES.remove(preparations);
      return sources != null ? sources : Map.of();
   }

   public static AdvancementSource determineSource(Resource resource) {
      if (resource != null) {
         PackSource packSource = resource.getFabricPackSource();
         if (packSource == PackSource.BUILT_IN) {
            return AdvancementSource.VANILLA;
         }

         if (packSource == ModResourcePackCreator.RESOURCE_PACK_SOURCE || packSource instanceof BuiltinModPackSource) {
            return AdvancementSource.MOD;
         }
      }

      return AdvancementSource.DATA_PACK;
   }
}
