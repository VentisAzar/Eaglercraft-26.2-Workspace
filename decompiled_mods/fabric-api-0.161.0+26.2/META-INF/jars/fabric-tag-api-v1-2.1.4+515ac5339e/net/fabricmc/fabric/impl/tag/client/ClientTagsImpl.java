package net.fabricmc.fabric.impl.tag.client;

import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

public class ClientTagsImpl {
   private static final Map<TagKey<?>, ClientTagsLoader.LoadedTag> LOCAL_TAG_HIERARCHY = new ConcurrentHashMap<>();

   public static <T> boolean isInWithLocalFallback(TagKey<T> tagKey, Holder<T> holder) {
      return isInWithLocalFallback(tagKey, holder, new HashSet<>());
   }

   private static <T> boolean isInWithLocalFallback(TagKey<T> tagKey, Holder<T> holder, Set<TagKey<T>> checked) {
      if (checked.contains(tagKey)) {
         return false;
      }

      checked.add(tagKey);
      Optional<? extends Registry<T>> maybeRegistry = getRegistry(tagKey);
      if (maybeRegistry.isPresent() && maybeRegistry.get().get(tagKey).isPresent()) {
         return holder.is(tagKey);
      }

      if (holder.unwrapKey().isEmpty()) {
         return false;
      }

      ClientTagsLoader.LoadedTag loadedTag = getOrCreatePartiallySyncedTag(tagKey);
      Identifier id = ((ResourceKey)holder.unwrapKey().get()).identifier();
      if (loadedTag.removeIds().contains(id)) {
         return false;
      }

      if (loadedTag.immediateChildIds().contains(id)) {
         return true;
      }

      for (TagKey<?> key : loadedTag.immediateChildTags()) {
         if (isInWithLocalFallback((TagKey<T>)key, holder, checked)) {
            return true;
         }

         checked.add((TagKey<T>)key);
      }

      return false;
   }

   public static <T> Optional<? extends Registry<T>> getRegistry(TagKey<T> tagKey) {
      Objects.requireNonNull(tagKey);
      if (Minecraft.getInstance() != null && Minecraft.getInstance().level != null && Minecraft.getInstance().level.registryAccess() != null) {
         Optional<? extends Registry<T>> maybeRegistry = Minecraft.getInstance().level.registryAccess().lookup(tagKey.registry());
         if (maybeRegistry.isPresent()) {
            return maybeRegistry;
         }
      }

      return BuiltInRegistries.REGISTRY.getOptional(tagKey.registry().identifier());
   }

   public static <T> Optional<Holder<T>> getHolder(TagKey<T> tagKey, T entry) {
      Optional<? extends Registry<?>> maybeRegistry = getRegistry(tagKey);
      if (!maybeRegistry.isEmpty() && tagKey.isFor(maybeRegistry.get().key())) {
         Registry<T> registry = (Registry<T>)maybeRegistry.get();
         Optional<ResourceKey<T>> maybeKey = registry.getResourceKey(entry);
         return maybeKey.map(registry::getOrThrow);
      } else {
         return Optional.empty();
      }
   }

   public static ClientTagsLoader.LoadedTag getOrCreatePartiallySyncedTag(TagKey<?> tagKey) {
      ClientTagsLoader.LoadedTag loadedTag = LOCAL_TAG_HIERARCHY.get(tagKey);
      if (loadedTag == null) {
         loadedTag = ClientTagsLoader.loadTag(tagKey);
         LOCAL_TAG_HIERARCHY.put(tagKey, loadedTag);
      }

      return loadedTag;
   }
}
