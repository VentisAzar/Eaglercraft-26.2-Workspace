package net.fabricmc.fabric.mixin.client.model.loading;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.io.Reader;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedModelDeserializer;
import net.fabricmc.fabric.impl.client.model.loading.BakedModelsHooks;
import net.fabricmc.fabric.impl.client.model.loading.ModelLoadingEventDispatcher;
import net.fabricmc.fabric.impl.client.model.loading.ModelLoadingPluginManager;
import net.minecraft.client.resources.model.ModelDiscovery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.BlockStateModelLoader.LoadedModels;
import net.minecraft.client.resources.model.ClientItemInfoLoader.LoadedClientInfos;
import net.minecraft.client.resources.model.ModelBakery.BakingResult;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModelManager.class)
abstract class ModelManagerMixin implements FabricModelManager {
   @Unique
   private volatile @Nullable CompletableFuture<ModelLoadingEventDispatcher> eventDispatcherFuture;
   @Unique
   private @Nullable Map<ExtraModelKey<?>, ?> extraModels;

   @Override
   public <T> @Nullable T getModel(ExtraModelKey<T> key) {
      return (T)(this.extraModels == null ? null : this.extraModels.get(key));
   }

   @Inject(method = "reload", at = @At("HEAD"))
   private void onHeadReload(
      SharedState sharedState,
      Executor prepareExecutor,
      PreparationBarrier synchronizer,
      Executor applyExecutor,
      CallbackInfoReturnable<CompletableFuture<Void>> cir
   ) {
      this.eventDispatcherFuture = ModelLoadingPluginManager.preparePlugins(sharedState, prepareExecutor)
         .thenApplyAsync(ModelLoadingEventDispatcher::new, prepareExecutor);
   }

   @ModifyReturnValue(method = "reload", at = @At("RETURN"))
   private CompletableFuture<Void> resetEventDispatcherFuture(CompletableFuture<Void> future) {
      return future.thenApplyAsync(v -> {
         this.eventDispatcherFuture = null;
         return (Void)v;
      });
   }

   @ModifyExpressionValue(
      method = "reload",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/model/ModelManager;loadBlockModels(Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"
      )
   )
   private CompletableFuture<Map<Identifier, UnbakedModel>> hookModels(CompletableFuture<Map<Identifier, UnbakedModel>> modelsFuture) {
      return modelsFuture.thenCombine(
         this.eventDispatcherFuture, (models, eventDispatcher) -> eventDispatcher.modifyModelsOnLoad((Map<Identifier, UnbakedModel>)models)
      );
   }

   @ModifyExpressionValue(
      method = "reload",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/model/BlockStateModelLoader;loadBlockStates(Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"
      )
   )
   private CompletableFuture<LoadedModels> hookBlockStateModels(CompletableFuture<LoadedModels> modelsFuture) {
      return modelsFuture.thenCombine(this.eventDispatcherFuture, (models, eventDispatcher) -> eventDispatcher.modifyBlockModelsOnLoad(models));
   }

   @ModifyArg(
      method = "reload",
      at = @At(
         value = "INVOKE",
         target = "Ljava/util/concurrent/CompletableFuture;thenApplyAsync(Ljava/util/function/Function;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;",
         ordinal = 0
      ),
      index = 0
   )
   private Function<Void, ?> hookModelCollect(Function<Void, CompletableFuture<?>> function) {
      return this.withModelDispatcher(function);
   }

   @ModifyArg(
      method = "reload",
      at = @At(
         value = "INVOKE",
         target = "Ljava/util/concurrent/CompletableFuture;thenComposeAsync(Ljava/util/function/Function;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;",
         ordinal = 0
      ),
      index = 0
   )
   private Function<Void, CompletableFuture<?>> hookModelBaking(Function<Void, CompletableFuture<?>> function) {
      return this.withModelDispatcher(function);
   }

   @Unique
   private <T, R> Function<T, R> withModelDispatcher(Function<T, R> function) {
      CompletableFuture<ModelLoadingEventDispatcher> future = this.eventDispatcherFuture;
      return future == null ? function : x -> {
         ModelLoadingEventDispatcher.CURRENT.set(future.join());

         try {
            return function.apply(x);
         } finally {
            ModelLoadingEventDispatcher.CURRENT.remove();
         }
      };
   }

   @Inject(
      method = "discoverModelDependencies",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/ModelDiscovery;resolve()Ljava/util/Map;")
   )
   private static void resolveExtraModels(
      Map<Identifier, UnbakedModel> modelMap,
      LoadedModels stateDefinition,
      LoadedClientInfos loadedClientInfos,
      CallbackInfoReturnable<?> cir,
      @Local(name = "result") ModelDiscovery result
   ) {
      ModelLoadingEventDispatcher eventDispatcher = ModelLoadingEventDispatcher.CURRENT.get();
      if (eventDispatcher != null) {
         eventDispatcher.getExtraModels().values().forEach(result::addRoot);
      }
   }

   @Inject(method = "apply", at = @At("RETURN"))
   private void onReturnUpload(CallbackInfo ci, @Local(name = "bakedModels") BakingResult bakedModels) {
      this.extraModels = ((BakedModelsHooks)bakedModels).fabric_getExtraModels();
   }

   @Redirect(
      method = "lambda$loadBlockModels$2(Ljava/util/Map$Entry;)Lcom/mojang/datafixers/util/Pair;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/model/cuboid/CuboidModel;fromStream(Ljava/io/Reader;)Lnet/minecraft/client/resources/model/cuboid/CuboidModel;"
      )
   )
   private static CuboidModel cancelVanillaDeserialize(Reader reader) {
      return null;
   }

   @ModifyArg(
      method = "lambda$loadBlockModels$2(Ljava/util/Map$Entry;)Lcom/mojang/datafixers/util/Pair;",
      at = @At(value = "INVOKE", target = "Lcom/mojang/datafixers/util/Pair;of(Ljava/lang/Object;Ljava/lang/Object;)Lcom/mojang/datafixers/util/Pair;"),
      index = 1
   )
   private static Object actuallyDeserializeModel(Object originalModel, @Local(name = "reader") Reader reader) {
      return UnbakedModelDeserializer.deserialize(reader);
   }
}
