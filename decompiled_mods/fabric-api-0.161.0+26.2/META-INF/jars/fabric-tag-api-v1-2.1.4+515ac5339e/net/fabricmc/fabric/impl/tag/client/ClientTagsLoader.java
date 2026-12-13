package net.fabricmc.fabric.impl.tag.client;

import com.google.gson.JsonElement;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagFile;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagEntry.Lookup;
import net.minecraft.util.StrictJsonParser;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClientTagsLoader {
   private static final Logger LOGGER = LoggerFactory.getLogger("fabric-client-tags-api-v1");

   public static ClientTagsLoader.LoadedTag loadTag(final TagKey<?> tagKey) {
      HashSet<TagEntry> values = new HashSet<>();
      HashSet<TagEntry> remove = new HashSet<>();

      for (Path tagPath : getTagFiles(tagKey.registry(), tagKey.location())) {
         try (BufferedReader tagReader = Files.newBufferedReader(tagPath)) {
            JsonElement jsonElement = StrictJsonParser.parse(tagReader);
            TagFile maybeTagFile = (TagFile)TagFile.CODEC.parse(new Dynamic(JsonOps.INSTANCE, jsonElement)).result().orElse(null);
            if (maybeTagFile != null) {
               if (maybeTagFile.replace()) {
                  values.clear();
                  remove.clear();
               }

               values.addAll(maybeTagFile.entries());
               remove.addAll(maybeTagFile.remove());
            }
         } catch (IOException e) {
            LOGGER.error("Error loading tag: {}", tagKey, e);
         }
      }

      HashSet<Identifier> completeIds = new HashSet<>();
      HashSet<Identifier> removeIds = new HashSet<>();
      final HashSet<Identifier> immediateChildIds = new HashSet<>();
      final HashSet<TagKey<?>> immediateChildTags = new HashSet<>();

      for (TagEntry tagEntry : values) {
         tagEntry.build(new Lookup<Identifier>() {
            public Identifier element(Identifier id, boolean required) {
               immediateChildIds.add(id);
               return id;
            }

            public @Nullable Collection<Identifier> tag(Identifier id) {
               TagKey<?> tag = TagKey.create(tagKey.registry(), id);
               immediateChildTags.add(tag);
               return ClientTagsImpl.getOrCreatePartiallySyncedTag(tag).completeIds;
            }
         }, id -> {
            removeIds.remove(id);
            completeIds.add(id);
         });
      }

      for (TagEntry removeEntry : remove) {
         removeEntry.build(new Lookup<Identifier>() {
            public Identifier element(Identifier id, boolean required) {
               return id;
            }

            public @Nullable Collection<Identifier> tag(Identifier id) {
               TagKey<?> tag = TagKey.create(tagKey.registry(), id);
               return ClientTagsImpl.getOrCreatePartiallySyncedTag(tag).removeIds;
            }
         }, id -> {
            completeIds.remove(id);
            removeIds.add(id);
         });
      }

      immediateChildTags.remove(tagKey);
      return new ClientTagsLoader.LoadedTag(
         Collections.unmodifiableSet(completeIds),
         Collections.unmodifiableSet(removeIds),
         Collections.unmodifiableSet(immediateChildTags),
         Collections.unmodifiableSet(immediateChildIds)
      );
   }

   private static HashSet<Path> getTagFiles(ResourceKey<? extends Registry<?>> resourceKey, Identifier identifier) {
      return getTagFiles(Registries.tagsDirPath(resourceKey), identifier);
   }

   private static HashSet<Path> getTagFiles(String tagType, Identifier identifier) {
      String tagFile = "data/%s/%s/%s.json".formatted(identifier.getNamespace(), tagType, identifier.getPath());
      return getResourcePaths(tagFile);
   }

   private static HashSet<Path> getResourcePaths(String path) {
      HashSet<Path> out = new HashSet<>();

      for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
         mod.findPath(path).ifPresent(out::add);
      }

      return out;
   }

   public record LoadedTag(Set<Identifier> completeIds, Set<Identifier> removeIds, Set<TagKey<?>> immediateChildTags, Set<Identifier> immediateChildIds) {
   }
}
