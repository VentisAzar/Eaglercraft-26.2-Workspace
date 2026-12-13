package net.fabricmc.fabric.mixin.datagen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Arrays;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.fabricmc.fabric.impl.datagen.TagAliasGenerator;
import net.fabricmc.fabric.impl.datagen.TagBuilderHooks;
import net.fabricmc.fabric.impl.tag.TagFileHooks;
import net.minecraft.core.Registry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.PackOutput.PathProvider;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagBuilder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TagsProvider.class)
public class TagsProviderMixin<T> {
   @Shadow
   @Final
   protected ResourceKey<? extends Registry<T>> registryKey;
   @Unique
   private PathProvider tagAliasPathResolver;

   @Inject(
      method = "<init>(Lnet/minecraft/data/PackOutput;Lnet/minecraft/resources/ResourceKey;Ljava/util/concurrent/CompletableFuture;Ljava/util/concurrent/CompletableFuture;)V",
      at = @At("RETURN")
   )
   private void initPathResolver(
      PackOutput output,
      ResourceKey<? extends Registry<T>> registryRef,
      CompletableFuture<?> registriesFuture,
      CompletableFuture<?> parentTagLookupFuture,
      CallbackInfo info
   ) {
      this.tagAliasPathResolver = output.createPathProvider(Target.DATA_PACK, TagAliasGenerator.getDirectory(registryRef));
   }

   @ModifyArg(
      method = "lambda$run$5",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/data/DataProvider;saveStable(Lnet/minecraft/data/CachedOutput;Lnet/minecraft/core/HolderLookup$Provider;Lcom/mojang/serialization/Codec;Ljava/lang/Object;Ljava/nio/file/Path;)Ljava/util/concurrent/CompletableFuture;"
      ),
      index = 3
   )
   private T addRemove(T value, @Local(name = "builder") TagBuilder builder) {
      ((TagFileHooks)value).fabric_setRemove(((TagBuilderHooks)builder).fabric_getRemove());
      return value;
   }

   @ModifyArg(method = "lambda$run$5", at = @At(value = "INVOKE", target = "Lnet/minecraft/tags/TagFile;<init>(Ljava/util/List;Z)V"), index = 1)
   private boolean addReplaced(boolean replaced, @Local(name = "builder") TagBuilder builder) {
      return ((TagBuilderHooks)builder).fabric_isReplaced();
   }

   @WrapOperation(
      method = "lambda$run$2",
      at = @At(
         value = "INVOKE",
         target = "Ljava/util/concurrent/CompletableFuture;allOf([Ljava/util/concurrent/CompletableFuture;)Ljava/util/concurrent/CompletableFuture;"
      )
   )
   private CompletableFuture<Void> addTagAliasGroupBuilders(
      CompletableFuture<?>[] cfs, Operation<CompletableFuture<Void>> original, @Local(argsOnly = true) CachedOutput cache
   ) {
      if (!(this instanceof FabricTagsProvider)) {
         return (CompletableFuture<Void>)original.call(new Object[]{cfs});
      }

      Map<Identifier, FabricTagsProvider<T>.AliasGroupBuilder> builders = ((FabricTagsProvider)this).getAliasGroupBuilders();
      CompletableFuture<?>[] newFutures = Arrays.copyOf(cfs, cfs.length + builders.size());
      int index = cfs.length;

      for (Entry<Identifier, FabricTagsProvider<T>.AliasGroupBuilder> entry : builders.entrySet()) {
         newFutures[index++] = TagAliasGenerator.writeTagAlias(cache, this.tagAliasPathResolver, this.registryKey, entry.getKey(), entry.getValue().getTags());
      }

      return (CompletableFuture<Void>)original.call(new Object[]{newFutures});
   }
}
