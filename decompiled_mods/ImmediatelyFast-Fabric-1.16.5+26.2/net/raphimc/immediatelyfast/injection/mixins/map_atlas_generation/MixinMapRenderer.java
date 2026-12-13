package net.raphimc.immediatelyfast.injection.mixins.map_atlas_generation;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.raphimc.immediatelyfast.feature.map_atlas_generation.MapAtlas;
import net.raphimc.immediatelyfast.injection.interfaces.IMapRenderState;
import net.raphimc.immediatelyfast.injection.interfaces.IMapTextureManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapRenderer.class)
public abstract class MixinMapRenderer {
   @Shadow
   @Final
   private MapTextureManager mapTextureManager;

   @ModifyArg(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitCustomGeometry(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V",
         ordinal = 0
      )
   )
   private CustomGeometryRenderer modifyTextureCoordinates(
      CustomGeometryRenderer customGeometryRenderer,
      @Local(name = "mapRenderState", argsOnly = true) MapRenderState mapRenderState,
      @Local(name = "lightCoords", argsOnly = true) int lightCoords
   ) {
      IMapRenderState immediatelyFast$mapRenderState = (IMapRenderState)mapRenderState;
      if (immediatelyFast$mapRenderState.immediatelyFast$getAtlasTextureId() != null
         && immediatelyFast$mapRenderState.immediatelyFast$getAtlasTextureId().equals(mapRenderState.texture)) {
         float u0 = (float)immediatelyFast$mapRenderState.immediatelyFast$getAtlasX() / MapAtlas.ATLAS_SIZE;
         float u1 = (float)(immediatelyFast$mapRenderState.immediatelyFast$getAtlasX() + 128) / MapAtlas.ATLAS_SIZE;
         float v0 = (float)immediatelyFast$mapRenderState.immediatelyFast$getAtlasY() / MapAtlas.ATLAS_SIZE;
         float v1 = (float)(immediatelyFast$mapRenderState.immediatelyFast$getAtlasY() + 128) / MapAtlas.ATLAS_SIZE;
         return (matrix, vertexConsumer) -> {
            vertexConsumer.addVertex(matrix, 0.0F, 128.0F, -0.01F).setColor(-1).setUv(u0, v1).setLight(lightCoords);
            vertexConsumer.addVertex(matrix, 128.0F, 128.0F, -0.01F).setColor(-1).setUv(u1, v1).setLight(lightCoords);
            vertexConsumer.addVertex(matrix, 128.0F, 0.0F, -0.01F).setColor(-1).setUv(u1, v0).setLight(lightCoords);
            vertexConsumer.addVertex(matrix, 0.0F, 0.0F, -0.01F).setColor(-1).setUv(u0, v0).setLight(lightCoords);
         };
      } else {
         return customGeometryRenderer;
      }
   }

   @Inject(method = "extractRenderState", at = @At("RETURN"))
   private void setAtlasParameters(MapId mapId, MapItemSavedData mapData, MapRenderState mapRenderState, CallbackInfo ci) {
      IMapRenderState immediatelyFast$mapRenderState = (IMapRenderState)mapRenderState;
      int location = ((IMapTextureManager)this.mapTextureManager).immediatelyFast$getAtlasLocation(mapId.id());
      if (location != -1) {
         immediatelyFast$mapRenderState.immediatelyFast$setAtlasTextureId(
            ((IMapTextureManager)this.mapTextureManager).immediatelyFast$getAtlas(MapAtlas.getAtlasIdFromLocation(location)).getTextureId()
         );
         immediatelyFast$mapRenderState.immediatelyFast$setAtlasX(MapAtlas.getAtlasXFromLocation(location) * 128);
         immediatelyFast$mapRenderState.immediatelyFast$setAtlasY(MapAtlas.getAtlasYFromLocation(location) * 128);
         mapRenderState.texture = immediatelyFast$mapRenderState.immediatelyFast$getAtlasTextureId();
      } else {
         immediatelyFast$mapRenderState.immediatelyFast$setAtlasTextureId(null);
         immediatelyFast$mapRenderState.immediatelyFast$setAtlasX(0);
         immediatelyFast$mapRenderState.immediatelyFast$setAtlasY(0);
      }
   }
}
