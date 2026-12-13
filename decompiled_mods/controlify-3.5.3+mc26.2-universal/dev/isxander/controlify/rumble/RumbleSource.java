package dev.isxander.controlify.rumble;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import dev.isxander.controlify.utils.CUtil;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;

public record RumbleSource(Identifier id) {
   public static final Codec<RumbleSource> CODEC = Identifier.CODEC.xmap(RumbleSource::get, RumbleSource::id);
   private static final Map<Identifier, RumbleSource> SOURCES = new Object2ObjectLinkedOpenHashMap();
   public static final RumbleSource MASTER = register("master");
   public static final RumbleSource PLAYER = register("player");
   public static final RumbleSource WORLD = register("world");
   public static final RumbleSource INTERACTION = register("interaction");
   public static final RumbleSource GUI = register("gui");

   public static RumbleSource get(Identifier id) {
      RumbleSource source = SOURCES.get(id);
      if (source == null) {
         CUtil.LOGGER.warn("Unknown rumble source: {}. Using master.", id);
         return MASTER;
      } else {
         return source;
      }
   }

   public static Collection<RumbleSource> values() {
      return SOURCES.values();
   }

   public static JsonObject getDefaultJson() {
      JsonObject object = new JsonObject();

      for (RumbleSource source : SOURCES.values()) {
         object.addProperty(source.id().toString(), 1.0F);
      }

      return object;
   }

   public static Map<Identifier, Float> getDefaultMap() {
      Map<Identifier, Float> map = new HashMap<>();

      for (RumbleSource source : SOURCES.values()) {
         map.put(source.id(), 1.0F);
      }

      return map;
   }

   public static RumbleSource register(Identifier id) {
      RumbleSource source = new RumbleSource(id);
      SOURCES.put(id, source);
      return source;
   }

   public static RumbleSource register(String identifier, String path) {
      return register(Identifier.fromNamespaceAndPath(identifier, path));
   }

   private static RumbleSource register(String path) {
      return register("controlify", path);
   }
}
