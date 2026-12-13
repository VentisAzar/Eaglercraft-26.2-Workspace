package com.finndog.moogs_structures.mixins.resources;

import com.finndog.moogs_structures.MoogsStructuresCommon;
import com.finndog.moogs_structures.config.ReplaceVanillaManager;
import com.finndog.moogs_structures.replacement.ReplacementAliases;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.tags.TagLoader.ElementLookup;
import net.minecraft.tags.TagLoader.EntryWithSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TagLoader.class)
public class TagLoaderMixin {
   @Shadow
   @Final
   private String directory;
   @Shadow
   @Final
   private ElementLookup<Object> elementLookup;
   @Unique
   private Map<List<?>, List<Identifier>> moogs_structures_replacedByList;
   @Unique
   private Map<Identifier, List<Identifier>> moogs_structures_replacedByTag;

   @Redirect(
      method = "load(Lnet/minecraft/server/packs/resources/ResourceManager;)Ljava/util/Map;",
      at = @At(value = "INVOKE", target = "Ljava/util/List;clear()V")
   )
   private void moogs_structures_rememberReplaced(List<EntryWithSource> entries) {
      if (moogs_structures_isStructureLoader(this.directory)) {
         if (this.moogs_structures_replacedByList == null) {
            this.moogs_structures_replacedByList = new IdentityHashMap<>();
         }

         List<Identifier> replaced = this.moogs_structures_replacedByList.computeIfAbsent(entries, k -> new ArrayList<>());

         for (EntryWithSource entry : entries) {
            TagEntryAccessor tagEntry = (TagEntryAccessor)entry.entry();
            if (!tagEntry.moogs_structures_isTag()) {
               replaced.add(tagEntry.moogs_structures_getId());
            }
         }
      }

      entries.clear();
   }

   @Inject(method = "load(Lnet/minecraft/server/packs/resources/ResourceManager;)Ljava/util/Map;", at = @At("RETURN"))
   private void moogs_structures_keyReplacedByTag(ResourceManager resourceManager, CallbackInfoReturnable<Map<Identifier, List<EntryWithSource>>> cir) {
      if (this.moogs_structures_replacedByList != null) {
         Map<Identifier, List<Identifier>> byTag = new HashMap<>();
         ((Map)cir.getReturnValue()).forEach((tag, entries) -> {
            List<Identifier> replaced = this.moogs_structures_replacedByList.get(entries);
            if (replaced != null && !replaced.isEmpty()) {
               byTag.put(tag, replaced);
            }
         });
         this.moogs_structures_replacedByList = null;
         this.moogs_structures_replacedByTag = byTag;
      }
   }

   @Inject(method = "build(Ljava/util/Map;)Ljava/util/Map;", at = @At("HEAD"))
   private void moogs_structures_refreshAliases(Map<Identifier, List<EntryWithSource>> entries, CallbackInfoReturnable<Map<Identifier, List<Object>>> cir) {
      if (ReplaceVanillaManager.hasAnyBindings() && moogs_structures_isStructureLoader(this.directory)) {
         ReplaceVanillaManager.reloadConfig();
      }
   }

   @Inject(method = "build(Ljava/util/Map;)Ljava/util/Map;", at = @At("RETURN"))
   private void moogs_structures_mirrorTags(Map<Identifier, List<EntryWithSource>> entries, CallbackInfoReturnable<Map<Identifier, List<Object>>> cir) {
      if (ReplacementAliases.hasAny() && moogs_structures_isStructureLoader(this.directory)) {
         ReplacementAliases.Snapshot aliases = ReplacementAliases.snapshot();

         for (Entry<Identifier, List<Object>> tag : ((Map)cir.getReturnValue()).entrySet()) {
            List<Object> holders = tag.getValue();
            Map<Identifier, Object> additions = new LinkedHashMap<>();

            for (Object holder : holders) {
               Identifier id = ((Holder)holder).unwrapKey().<Identifier>map(ResourceKey::identifier).orElse(null);
               if (id != null) {
                  this.moogs_structures_addReplacement(aliases, id, holders, additions);
               }
            }

            int beforeReplaced = additions.size();
            List<Identifier> replaced = this.moogs_structures_replacedByTag != null ? this.moogs_structures_replacedByTag.get(tag.getKey()) : null;
            if (replaced != null && !holders.isEmpty()) {
               for (Identifier id : replaced) {
                  this.moogs_structures_addReplacement(aliases, id, holders, additions);
               }
            }

            if (additions.size() > beforeReplaced) {
               MoogsStructuresCommon.LOGGER
                  .info(
                     "Moogs Structures: another pack replaced structure tag {}; added {} to it anyway",
                     tag.getKey(),
                     List.copyOf(additions.keySet()).subList(beforeReplaced, additions.size())
                  );
            }

            if (!additions.isEmpty()) {
               List<Object> mirrored = new ArrayList<>(holders);
               mirrored.addAll(additions.values());
               tag.setValue(List.copyOf(mirrored));
               MoogsStructuresCommon.LOGGER.debug("Moogs Structures: mirrored {} into structure tag {}", additions.keySet(), tag.getKey());
            }
         }
      }
   }

   private void moogs_structures_addReplacement(
      ReplacementAliases.Snapshot aliases, Identifier vanillaId, Collection<Object> holders, Map<Identifier, Object> additions
   ) {
      Identifier replacementId = aliases.forVanilla(vanillaId)
         .filter(r -> r.options().mirrorTags())
         .map(ReplaceVanillaManager.Replacement::replacementStructure)
         .orElse(null);
      if (replacementId != null && !additions.containsKey(replacementId)) {
         Object replacementHolder = this.elementLookup.get(replacementId, false).orElse(null);
         if (replacementHolder != null && !holders.contains(replacementHolder)) {
            additions.put(replacementId, replacementHolder);
         }
      }
   }

   private static boolean moogs_structures_isStructureLoader(String directory) {
      return Registries.tagsDirPath(Registries.STRUCTURE).equals(directory);
   }
}
