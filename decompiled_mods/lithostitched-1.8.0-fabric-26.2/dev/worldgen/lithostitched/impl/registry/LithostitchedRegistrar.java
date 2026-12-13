package dev.worldgen.lithostitched.impl.registry;

import com.mojang.serialization.Codec;
import dev.worldgen.lithostitched.Lithostitched;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class LithostitchedRegistrar {
   public static <T> void registerRegistry(ResourceKey<Registry<T>> key, Codec<T> codec) {
      DynamicRegistries.register(key, codec);
   }

   public static <T> void register(Registry<T> key, Map<String, T> entries) {
      for (Entry<String, T> entry : entries.entrySet()) {
         Lithostitched.REGISTRAR.register(key, entry.getKey(), entry.getValue());
      }
   }
}
