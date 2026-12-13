package net.fabricmc.fabric.mixin.tag;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Either;
import java.util.List;
import java.util.Map;
import java.util.SequencedSet;
import java.util.function.Consumer;
import net.fabricmc.fabric.impl.tag.TagRemovalInternals;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagFile;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.tags.TagEntry.Lookup;
import net.minecraft.tags.TagLoader.ElementLookup;
import net.minecraft.tags.TagLoader.EntryWithSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TagLoader.class)
public class TagLoaderMixin {
   @Inject(method = "load", at = @At(value = "INVOKE", target = "Ljava/util/List;clear()V"))
   private void removeTagRemovalReferenceOnReplace(
      ResourceManager resourceManager, CallbackInfoReturnable<Map<Identifier, List<EntryWithSource>>> cir, @Local(name = "id") Identifier id
   ) {
      TagRemovalInternals.removeTagRemovalReference(id);
   }

   @Inject(method = "load", at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V", shift = Shift.AFTER))
   private void loadRemoveEntries(
      ResourceManager resourceManager,
      CallbackInfoReturnable<Map<Identifier, List<EntryWithSource>>> cir,
      @Local(name = "id") Identifier id,
      @Local(name = "parsedContents") TagFile parsedContents,
      @Local(name = "sourceId") String sourceId
   ) {
      for (TagEntry entry : parsedContents.remove()) {
         EntryWithSource entryWithSource = new EntryWithSource(entry, sourceId);
         TagRemovalInternals.addRemoveEntry(id, entryWithSource);
      }

      TagRemovalInternals.addTagSource(id, sourceId);
   }

   @WrapOperation(
      method = "lambda$build$1",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/tags/TagLoader;tryBuildTag(Lnet/minecraft/tags/TagEntry$Lookup;Ljava/util/List;)Lcom/mojang/datafixers/util/Either;"
      )
   )
   private <T> Either<List<EntryWithSource>, List<T>> scopeIdToTryBuildTag(
      TagLoader<T> instance,
      Lookup<T> lookup,
      List<EntryWithSource> entries,
      Operation<Either<List<EntryWithSource>, List<T>>> original,
      @Local(argsOnly = true) Identifier id
   ) {
      return ScopedValue.where(TagRemovalInternals.TAG_ID_SCOPED_VALUE, id).call(() -> (Either)original.call(new Object[]{instance, lookup, entries}));
   }

   @ModifyArg(method = "lambda$build$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/tags/TagLoader$SortingEntry;<init>(Ljava/util/List;)V"))
   private static List<EntryWithSource> addTagRemovalReferencesToDependencySorter(List<EntryWithSource> entries, @Local(argsOnly = true) Identifier id) {
      return TagRemovalInternals.mergeAddedAndRemovedEntries(id, entries);
   }

   @WrapOperation(
      method = "tryBuildTag",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/tags/TagEntry;build(Lnet/minecraft/tags/TagEntry$Lookup;Ljava/util/function/Consumer;)Z")
   )
   private <T> boolean removeEntriesFromTags(
      TagEntry instance,
      Lookup<T> lookup,
      Consumer<T> output,
      Operation<Boolean> original,
      @Local(name = "values") SequencedSet<T> values,
      @Local(name = "entry") EntryWithSource entry
   ) {
      if (TagRemovalInternals.isEntryRemove(entry)) {
         instance.build(lookup, values::remove);
         return true;
      } else {
         return (Boolean)original.call(new Object[]{instance, lookup, output});
      }
   }

   @Inject(method = "build", at = @At("RETURN"))
   private <T> void removeTagRemovalReferencesWhenFinished(
      Map<Identifier, List<EntryWithSource>> builders, CallbackInfoReturnable<Map<Identifier, List<T>>> cir
   ) {
      TagRemovalInternals.removeTagRemovalReferences();
   }

   @WrapOperation(
      method = "loadTagsForRegistry(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/core/WritableRegistry;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/tags/TagLoader;loadTagsForRegistry(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/tags/TagLoader$ElementLookup;)Ljava/util/Map;"
      )
   )
   private static <T> Map<TagKey<T>, List<Holder<T>>> loadTagsForRegistry(
      ResourceManager manager,
      ResourceKey<? extends Registry<T>> registryKey,
      ElementLookup<Holder<T>> lookup,
      Operation<Map<TagKey<T>, List<Holder<T>>>> original,
      @Local(argsOnly = true) WritableRegistry<T> registry
   ) {
      Map<TagKey<T>, List<Holder<T>>> tags = (Map<TagKey<T>, List<Holder<T>>>)original.call(new Object[]{manager, registryKey, lookup});
      registry.bindTags(tags);
      return tags;
   }
}
