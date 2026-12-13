package net.fabricmc.fabric.impl.tag;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.DataResult.Error;
import com.mojang.serialization.DataResult.Success;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.RegistryAccess.RegistryEntry;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StrictJsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TagAliasLoader extends SimpleReloadListener<Map<ResourceKey<? extends Registry<?>>, List<TagAliasLoader.Data>>> {
   public static final Identifier ID = Identifier.fromNamespaceAndPath("fabric-tag-api-v1", "tag_alias_groups");
   private static final Logger LOGGER = LoggerFactory.getLogger("fabric-tag-api-v1");

   protected Map<ResourceKey<? extends Registry<?>>, List<TagAliasLoader.Data>> prepare(SharedState state) {
      Map<ResourceKey<? extends Registry<?>>, List<TagAliasLoader.Data>> dataByRegistry = new HashMap<>();
      Provider registries = (Provider)state.get(ResourceLoader.REGISTRY_LOOKUP_KEY);
      Iterator<ResourceKey<? extends Registry<?>>> registryIterator = registries.listRegistryKeys().iterator();

      while (registryIterator.hasNext()) {
         ResourceKey<? extends Registry<?>> resourceKey = registryIterator.next();
         FileToIdConverter fileToIdConverter = FileToIdConverter.json(getDirectory(resourceKey));

         for (Entry<Identifier, Resource> entry : fileToIdConverter.listMatchingResources(state.resourceManager()).entrySet()) {
            Identifier resourcePath = entry.getKey();
            Identifier groupId = fileToIdConverter.fileToId(resourcePath);

            try (Reader reader = entry.getValue().openAsReader()) {
               JsonElement json = StrictJsonParser.parse(reader);
               Codec<TagAliasGroup<Object>> codec = TagAliasGroup.codec(resourceKey);
               switch (codec.parse(JsonOps.INSTANCE, json)) {
                  case Success var16:
                     Success var10000 = var16;

                     try {
                        var27 = var10000.value();
                     } catch (Throwable var22) {
                        throw new MatchException(var22.toString(), var22);
                     }

                     TagAliasGroup var25 = (TagAliasGroup)var27;
                     TagAliasGroup<Object> group = var25;
                     var10000 = var16;

                     try {
                        var10000.lifecycle();
                     } catch (Throwable var21) {
                        throw new MatchException(var21.toString(), var21);
                     }

                     TagAliasLoader.Data data = new TagAliasLoader.Data(groupId, group);
                     dataByRegistry.computeIfAbsent(resourceKey, key -> new ArrayList<>()).add(data);
                     break;
                  case Error<?> error:
                     LOGGER.error("[Fabric] Couldn't parse tag alias group file '{}' from '{}': {}", new Object[]{groupId, resourcePath, error.message()});
                     break;
                  default:
                     throw new MatchException(null, null);
               }
            } catch (IOException | JsonParseException e) {
               LOGGER.error("[Fabric] Couldn't parse tag alias group file '{}' from '{}'", new Object[]{groupId, resourcePath, e});
            }
         }
      }

      return dataByRegistry;
   }

   private static String getDirectory(ResourceKey<? extends Registry<?>> resourceKey) {
      String directory = "fabric/tag_alias/";
      Identifier registryId = resourceKey.identifier();
      if (!"minecraft".equals(registryId.getNamespace())) {
         directory = directory + registryId.getNamespace() + "/";
      }

      return directory + registryId.getPath();
   }

   protected void apply(Map<ResourceKey<? extends Registry<?>>, List<TagAliasLoader.Data>> prepared, SharedState state) {
      for (Entry<ResourceKey<? extends Registry<?>>, List<TagAliasLoader.Data>> entry : prepared.entrySet()) {
         Map<TagKey<?>, Set<TagKey<?>>> groupsByTag = new HashMap<>();

         for (TagAliasLoader.Data data : entry.getValue()) {
            Set<TagKey<?>> group = new HashSet<>(data.group.tags());

            for (TagKey<?> tag : data.group.tags()) {
               Set<TagKey<?>> oldGroup = groupsByTag.get(tag);
               if (oldGroup != null) {
                  group.addAll(oldGroup);

                  for (TagKey<?> other : oldGroup) {
                     groupsByTag.put(other, group);
                  }
               }

               groupsByTag.put(tag, group);
            }
         }

         groupsByTag.values().removeIf(tags -> tags.size() == 1);
         RegistryLookup<?> lookup = ((Provider)state.get(ResourceLoader.REGISTRY_LOOKUP_KEY)).lookupOrThrow(entry.getKey());
         if (!(lookup instanceof TagAliasEnabledRegistryLookup aliasLookup)) {
            throw new ClassCastException(
               "[Fabric] Couldn't apply tag aliases to registry lookup %s (%s) since it doesn't implement TagAliasEnabledRegistryLookup"
                  .formatted(lookup, entry.getKey().identifier())
            );
         }

         aliasLookup.fabric_loadTagAliases(groupsByTag);
      }
   }

   public static <T> void applyToDynamicRegistries(LayeredRegistryAccess<T> registries, T phase) {
      Iterator<RegistryEntry<?>> registryEntries = registries.getLayer(phase).registries().iterator();

      while (registryEntries.hasNext()) {
         Registry<?> registry = registryEntries.next().value();
         if (!(registry instanceof MappedRegistryExtension extension)) {
            throw new ClassCastException(
               "[Fabric] Couldn't apply pending tag aliases to registry %s (%s) since it doesn't implement MappedRegistryExtension"
                  .formatted(registry, registry.getClass().getName())
            );
         }

         extension.fabric_applyPendingTagAliases();
         extension.fabric_refreshTags();
      }
   }

   protected record Data(Identifier groupId, TagAliasGroup<?> group) {
   }
}
