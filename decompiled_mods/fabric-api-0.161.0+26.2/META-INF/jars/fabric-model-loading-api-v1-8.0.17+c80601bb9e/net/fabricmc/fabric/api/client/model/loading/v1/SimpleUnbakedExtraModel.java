package net.fabricmc.fabric.api.client.model.loading.v1;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.logging.LogUtils;
import java.util.function.BiFunction;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadAtlas;
import net.fabricmc.fabric.api.client.renderer.v1.model.MeshQuadCollection;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.ResolvableModel.Resolver;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;

public final class SimpleUnbakedExtraModel<T> implements UnbakedExtraModel<T> {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Identifier model;
   private final BiFunction<ResolvedModel, ModelBaker, T> bake;

   public SimpleUnbakedExtraModel(Identifier model, BiFunction<ResolvedModel, ModelBaker, T> bake) {
      this.model = model;
      this.bake = bake;
   }

   public static SimpleUnbakedExtraModel<BlockStateModel> blockStateModel(Identifier model) {
      return blockStateModel(model, BlockModelRotation.IDENTITY);
   }

   public static SimpleUnbakedExtraModel<BlockStateModel> blockStateModel(Identifier model, ModelState state) {
      return new SimpleUnbakedExtraModel<>(model, (baked, baker) -> new SingleVariant(bakeResolved(baker, baked, state)));
   }

   private static BlockStateModelPart bakeResolved(ModelBaker modelBakery, ResolvedModel model, ModelState state) {
      TextureSlots textureSlots = model.getTopTextureSlots();
      boolean hasAmbientOcclusion = model.getTopAmbientOcclusion();
      Baked particleMaterial = model.resolveParticleMaterial(textureSlots, modelBakery);
      QuadCollection geometry = model.bakeTopGeometry(textureSlots, modelBakery, state);
      Multimap<Identifier, Identifier> forbiddenSprites = null;
      if (geometry instanceof MeshQuadCollection meshQuadCollection) {
         MutableObject<Multimap<Identifier, Identifier>> forbiddenSpritesRef = new MutableObject(forbiddenSprites);
         meshQuadCollection.getMesh().forEach(quad -> {
            if (quad.atlas() != QuadAtlas.BLOCK) {
               Multimap<Identifier, Identifier> forbiddenSprites1 = (Multimap<Identifier, Identifier>)forbiddenSpritesRef.get();
               if (forbiddenSprites1 == null) {
                  forbiddenSprites1 = HashMultimap.create();
                  forbiddenSpritesRef.setValue(forbiddenSprites1);
               }

               TextureAtlasSprite spritex = modelBakery.materials().spriteFinder(quad.atlas()).find(quad);
               forbiddenSprites1.put(spritex.atlasLocation(), spritex.contents().name());
            }
         });
         forbiddenSprites = (Multimap<Identifier, Identifier>)forbiddenSpritesRef.get();
      }

      for (BakedQuad bakedQuad : geometry.getAll()) {
         TextureAtlasSprite sprite = bakedQuad.materialInfo().sprite();
         if (!sprite.atlasLocation().equals(TextureAtlas.LOCATION_BLOCKS)) {
            if (forbiddenSprites == null) {
               forbiddenSprites = HashMultimap.create();
            }

            forbiddenSprites.put(sprite.atlasLocation(), sprite.contents().name());
         }
      }

      if (forbiddenSprites != null) {
         LOGGER.warn("Rejecting block model {}, since it contains sprites from outside of supported atlas: {}", model.debugName(), forbiddenSprites);
         return modelBakery.missingBlockModelPart();
      } else {
         return new SimpleModelWrapper(geometry, hasAmbientOcclusion, particleMaterial);
      }
   }

   public void resolveDependencies(Resolver resolver) {
      resolver.markDependency(this.model);
   }

   @Override
   public T bake(ModelBaker baker) {
      return this.bake.apply(baker.getModel(this.model), baker);
   }
}
