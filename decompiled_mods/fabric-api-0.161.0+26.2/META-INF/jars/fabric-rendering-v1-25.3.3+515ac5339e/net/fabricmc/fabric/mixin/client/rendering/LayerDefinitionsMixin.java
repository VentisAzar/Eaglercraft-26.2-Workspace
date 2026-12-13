package net.fabricmc.fabric.mixin.client.rendering;

import com.google.common.collect.ImmutableMap.Builder;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.impl.client.rendering.ModelLayerImpl;
import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LayerDefinitions.class)
abstract class LayerDefinitionsMixin {
   @Inject(
      method = "createRoots",
      at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableMap$Builder;build()Lcom/google/common/collect/ImmutableMap;")
   )
   private static void registerExtraModelData(
      CallbackInfoReturnable<Map<ModelLayerLocation, LayerDefinition>> info, @Local(name = "result") Builder<ModelLayerLocation, LayerDefinition> result
   ) {
      for (Entry<ModelLayerLocation, ModelLayerRegistry.TexturedLayerDefinitionProvider> entry : ModelLayerImpl.PROVIDERS.entrySet()) {
         result.put(entry.getKey(), entry.getValue().createLayerDefinition());
      }

      for (Entry<ArmorModelSet<ModelLayerLocation>, ModelLayerRegistry.TexturedArmorModelSetProvider> entry : ModelLayerImpl.ARMOR_PROVIDERS.entrySet()) {
         entry.getKey().putFrom(entry.getValue().createArmorModelSet(), result);
      }
   }
}
