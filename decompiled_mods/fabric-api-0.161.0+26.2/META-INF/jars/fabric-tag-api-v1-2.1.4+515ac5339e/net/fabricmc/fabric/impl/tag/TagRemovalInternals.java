package net.fabricmc.fabric.impl.tag;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.tag.v1.FabricTagFile;
import net.fabricmc.fabric.mixin.tag.TagEntryAccessor;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagFile;
import net.minecraft.tags.TagLoader.EntryWithSource;

public class TagRemovalInternals {
   public static final ScopedValue<Identifier> TAG_ID_SCOPED_VALUE = ScopedValue.newInstance();
   private static final ThreadLocal<Map<Identifier, List<String>>> TAG_SOURCE_ORDER = ThreadLocal.withInitial(HashMap::new);
   private static final ThreadLocal<Map<Identifier, List<EntryWithSource>>> REMOVE_ENTRIES = ThreadLocal.withInitial(HashMap::new);

   public static Codec<TagFile> modifyTagFileCodec(Codec<TagFile> originalCodec) {
      return RecordCodecBuilder.create(
         i -> i.group(
               MapCodec.assumeMapUnsafe(originalCodec).forGetter(Function.identity()),
               TagEntry.CODEC.listOf().lenientOptionalFieldOf("fabric:remove", Collections.emptyList()).forGetter(FabricTagFile::remove)
            )
            .apply(i, (tagFile, remove) -> {
               ((TagFileHooks)tagFile).fabric_setRemove(remove);
               return tagFile;
            })
      );
   }

   public static void addTagSource(Identifier tagId, String source) {
      if (!TAG_SOURCE_ORDER.get().containsKey(tagId)) {
         TAG_SOURCE_ORDER.get().put(tagId, new ArrayList<>());
      }

      TAG_SOURCE_ORDER.get().get(tagId).add(source);
   }

   public static void addRemoveEntry(Identifier tagId, EntryWithSource entry) {
      if (!REMOVE_ENTRIES.get().containsKey(tagId)) {
         REMOVE_ENTRIES.get().put(tagId, new ArrayList<>());
      }

      TagEntryAccessor accessor = (TagEntryAccessor)entry.entry();
      TagEntry optional = accessor.fabric_getTag() ? TagEntry.optionalTag(accessor.fabric_getId()) : TagEntry.optionalElement(accessor.fabric_getId());
      REMOVE_ENTRIES.get().get(tagId).add(new EntryWithSource(optional, entry.source()));
   }

   public static boolean isEntryRemove(EntryWithSource entry) {
      return REMOVE_ENTRIES.get().getOrDefault(TAG_ID_SCOPED_VALUE.get(), Collections.emptyList()).contains(entry);
   }

   public static List<EntryWithSource> mergeAddedAndRemovedEntries(Identifier tagId, List<EntryWithSource> entries) {
      List<EntryWithSource> newEntries = new ArrayList<>();
      if (REMOVE_ENTRIES.get().isEmpty()) {
         return entries;
      }

      for (String sourceId : TAG_SOURCE_ORDER.get().getOrDefault(tagId, Collections.emptyList())) {
         newEntries.addAll(
            Stream.concat(
                  entries.stream().filter(entry -> entry.source().equals(sourceId)),
                  REMOVE_ENTRIES.get().getOrDefault(tagId, Collections.emptyList()).stream().filter(entry -> entry.source().equals(sourceId))
               )
               .toList()
         );
      }

      return newEntries;
   }

   public static void removeTagRemovalReference(Identifier tagKey) {
      TAG_SOURCE_ORDER.get().remove(tagKey);
      REMOVE_ENTRIES.get().remove(tagKey);
   }

   public static void removeTagRemovalReferences() {
      TAG_SOURCE_ORDER.remove();
      REMOVE_ENTRIES.remove();
   }
}
