package net.fabricmc.fabric.mixin.client.model.loading;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiFunction;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.impl.client.model.loading.BakedModelsHooks;
import net.fabricmc.fabric.impl.client.model.loading.ModelLoadingEventDispatcher;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel.UnbakedRoot;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModel.BakingContext;
import net.minecraft.client.renderer.item.ItemModel.Unbaked;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.ModelBakery.BakingResult;
import net.minecraft.client.resources.model.ModelBakery.ModelBakerImpl;
import net.minecraft.resources.Identifier;
import net.minecraft.util.thread.ParallelMapTransform;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBakery.class)
abstract class ModelBakeryMixin {
   @Shadow
   @Final
   private static Logger LOGGER;
   @Shadow
   @Final
   private Map<Identifier, ResolvedModel> resolvedModels;
   @Unique
   private @Nullable ModelLoadingEventDispatcher fabric_eventDispatcher;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void onReturnInit(CallbackInfo ci) {
      this.fabric_eventDispatcher = ModelLoadingEventDispatcher.CURRENT.get();
   }

   @ModifyArg(
      method = "bakeModels",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/thread/ParallelMapTransform;schedule(Ljava/util/Map;Ljava/util/function/BiFunction;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;",
         ordinal = 0
      ),
      index = 1
   )
   private BiFunction<BlockState, UnbakedRoot, BlockStateModel> hookBlockModelBake(BiFunction<BlockState, UnbakedRoot, BlockStateModel> bifunction) {
      return this.fabric_eventDispatcher == null ? bifunction : (state, unbakedModel) -> {
         ModelLoadingEventDispatcher.CURRENT.set(this.fabric_eventDispatcher);
         BlockStateModel model = bifunction.apply(state, unbakedModel);
         ModelLoadingEventDispatcher.CURRENT.remove();
         return model;
      };
   }

   @ModifyReturnValue(method = "bakeModels", at = @At("RETURN"))
   private CompletableFuture<BakingResult> withExtraModels(
      CompletableFuture<BakingResult> models, @Local(argsOnly = true) Executor executor, @Local(name = "baker") ModelBakerImpl baker
   ) {
      if (this.fabric_eventDispatcher == null) {
         return models;
      }

      CompletableFuture<Map<ExtraModelKey<?>, Object>> extraModels = ParallelMapTransform.schedule(
         this.fabric_eventDispatcher.getExtraModels(), (key, model) -> {
            try {
               return model.bake(baker);
            } catch (Exception e) {
               LOGGER.warn("Unable to bake extra model: '{}'", key, e);
               return null;
            }
         }, executor
      );
      return models.thenCombine(extraModels, (res, extra) -> {
         ((BakedModelsHooks)res).fabric_setExtraModels((Map<ExtraModelKey<?>, ?>)extra);
         return (BakingResult)res;
      });
   }

   @WrapOperation(
      method = "lambda$bakeModels$0",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel$UnbakedRoot;bake(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/client/resources/model/ModelBaker;)Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;"
      )
   )
   private static BlockStateModel wrapBlockModelBake(UnbakedRoot unbakedModel, BlockState state, ModelBaker baker, Operation<BlockStateModel> operation) {
      ModelLoadingEventDispatcher eventDispatcher = ModelLoadingEventDispatcher.CURRENT.get();
      return eventDispatcher == null
         ? (BlockStateModel)operation.call(new Object[]{unbakedModel, state, baker})
         : eventDispatcher.modifyBlockModel(unbakedModel, state, baker, operation);
   }

   @WrapOperation(
      method = "lambda$bakeModels$1",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/item/ItemModel$Unbaked;bake(Lnet/minecraft/client/renderer/item/ItemModel$BakingContext;Lorg/joml/Matrix4fc;)Lnet/minecraft/client/renderer/item/ItemModel;"
      )
   )
   private ItemModel wrapItemModelBake(
      Unbaked unbakedModel, BakingContext bakeContext, Matrix4fc transformation, Operation<ItemModel> operation, @Local(argsOnly = true) Identifier itemId
   ) {
      return this.fabric_eventDispatcher == null
         ? (ItemModel)operation.call(new Object[]{unbakedModel, bakeContext, transformation})
         : this.fabric_eventDispatcher.modifyItemModel(unbakedModel, itemId, bakeContext, transformation, operation);
   }
}
