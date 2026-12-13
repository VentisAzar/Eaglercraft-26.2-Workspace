package cc.cassian.mru.util;

import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import org.jspecify.annotations.Nullable;

public class RegistryUtils {
   public static CommonRegistry registrar(String namespace) {
      return () -> namespace;
   }

   public static <T> Optional<Reference<T>> getHolder(Registry<T> registry, Identifier name) {
      return registry.get(name);
   }

   public static <T> @Nullable T getValue(Registry<T> registry, Identifier name) {
      return (T)registry.getValue(name);
   }

   public static <T> Iterable<Holder<T>> getTagOrEmpty(Registry<T> registry, TagKey<T> tagKey) {
      return registry.getTagOrEmpty(tagKey);
   }

   public static <T> Stream<Reference<T>> listElements(Registry<T> registry) {
      return registry.listElements();
   }
}
