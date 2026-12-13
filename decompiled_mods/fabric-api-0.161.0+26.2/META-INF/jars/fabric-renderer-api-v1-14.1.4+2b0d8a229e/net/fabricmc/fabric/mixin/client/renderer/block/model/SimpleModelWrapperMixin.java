package net.fabricmc.fabric.mixin.client.renderer.block.model;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadAtlas;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.model.MeshQuadCollection;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimpleModelWrapper.class)
abstract class SimpleModelWrapperMixin implements BlockStateModelPart {
   @Shadow
   @Final
   private QuadCollection quads;
   @Shadow
   @Final
   private boolean useAmbientOcclusion;
   @Unique
   private static final ScopedValue<ModelBaker> MODEL_BAKERY = ScopedValue.newInstance();

   @WrapOperation(
      method = "bake",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/model/SimpleModelWrapper;findNonBlockSprites(Lnet/minecraft/client/resources/model/geometry/QuadCollection;)Lcom/google/common/collect/Multimap;"
      )
   )
   private static @Nullable Multimap<Identifier, Identifier> storeModelBakery(
      QuadCollection geometry, Operation<Multimap<Identifier, Identifier>> original, @Local(argsOnly = true) ModelBaker modelBakery
   ) {
      return ScopedValue.where(MODEL_BAKERY, modelBakery).call(() -> (Multimap)original.call(new Object[]{geometry}));
   }

   @Inject(
      method = "findNonBlockSprites",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/geometry/QuadCollection;getAll()Ljava/util/List;")
   )
   private static void analyzeMesh(
      QuadCollection geometry,
      CallbackInfoReturnable<Multimap<Identifier, Identifier>> cir,
      @Local(name = "forbiddenSprites") LocalRef<Multimap<Identifier, Identifier>> forbiddenSpritesRef
   ) {
      if (MODEL_BAKERY.isBound()) {
         ModelBaker modelBakery = MODEL_BAKERY.get();
         if (geometry instanceof MeshQuadCollection meshQuadCollection) {
            meshQuadCollection.getMesh().forEach(quad -> {
               if (quad.atlas() != QuadAtlas.BLOCK) {
                  Multimap<Identifier, Identifier> forbiddenSprites = (Multimap<Identifier, Identifier>)forbiddenSpritesRef.get();
                  if (forbiddenSprites == null) {
                     forbiddenSprites = HashMultimap.create();
                     forbiddenSpritesRef.set(forbiddenSprites);
                  }

                  TextureAtlasSprite sprite = modelBakery.materials().spriteFinder(quad.atlas()).find(quad);
                  forbiddenSprites.put(sprite.atlasLocation(), sprite.contents().name());
               }
            });
         }
      }
   }

   public void emitQuads(QuadEmitter emitter, Predicate<@Nullable Direction> cullTest) {
      if (this.quads instanceof MeshQuadCollection meshQuadCollection) {
         if (this.useAmbientOcclusion) {
            meshQuadCollection.getMesh().outputTo(emitter);
         } else {
            emitter.pushTransform(quad -> {
               if (quad.ambientOcclusion() == TriState.DEFAULT) {
                  quad.ambientOcclusion(TriState.FALSE);
               }

               return true;
            });
            meshQuadCollection.getMesh().outputTo(emitter);
            emitter.popTransform();
         }
      } else {
         super.emitQuads(emitter, cullTest);
      }
   }
}
