package net.fabricmc.fabric.api.tag.convention.v2;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import org.jspecify.annotations.Nullable;

public final class TagUtil {
   public static final String C_TAG_NAMESPACE = "c";
   public static final String FABRIC_TAG_NAMESPACE = "fabric";

   private TagUtil() {
   }

   public static <T> boolean isIn(TagKey<T> tagKey, T entry) {
      return isIn(null, tagKey, entry);
   }

   public static <T> boolean isIn(@Nullable RegistryAccess registryAccess, TagKey<T> tagKey, T entry) {
      Objects.requireNonNull(tagKey);
      Objects.requireNonNull(entry);
      Optional<? extends Registry<?>> maybeRegistry;
      if (registryAccess != null) {
         maybeRegistry = registryAccess.lookup(tagKey.registry());
      } else {
         maybeRegistry = BuiltInRegistries.REGISTRY.getOptional(tagKey.registry().identifier());
      }

      if (maybeRegistry.isPresent() && tagKey.isFor(maybeRegistry.get().key())) {
         Registry<T> registry = (Registry<T>)maybeRegistry.get();
         Optional<ResourceKey<T>> maybeKey = registry.getResourceKey(entry);
         if (maybeKey.isPresent()) {
            return registry.getOrThrow(maybeKey.get()).is(tagKey);
         }
      }

      return false;
   }
}
