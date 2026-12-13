package net.fabricmc.fabric.mixin.tag;

import com.google.common.collect.Sets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.impl.tag.MappedRegistryExtension;
import net.fabricmc.fabric.impl.tag.TagAliasEnabledRegistryLookup;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.MappedRegistry.TagSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MappedRegistry.class)
abstract class MappedRegistryMixin<T> implements MappedRegistryExtension, TagAliasEnabledRegistryLookup {
   @Unique
   private static final Logger LOGGER = LoggerFactory.getLogger("fabric-tag-api-v1");
   @Unique
   private Map<TagKey<?>, Set<TagKey<?>>> pendingTagAliasGroups;
   @Shadow
   @Final
   private ResourceKey<? extends Registry<T>> key;
   @Shadow
   private TagSet<T> allTags;

   @Shadow
   protected abstract Named<T> createTag(TagKey<T> var1);

   @Shadow
   protected abstract void refreshTagsInHolders();

   @Shadow
   public abstract ResourceKey<? extends Registry<T>> key();

   @Override
   public void fabric_loadTagAliases(Map<TagKey<?>, Set<TagKey<?>>> aliasGroups) {
      this.pendingTagAliasGroups = aliasGroups;
   }

   @Override
   public void fabric_applyPendingTagAliases() {
      if (this.pendingTagAliasGroups != null) {
         Set<Set<TagKey<?>>> uniqueAliasGroups = Sets.newIdentityHashSet();
         uniqueAliasGroups.addAll(this.pendingTagAliasGroups.values());

         for (Set<TagKey<?>> aliasGroup : uniqueAliasGroups) {
            Set<Holder<T>> entries = Sets.newIdentityHashSet();

            for (TagKey<?> tag : aliasGroup) {
               Named<T> entryList = (Named<T>)this.allTags.get(tag).orElse(null);
               if (entryList != null) {
                  entries.addAll(entryList.contents);
               } else {
                  LOGGER.info(
                     "[Fabric] Creating a new empty tag {} for unknown tag used in a tag alias group in {}", tag.location(), tag.registry().identifier()
                  );
                  Map<TagKey<T>, Named<T>> tagMap = ((MappedRegistryTagSet2Accessor)this.allTags).fabric_getTagMap();
                  if (!(tagMap instanceof HashMap)) {
                     tagMap = new HashMap<>(tagMap);
                     ((MappedRegistryTagSet2Accessor)this.allTags).fabric_setTagMap(tagMap);
                  }

                  tagMap.put((TagKey<T>)tag, this.createTag((TagKey<T>)tag));
               }
            }

            List<Holder<T>> entriesAsList = List.copyOf(entries);

            for (TagKey<?> tag : aliasGroup) {
               Named<T> entryList = (Named<T>)this.allTags.get(tag).orElseThrow();
               entryList.contents = entriesAsList;
            }
         }

         LOGGER.debug("[Fabric] Loaded {} tag alias groups for {}", uniqueAliasGroups.size(), this.key.identifier());
         this.pendingTagAliasGroups = null;
      }
   }

   @Override
   public void fabric_refreshTags() {
      this.refreshTagsInHolders();
   }
}
